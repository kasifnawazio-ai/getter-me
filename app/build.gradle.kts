import java.io.FileInputStream
import java.net.URL
import java.security.KeyStore
import java.security.MessageDigest
import java.util.Locale
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

/*
 * Enables a reproducible dependency lockfile for CI vulnerability scanning.
 * The lockfile is generated on the runner and does not alter the published APK
 * unless an explicit dependency lock is committed.
 */
dependencyLocking {
    lockAllConfigurations()
}

val keystoreProps = Properties().apply {
    val propsFile = rootProject.file("keystore.properties")
    if (propsFile.exists() && propsFile.isFile) {
        FileInputStream(propsFile).use { load(it) }
    }
}

fun resolveSigningProp(propKey: String, envKey: String): String {
    return keystoreProps.getProperty(propKey)?.trim()?.takeIf { it.isNotEmpty() }
        ?: System.getenv(envKey)?.trim().orEmpty()
}

val releaseStoreFilePath = resolveSigningProp("storeFile", "GETTER_STORE_FILE")
val releaseStorePassword = resolveSigningProp("storePassword", "GETTER_STORE_PASSWORD")
val releaseKeyAlias = resolveSigningProp("keyAlias", "GETTER_KEY_ALIAS")
val releaseKeyPassword = resolveSigningProp("keyPassword", "GETTER_KEY_PASSWORD")
val releaseCertSha256 = resolveSigningProp("certSha256", "GETTER_CERT_SHA256")
    .replace(":", "")
    .replace(" ", "")
    .uppercase()
val updateManifestUrl = resolveSigningProp("updateManifestUrl", "GETTER_UPDATE_MANIFEST_URL")
    .replace("\"", "")
val gumroadUrl = resolveSigningProp("gumroadUrl", "GETTER_GUMROAD_URL")
    .ifEmpty { resolveSigningProp("donateUrl", "GETTER_DONATE_URL") }
    .replace("\"", "")
val gumroadProductId = resolveSigningProp("gumroadProductId", "GETTER_GUMROAD_PRODUCT_ID")
    .replace("\"", "")
val supportersUrl = resolveSigningProp("supportersUrl", "GETTER_SUPPORTERS_URL")
    .replace("\"", "")
val feedbackUrl = resolveSigningProp("feedbackUrl", "GETTER_FEEDBACK_URL")
    .replace("\"", "")

val releaseStoreFile = releaseStoreFilePath.takeIf { it.isNotEmpty() }?.let { rootProject.file(it) }
val hasReleaseSigning = releaseStoreFile != null &&
    releaseStoreFile.exists() &&
    releaseStorePassword.isNotEmpty() &&
    releaseKeyAlias.isNotEmpty() &&
    releaseKeyPassword.isNotEmpty()

fun certSha256FromKeystore(storeFile: File, storePassword: String, alias: String): String =
    runCatching {
        val keyStore = KeyStore.getInstance(storeFile, storePassword.toCharArray())
        val cert = keyStore.getCertificate(alias) ?: return@runCatching ""
        MessageDigest.getInstance("SHA-256")
            .digest(cert.encoded)
            .joinToString("") { "%02X".format(it) }
    }.getOrDefault("")

val derivedCertSha256 = if (hasReleaseSigning) {
    certSha256FromKeystore(releaseStoreFile!!, releaseStorePassword, releaseKeyAlias)
} else {
    ""
}
if (releaseCertSha256.isNotEmpty() && derivedCertSha256.isNotEmpty() && releaseCertSha256 != derivedCertSha256) {
    logger.warn(
        "certSha256 ($releaseCertSha256) does not match the release keystore's certificate " +
            "($derivedCertSha256). Using the keystore's certificate."
    )
}
val effectiveCertSha256 = derivedCertSha256.ifEmpty { releaseCertSha256 }

val releaseAbis = listOf("arm64-v8a")
val isReleaseBuildRequested = gradle.startParameter.taskNames.any {
    it.contains("Release", ignoreCase = true) || it.contains("GitHubRelease", ignoreCase = true)
}

