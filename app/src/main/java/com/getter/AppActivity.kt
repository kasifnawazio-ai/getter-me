package com.getter

import android.content.Intent
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.getter.core.AppIcon
import com.getter.core.AppIntegrityGuard
import com.getter.core.DownloadManagerCore
import com.getter.core.FileSafetyScanner
import com.getter.core.MdmFileUtils
import com.getter.core.UserPreferencesManager
import com.getter.core.tr
import com.getter.media.MediaRuntime
import com.getter.service.DownloadForegroundService
import com.getter.ui.GetterAppShell
import com.getter.ui.NotificationCancelRequest
import com.getter.ui.PreFlightRequest
import com.getter.ui.theme.GetterTheme
import com.getter.ui.theme.LocalTransferCardSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import android.os.LocaleList
import java.util.Locale
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppActivity : ComponentActivity() {
    /** Keep app-owned UI in English (India), independent of the device's overall language. */
    override fun attachBaseContext(newBase: Context) {
        val locale = Locale.forLanguageTag("en-IN")
        Locale.setDefault(locale)
        val configuration = Configuration(newBase.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    private val _pendingSharedPreFlight = MutableStateFlow<PreFlightRequest?>(null)
    private val _pendingCancelRequest = MutableStateFlow<NotificationCancelRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = getSystemService(android.app.LocaleManager::class.java)
            if (localeManager.applicationLocales.toLanguageTags() != "en-IN") {
                localeManager.applicationLocales = LocaleList.forLanguageTags("en-IN")
            }
        }
        val integrityVerdict = AppIntegrityGuard.verify(applicationContext)
        UserPreferencesManager.init(applicationContext)

        FileSafetyScanner.init(applicationContext)
        DownloadManagerCore.init(applicationContext)
        com.getter.browser.BrowserDnsProxy.start()
        com.getter.media.MediaPreferences.init(this)

        // On first launch the setup checklist asks for notifications together with everything else.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && UserPreferencesManager.backgroundOnboardingShown.value) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        // Android gives the old intent again when it brings the app back after closing it, and when the
        // app is opened from the recent apps. That link was dealt with the first time.
        val fromRecents = intent != null && intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (savedInstanceState == null && !fromRecents) handleIncomingSharedIntent(intent)

        enableEdgeToEdge()
        setContent {
            val themeChoice by UserPreferencesManager.themeChoice.collectAsStateWithLifecycle()
            val transferCardSize by UserPreferencesManager.transferCardSize.collectAsStateWithLifecycle()
            val pendingShared by _pendingSharedPreFlight.asStateFlow().collectAsStateWithLifecycle()
            val pendingCancel by _pendingCancelRequest.asStateFlow().collectAsStateWithLifecycle()

            GetterTheme(
                theme = themeChoice.active(isSystemInDarkTheme()),
            ) {
                var showUnofficialNotice by rememberSaveable { mutableStateOf(!integrityVerdict.isTrusted) }
                CompositionLocalProvider(LocalTransferCardSize provides transferCardSize) {
                    GetterAppShell(
                        incomingSharedRequest = pendingShared,
                        onConsumeSharedRequest = { _pendingSharedPreFlight.value = null },
                        incomingCancelRequest = pendingCancel,
                        onConsumeCancelRequest = { _pendingCancelRequest.value = null }
                    )
                }
                if (showUnofficialNotice) {
                    AlertDialog(
                        onDismissRequest = { showUnofficialNotice = false },
                        title = { Text(tr("Unofficial build")) },
                        text = {
                            Text(
                                tr("This copy of Getter wasn't signed with the official Getter key. That's fine if you built it yourself. If you got it from somewhere else, it may have been changed, so install the official version from the Getter releases page instead.")
                            )
                        },
                        confirmButton = {
                            Button(onClick = { showUnofficialNotice = false }) {
                                Text(tr("Got it"))
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        MediaRuntime.checkForUpdateAfterOpening(applicationContext)
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            lifecycleScope.launch(Dispatchers.IO) { AppIcon.sync(applicationContext) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingSharedIntent(intent)
    }

    private fun handleIncomingSharedIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            DownloadForegroundService.ACTION_CONFIRM_CANCEL -> {
                val ids = (intent.getStringArrayListExtra(DownloadForegroundService.EXTRA_TASK_IDS)
                    ?: arrayListOf())
                    .ifEmpty {
                        listOfNotNull(
                            intent.getStringExtra(DownloadForegroundService.EXTRA_TASK_ID)
                        )
                    }
                if (ids.isNotEmpty()) {
                    _pendingCancelRequest.value = NotificationCancelRequest(ids)
                }
                intent.action = null
            }
            Intent.ACTION_VIEW -> {
                val uri = intent.data ?: return
                val uriStr = uri.toString()
                if (uri.scheme.equals("http", ignoreCase = true) || uri.scheme.equals("https", ignoreCase = true)) {
                    _pendingSharedPreFlight.value = PreFlightRequest(url = uriStr)
                }
            }
            Intent.ACTION_SEND -> {
                if (intent.type == "text/plain") {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                    val sharedSubject = intent.getStringExtra(Intent.EXTRA_SUBJECT)?.takeIf { it.isNotBlank() }
                    val candidateUrl = MdmFileUtils.extractAllHttpUrlsFromText(sharedText).firstOrNull()
                        ?: MdmFileUtils.extractCandidateHttpUrlFromText(sharedText)
                    if (!candidateUrl.isNullOrBlank()) {
                        _pendingSharedPreFlight.value = PreFlightRequest(
                            url = candidateUrl,
                            suggestedName = sharedSubject
                        )
                    }
                }
            }
        }
    }
}
