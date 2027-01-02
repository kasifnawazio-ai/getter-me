package com.getter.core.backup

import com.getter.browser.BrowserBookmark
import com.getter.core.SiteLogin
import com.getter.core.UserPreferencesManager
import com.getter.data.DownloadTaskEntity
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFileTest {
    private fun download(
        id: String = "one",
        status: String = "COMPLETED",
        url: String = "https://example.com/a.zip"
    ) = DownloadTaskEntity(
        id = id, title = "a.zip", url = url, refererUrl = null, totalBytes = 100, downloadedBytes = 60,
        status = status, category = "ARCHIVE", mimeType = "application/zip",
        destinationPath = "/storage/emulated/0/Download/Getter/a.zip",
        cookies = "session=secret-cookie", userAgent = "agent", requestedThreads = 8, supportsRanges = true,
        errorCode = 5, errorMessage = "old error", rawResponseHeaders = "Set-Cookie: secret-answer",
        scheduledStartTime = 9,
        customHeadersJson = """{"Authorization":"secret-header","Origin":"https://example.com"}""",
        createdAt = 1, updatedAt = 2, groupId = "g", groupName = "My playlist"
    )

    private fun backup(
        settings: Map<String, Any> = emptyMap(),
        downloads: List<DownloadTaskEntity> = emptyList(),
        bookmarks: List<BrowserBookmark> = emptyList(),
        logins: List<SiteLogin> = emptyList()
    ) = Backup(
        createdAt = 1_000,
        settings = settings,
        mediaSettings = mapOf("container" to "mkv", "preferred_quality" to 720),
        bookmarks = bookmarks,
        downloads = downloads,
        logins = logins
    )

    private fun again(value: Backup) = BackupFile.read(BackupFile.write(value))
    private val login = SiteLogin("https://nas.example", "secret-name", "secret-password")

    @Test
    fun backupRoundTripsSettingsBookmarksDownloadsAndSignIns() {
        val settings = mapOf(
            UserPreferencesManager.KEY_WIFI_ONLY to true,
            UserPreferencesManager.KEY_MAX_THREADS to 12,
            UserPreferencesManager.KEY_PROXY_PASSWORD to "secret-proxy",
            UserPreferencesManager.KEY_BROWSER_WHITELISTED_HOSTS to setOf("a.com", "b.com")
        )
        val bookmark = BrowserBookmark("b", "Title", "https://example.com/", 5)
        val result = again(backup(settings, listOf(download()), listOf(bookmark), listOf(login)))

        assertEquals(settings, result.settings)
        assertEquals(mapOf("container" to "mkv", "preferred_quality" to 720), result.mediaSettings)
        assertEquals(listOf(bookmark), result.bookmarks)
        assertEquals(listOf(login), result.logins)
        assertEquals(
            download().copy(errorCode = null, errorMessage = null, rawResponseHeaders = null, scheduledStartTime = null),
            result.downloads.single()
        )
    }

    @Test
    fun newBackupFormatContainsNoSearchSourceOrTorrentPayloads() {
        val json = JSONObject(BackupFile.write(backup(downloads = listOf(download()))))
        assertFalse(json.has("sources"))
        assertFalse(json.has("siteFiles"))
        assertFalse(json.has("torrents"))
        assertTrue(json.has("downloads"))
        assertTrue(json.has("bookmarks"))
    }

    @Test
    fun legacySourceAndTorrentFieldsAreSafelyIgnored() {
        val legacy = """{"app":"Getter","format":1,"createdAt":5,"sources":[{"id":"old"}],"siteFiles":{"old":"content"},"torrents":[{"infoHash":"old"}],"bookmarks":[],"downloads":[]}"""
        val result = BackupFile.read(legacy)
        assertEquals(5L, result.createdAt)
        assertTrue(result.bookmarks.isEmpty())
        assertTrue(result.downloads.isEmpty())
    }

    @Test
    fun passwordsApiKeysCookiesAndSignInsCanBeLeftOut() {
        val full = backup(
            settings = mapOf(
                UserPreferencesManager.KEY_PROXY_PASSWORD to "secret-proxy",
                UserPreferencesManager.KEY_REAL_DEBRID_KEY to "secret-rd",
                UserPreferencesManager.KEY_ALL_DEBRID_KEY to "secret-ad"
            ),
            downloads = listOf(download()),
            logins = listOf(login)
        )
        val text = BackupFile.write(BackupFile.withoutSecrets(full))
        assertFalse(text.contains("secret-"))
        val result = BackupFile.read(text)
        assertTrue(result.secretsLeftOut && result.logins.isEmpty())
        assertEquals("""{"Origin":"https://example.com"}""", result.downloads.single().customHeadersJson)
        assertNull(result.downloads.single().cookies)
        assertFalse(BackupFile.withoutSecrets(backup(downloads = listOf(download()))).secretsLeftOut)
    }

    @Test
    fun unfinishedDownloadsComeBackPausedAndFromTheStart() {
        val result = again(backup(downloads = listOf(download("a", "DOWNLOADING"), download("b", "FAILED"))))
        result.downloads.forEach {
            assertEquals("PAUSED", it.status)
            assertEquals(0L, it.downloadedBytes)
        }
    }

    @Test
    fun settingsOfWrongTypeOrWithUnknownNameAreSkipped() {
        val settings = JSONObject()
            .put(UserPreferencesManager.KEY_WIFI_ONLY, "yes")
            .put(UserPreferencesManager.KEY_MAX_THREADS, true)
            .put(UserPreferencesManager.KEY_THEME_STYLE, 3)
            .put(UserPreferencesManager.KEY_NERD_MODE, true)
            .put(UserPreferencesManager.KEY_DAILY_CELLULAR_USED_BYTES, 7)
            .put("something", "else")
        val text = JSONObject().put("app", "Getter").put("format", 1).put("settings", settings).toString()
        assertEquals(mapOf<String, Any>(UserPreferencesManager.KEY_NERD_MODE to true), BackupFile.read(text).settings)
    }

    @Test
    fun dangerousOrDamagedDownloadAndBookmarkEntriesAreSkipped() {
        val result = again(
            backup(
                downloads = listOf(download("../x"), download("file", url = "file:///data/x"), download("good")),
                bookmarks = listOf(
                    BrowserBookmark("a", "Bad", "javascript:alert(1)", 1),
                    BrowserBookmark("b", "Good", "https://example.com", 1)
                )
            )
        )
        assertEquals(listOf("good"), result.downloads.map { it.id })
        assertEquals(listOf("b"), result.bookmarks.map { it.id })
    }

    @Test
    fun otherFilesAreRefusedAndANewerBackupSaysSo() {
        for (text in listOf("", "hello", "[]", "{}", """{"app":"Other","format":1}""")) {
            assertFalse(assertThrows(BackupException::class.java) { BackupFile.read(text) }.isFromNewerApp)
        }
        assertTrue(
            assertThrows(BackupException::class.java) {
                BackupFile.read("""{"app":"Getter","format":2}""")
            }.isFromNewerApp
        )
        assertNull(BackupFile.read("""{"app":"Getter","format":1}""").downloads.firstOrNull())
    }

    @Test
    fun everySettingIsEitherInTheBackupOrLeftOutOnPurpose() {
        val source = File("src/main/java/com/getter/core/UserPreferencesManager.kt").readText()
        val keys = Regex("""const val KEY_\w+ = "([^"]+)"""").findAll(source).map { it.groupValues[1] }.toSet()
        assertTrue(keys.size > 50)
        assertEquals(emptySet<String>(), keys - BackupSettings.app.keys - BackupSettings.leftOut)
        assertEquals(emptySet<String>(), BackupSettings.app.keys intersect BackupSettings.leftOut)
        assertTrue(BackupSettings.app.keys.containsAll(BackupSettings.secrets + BackupSettings.folder))
    }

    @Test
    fun eachSettingIsSavedWithTheTypeItIsReadWith() {
        val source = File("src/main/java/com/getter/core/UserPreferencesManager.kt").readText()
        val names = Regex("""const val (KEY_\w+) = "([^"]+)"""").findAll(source)
            .associate { it.groupValues[1] to it.groupValues[2] }
        val types = mapOf(
            "Boolean" to SettingType.SWITCH,
            "Int" to SettingType.NUMBER,
            "String" to SettingType.TEXT,
            "StringSet" to SettingType.TEXTS
        )
        val reads = Regex("""shared\.get(\w+)\((KEY_\w+)""").findAll(source).toList()
        assertTrue(reads.size > 50)
        for (read in reads) {
            val key = names.getValue(read.groupValues[2])
            if (key in BackupSettings.app) {
                assertEquals(key, types[read.groupValues[1]], BackupSettings.app[key])
            }
        }
    }
}