val expressiveFontResDirectory = layout.buildDirectory.dir("generated/expressive-font-res")
val downloadGoogleSansFlexFont by tasks.registering {
    val fontFile = expressiveFontResDirectory.map { it.file("font/google_sans_flex.ttf") }
    outputs.file(fontFile)

    doLast {
        val target = fontFile.get().asFile
        target.parentFile.mkdirs()
        if (!target.exists()) {
            val url = URL(
                "https://raw.githubusercontent.com/google/fonts/main/ofl/googlesansflex/GoogleSansFlex%5BROND%2Copsz%2Cslnt%2Cwdth%2Cwght%5D.ttf"
            )
            val connection = url.openConnection()
            connection.setConnectTimeout(20_000)
            connection.setReadTimeout(60_000)
            connection.getInputStream().use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }

        // Verify the exact upstream Git blob, not just a mutable branch URL.
        val bytes = target.readBytes()
        val digest = MessageDigest.getInstance("SHA-1")
        digest.update("blob ${bytes.size}\u0000".toByteArray(Charsets.UTF_8))
        digest.update(bytes)
        val actualBlobSha = digest.digest().joinToString("") { "%02x".format(it) }
        val expectedBlobSha = "1d8d8ae5a7c6d0e48312d2a0a478bad92caee73a"
        if (actualBlobSha != expectedBlobSha) {
            target.delete()
            throw GradleException("Google Sans Flex font checksum mismatch; expected pinned Git blob $expectedBlobSha, got $actualBlobSha")
        }
    }
}

android {
    sourceSets.getByName("main").res.srcDir(expressiveFontResDirectory)
    namespace = "com.getter"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.getter.me"
        minSdk = 33
        targetSdk = 35
        versionCode = 18
        versionName = "1.1.0-me.4"


        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "UPDATE_MANIFEST_URL", "\"$updateManifestUrl\"")
        buildConfigField("String", "GUMROAD_DONATE_URL", "\"$gumroadUrl\"")
        buildConfigField("String", "GUMROAD_PRODUCT_ID", "\"$gumroadProductId\"")
        buildConfigField("String", "SUPPORTERS_FEED_URL", "\"$supportersUrl\"")
        buildConfigField("String", "FEEDBACK_FORM_URL", "\"$feedbackUrl\"")

        vectorDrawables {
            useSupportLibrary = true
        }

        ksp {
            arg("room.schemaLocation", "$projectDir/schemas")
            arg("room.incremental", "true")
            arg("room.expandProjection", "true")
        }
    }

    // Personal-use build for the Infinix Note 12 X670: 64-bit ARM only.
    // No universal, 32-bit ARM, or x86 release APK is produced.
    splits {
        abi {
            isEnable = isReleaseBuildRequested
            reset()
            include(*releaseAbis.toTypedArray())
            isUniversalApk = false
        }
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            buildConfigField("String", "EXPECTED_SIGNING_SHA256", "\"$effectiveCertSha256\"")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            buildConfigField("String", "EXPECTED_SIGNING_SHA256", "\"\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
            "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi"
        )
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            // Name-matching tables from commons-codec; the app doesn't use them.
            excludes += "org/apache/commons/codec/language/**"
        }
        jniLibs {
            useLegacyPackaging = true
        }
    }
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.window.size)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.service)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.webkit)



    implementation(libs.youtubedl.android)
    implementation(libs.youtubedl.android.ffmpeg)

    // youtubedl-android asks for old versions of these with known security holes.
    constraints {
        implementation(libs.commons.compress)
        implementation(libs.commons.io)
        implementation(libs.jackson.core)
        implementation(libs.jackson.databind)
    }

    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(libs.sqlite.jdbc)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

class ReleaseAsset(val abi: String, val file: File, val sha: String)

fun releaseSha256(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buffer = ByteArray(1 shl 16)
        while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            digest.update(buffer, 0, read)
        }
    }
    return digest.digest().joinToString("") { "%02X".format(it) }
}

fun releaseJsonString(value: String): String = buildString {
    append('"')
    for (c in value) {
        when (c) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> {}
            '\t' -> append("\\t")
            else -> if (c < ' ') append("\\u%04x".format(c.code)) else append(c)
        }
    }
    append('"')
}

/**
 * Builds the release APKs and collects everything for a GitHub release in
 * build/github-release/v<version>: the renamed APKs, version.json for the update feed,
 * SHA256SUMS.txt and RELEASE_NOTES.md. Optional: -PreleaseChangelogFile=<path> fills
 * the changelog in version.json and the release notes.
 */
tasks.register("prepareGitHubRelease") {
    group = "distribution"
    description = "Builds and collects the Infinix Note 12 X670 arm64-v8a APK for a GitHub release."
    dependsOn("assembleRelease")
    doFirst {
        check(hasReleaseSigning && derivedCertSha256.isNotBlank()) {
            "A valid release keystore is required. Configure GETTER_STORE_FILE, GETTER_STORE_PASSWORD, GETTER_KEY_ALIAS and GETTER_KEY_PASSWORD."
        }
    }
    doLast {
        val versionName = android.defaultConfig.versionName!!
        val versionCode = android.defaultConfig.versionCode!!
        val tag = "v$versionName"
        val githubRepository = System.getenv("GITHUB_REPOSITORY")
            ?.takeIf { it.matches(Regex("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+")) }
            ?: "Boostryx/getter"
        val downloadBase = "https://github.com/$githubRepository/releases/download/$tag"
        val apkDir = layout.buildDirectory.dir("outputs/apk/release").get().asFile
        val outDir = layout.buildDirectory.dir("github-release/$tag").get().asFile
        outDir.deleteRecursively()
        outDir.mkdirs()

        fun collect(abi: String): ReleaseAsset {
            val source = File(apkDir, "app-$abi-release.apk")
            check(source.isFile) { "Missing ${source.name}. Is release signing configured?" }
            val target = File(outDir, "Getter-$tag-$abi.apk")
            source.copyTo(target, overwrite = true)
            return ReleaseAsset(abi, target, releaseSha256(target))
        }

        check(releaseAbis == listOf("arm64-v8a")) {
            "This personal-use release must remain arm64-v8a only."
        }
        val deviceApk = collect(releaseAbis.single())
        val perAbi = listOf(deviceApk)
        val all = perAbi

        val changelogPath = (findProperty("releaseChangelogFile") as String?)?.trim().orEmpty()
        val changelog = if (changelogPath.isNotEmpty()) file(changelogPath).readText().trim() else ""

        val apksJson = perAbi.joinToString(",\n") { asset ->
            "    ${releaseJsonString(asset.abi)}: {\n" +
                "      \"url\": ${releaseJsonString("$downloadBase/${asset.file.name}")},\n" +
                "      \"sha256\": ${releaseJsonString(asset.sha)},\n" +
                "      \"size\": ${asset.file.length()}\n" +
                "    }"
        }
        File(outDir, "version.json").writeText(
            "{\n" +
                "  \"versionCode\": $versionCode,\n" +
                "  \"versionName\": ${releaseJsonString(versionName)},\n" +
                "  \"deviceProfile\": \"Infinix Note 12 X670\",\n" +
                "  \"supportedAbis\": [\"arm64-v8a\"],\n" +
                "  \"apkUrl\": \"\",\n" +
                "  \"apkSha256\": \"\",\n" +
                "  \"apks\": {\n$apksJson\n  },\n" +
                "  \"changelog\": ${releaseJsonString(changelog)},\n" +
                "  \"mandatory\": false,\n" +
                "  \"releasePageUrl\": ${releaseJsonString("https://github.com/$githubRepository/releases/tag/$tag")}\n" +
                "}\n"
        )

        File(outDir, "SHA256SUMS.txt").writeText(
            all.joinToString("") { "${it.sha.lowercase()}  ${it.file.name}\n" }
        )

        fun mb(file: File) = "%.1f MB".format(Locale.ROOT, file.length() / 1_048_576.0)
        val notes = buildString {
            if (changelog.isNotEmpty()) {
                append("## Release notes\n\n").append(changelog).append("\n\n")
            }
            append("## Device compatibility\n\n")
            append("This personal-use build is tailored for the **Infinix Note 12 (X670 / X670-GL)**.\n")
            append("- Android 13 (API 33) or newer.\n")
            append("- 64-bit ARM only (**arm64-v8a**).\n")
            append("- No universal, 32-bit ARM, or x86 APK is included.\n\n")
            append("## Download\n\n")
            append("Download [`${deviceApk.file.name}`]($downloadBase/${deviceApk.file.name}) (${mb(deviceApk.file)}). ")
            append("This APK is not intended for other phone models or CPU architectures.\n\n")
            append("## SHA-256 checksum\n\n```\n")
            all.forEach { append("${it.sha}  ${it.file.name}\n") }
            append("```\n")
        }
        File(outDir, "RELEASE_NOTES.md").writeText(notes)

        logger.lifecycle("GitHub release files are in ${outDir.absolutePath}")
        all.forEach { logger.lifecycle("  ${it.file.name}  ${mb(it.file)}  ${it.sha}") }
    }
}

// The generated font is embedded in the APK; no font download is performed at runtime.
tasks.configureEach {
    if (name == "preBuild") dependsOn(downloadGoogleSansFlexFont)
}
