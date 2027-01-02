package com.getter.ui.screens

import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.heightIn
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsBackupRestore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.getter.BuildConfig
import com.getter.core.AppUpdateState
import com.getter.core.DeleteActionPreference
import com.getter.core.DnsProvider
import com.getter.core.ProxyType
import com.getter.core.SystemFileIntegration
import com.getter.core.UserPreferencesManager
import com.getter.core.tr
import com.getter.service.DownloadForegroundService
import com.getter.ui.components.AboutUpdatesSettingsCard
import com.getter.ui.components.AppIconPicker
import com.getter.ui.components.ThemePicker
import com.getter.ui.components.themeSummary
import com.getter.ui.components.AutoFitText
import com.getter.ui.components.BackgroundReliabilitySettingsCard
import com.getter.ui.components.BandwidthPrioritySettingsCard
import com.getter.ui.components.DataSaverSettingsCard
import com.getter.ui.components.FileSafetySettingsCard
import com.getter.ui.components.PowerNetworkSettingsContent
import com.getter.ui.components.CategoryFoldersRow
import com.getter.ui.components.SaveLocationSelectorRow
import com.getter.ui.theme.TransferCardSize
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
internal fun SettingsScreen(
    transferCardSize: TransferCardSize = TransferCardSize.MEDIUM,
    onTransferCardSizeChange: (TransferCardSize) -> Unit = {},
    showFilePreviews: Boolean,
    onShowFilePreviewsChange: (Boolean) -> Unit,
    maxConnections: Int,
    onMaxConnectionsChange: (Int) -> Unit,
    maxConcurrentDownloads: Int,
    onMaxConcurrentChange: (Int) -> Unit,
    batterySaverEnabled: Boolean,
    onBatterySaverChange: (Boolean) -> Unit,
    smartDuplicateDetection: Boolean,
    onSmartDuplicateDetectionChange: (Boolean) -> Unit,
    preallocateDiskSpace: Boolean,
    onPreallocateDiskSpaceChange: (Boolean) -> Unit,
    nativeSafetyScanEnabled: Boolean,
    onNativeSafetyScanChange: (Boolean) -> Unit,
    cachedSafetyReportsCount: Int,
    onClearSafetyReports: () -> Unit,
    bandwidthPriorityMode: Boolean,
    isDataUnrestricted: Boolean,
    onBandwidthPriorityToggle: (Boolean) -> Unit,
    onRequestUnrestrictedData: () -> Unit,
    isBatteryUnrestricted: Boolean,
    canScheduleExactAlarms: Boolean,
    autoResumeOnReconnect: Boolean,
    autoRefreshExpiredLinks: Boolean,
    onRequestBatteryExemption: () -> Unit,
    onRequestExactAlarms: () -> Unit,
    onAutoResumeChange: (Boolean) -> Unit,
    onAutoRefreshLinksChange: (Boolean) -> Unit,
    oemGuide: com.getter.core.OemBackgroundGuide?,
    oemAutostartAllowed: Boolean?,
    oemAcknowledged: Boolean,
    onOpenOemSettings: () -> Unit,
    onOemAcknowledgedChange: (Boolean) -> Unit,
    resumeInterruptedTransfers: Boolean,
    onResumeInterruptedChange: (Boolean) -> Unit,
    wifiOnlyDownloads: Boolean,
    onWifiOnlyChange: (Boolean) -> Unit,
    pauseOnMeteredData: Boolean,
    onPauseOnMeteredChange: (Boolean) -> Unit,
    dailyCellularCapMb: Int,
    dailyCellularUsedBytes: Long,
    onDailyCapChange: (Int) -> Unit,
    onResetDailyUsage: () -> Unit,
    perTaskCellularCapMb: Int,
    onPerTaskCapChange: (Int) -> Unit,
    freeNightDataEnabled: Boolean,
    freeNightStartMinute: Int,
    freeNightEndMinute: Int,
    onFreeNightToggle: (Boolean) -> Unit,
    onOpenFreeNightDialog: () -> Unit,
    onTurnOffAllDataLimits: () -> Unit,
    downloadDirectory: String,
    downloadDirectoryTreeUri: String?,
    onSelectDownloadFolder: (path: String?, treeUri: String?) -> Unit,
    onResetDownloadDirectory: () -> Unit,
    deletePreference: DeleteActionPreference,
    onResetDeletePreference: () -> Unit,
    clipboardGrabberEnabled: Boolean,
    onClipboardGrabberChange: (Boolean) -> Unit,
    globalSpeedLimitKbps: Int,
    throttleOnlyOnMetered: Boolean,
    onOpenSpeedLimitDialog: () -> Unit,
    onThrottleMeteredChange: (Boolean) -> Unit,
    schedulerEnabled: Boolean,
    schedulerStartMinute: Int,
    schedulerEndMinute: Int,
    onSchedulerToggle: (Boolean) -> Unit,
    onOpenSchedulerDialog: () -> Unit,
    dnsProvider: DnsProvider,
    onDnsProviderChange: (DnsProvider) -> Unit,
    proxyType: ProxyType,
    proxyHost: String,
    proxyPort: Int,
    proxyUsername: String,
    proxyPassword: String,
    onSaveProxyConfig: (ProxyType, String, Int, String, String) -> Unit,
    realDebridApiKey: String,
    allDebridApiKey: String,
    onSaveRealDebridKey: (String) -> Unit,
    onSaveAllDebridKey: (String) -> Unit,
    autoCheckAppUpdates: Boolean,
    onAutoCheckAppUpdatesChange: (Boolean) -> Unit,
    appUpdateState: AppUpdateState,
    lastAppUpdateCheckAtMs: Long,
    onCheckAppUpdatesNow: () -> Unit,
    onOpenAppUpdateDialog: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val browserAllowOncePrompt by UserPreferencesManager.browserAllowOncePrompt.collectAsStateWithLifecycle()
    var selectedSectionKey by rememberSaveable { mutableStateOf<String?>(null) }

    fun openSettingsSection(section: SettingsSection) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        selectedSectionKey = section.routeKey
    }

    androidx.activity.compose.BackHandler(enabled = selectedSectionKey != null) {
        selectedSectionKey = null
    }

    val settingsListState = androidx.compose.foundation.lazy.rememberLazyListState()
    LaunchedEffect(selectedSectionKey) {
        settingsListState.scrollToItem(0)
    }

    val selectedSection = SettingsSection.fromRouteKey(selectedSectionKey)

    val defaultFolderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            val picked = SystemFileIntegration.persistAndResolvePickedFolder(context, treeUri)
            onSelectDownloadFolder(picked.fileSystemPath, picked.treeUriString)
            Toast.makeText(
                context,
                tr("Default folder set to {0}", picked.displayLabel),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val isCustomDefaultFolder = downloadDirectoryTreeUri != null ||
        downloadDirectory != UserPreferencesManager.defaultDownloadDirPath()

    val oemNeedsAttention = oemGuide != null && when (oemAutostartAllowed) {
        true -> false
        false -> true
        null -> !oemAcknowledged
    }
    val backgroundReliabilitySummary = remember(
        isBatteryUnrestricted,
        autoResumeOnReconnect,
        resumeInterruptedTransfers,
        batterySaverEnabled,
        oemNeedsAttention
    ) {
        buildList {
            if (autoResumeOnReconnect) add(tr("Auto-resume on"))
            if (resumeInterruptedTransfers) add(tr("Resume after restart"))
            if (batterySaverEnabled) add(tr("Battery saver on"))
            if (!isBatteryUnrestricted) add(tr("Battery restricted"))
            if (oemNeedsAttention) add(tr("Check {0}", tr(oemGuide.title)))
        }.ifEmpty { listOf(tr("Background operation ready")) }.joinToString(" · ")
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = settingsListState,
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 48.dp)
        ) {
            item(key = "settings_header") {
                if (selectedSection == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 4.dp, bottom = 18.dp)
                    ) {
                        Text(
                            text = tr("Settings"),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr("Manage downloads, browsing, connectivity and app preferences."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                IconButton(onClick = { selectedSectionKey = null }) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowBack,
                                        contentDescription = tr("Back"),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(selectedSection.title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tr(selectedSection.description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            item(key = "settings_group_downloads") {
                if (selectedSectionKey == null) {
                    SettingsGroupHeader(SettingsSection.DOWNLOADS.groupTitle)
                }
            }

            item(key = "sec_downloads") {
                if (selectedSectionKey == null || selectedSectionKey == SettingsSection.DOWNLOADS.routeKey) {
                SettingsAccordionCard(
                    title = tr(SettingsSection.DOWNLOADS.title),
                    subtitle = tr("{0} connections · {1} at once", maxConnections, maxConcurrentDownloads),
                    icon = Icons.Default.Download,
                    expanded = selectedSectionKey == SettingsSection.DOWNLOADS.routeKey,
                    onToggle = { openSettingsSection(SettingsSection.DOWNLOADS) },
                    showHeader = selectedSectionKey == null
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("Connections per Download"),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "$maxConnections",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = maxConnections.toFloat(),
                        onValueChange = { onMaxConnectionsChange(it.roundToInt()) },
                        valueRange = 1f..32f,
                        steps = 30
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("Simultaneous Downloads"),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "$maxConcurrentDownloads",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = maxConcurrentDownloads.toFloat(),
                        onValueChange = { onMaxConcurrentChange(it.roundToInt()) },
                        valueRange = 1f..6f,
                        steps = 4
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SettingsQuickSwitchRow(
                        title = tr("Duplicate File Alerts"),
                        subtitle = tr("Warn before downloading a file or link twice"),
                        checked = smartDuplicateDetection,
                        onCheckedChange = onSmartDuplicateDetectionChange
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SettingsQuickSwitchRow(
                        title = tr("Reserve Disk Space"),
                        subtitle = tr("Claim the full file size before downloading, so a download never runs out of room halfway"),
                        checked = preallocateDiskSpace,
                        onCheckedChange = onPreallocateDiskSpaceChange
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SettingsQuickSwitchRow(
                        title = tr("Auto-Detect Copied Links"),
                        subtitle = tr("Offer to download when you copy a file link"),
                        checked = clipboardGrabberEnabled,
                        onCheckedChange = onClipboardGrabberChange
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("When Deleting Downloads"),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = when (deletePreference) {
                                    DeleteActionPreference.ASK_ALWAYS -> tr("Ask every time")
                                    DeleteActionPreference.REMOVE_FROM_LIST_ONLY -> tr("Remove from list only")
                                    DeleteActionPreference.DELETE_WITH_FILE -> tr("Delete record and file")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        TextButton(
                            onClick = onResetDeletePreference,
                            enabled = deletePreference != DeleteActionPreference.ASK_ALWAYS
                        ) {
                            Text(tr("Reset"), maxLines = 1, softWrap = false)
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    FileSafetySettingsCard(
                        enabled = nativeSafetyScanEnabled,
                        cachedReportsCount = cachedSafetyReportsCount,
                        onToggleEnabled = onNativeSafetyScanChange,
                        onClearHistory = onClearSafetyReports
                    )
                }
            
                }
            }

            item(key = "sec_media") {
                if (selectedSectionKey == null || selectedSectionKey == SettingsSection.MEDIA_DOWNLOADS.routeKey) {
                SettingsAccordionCard(
                    title = tr(SettingsSection.MEDIA_DOWNLOADS.title),
                    subtitle = com.getter.ui.components.mediaSettingsSummary(),
                    icon = Icons.Default.VideoLibrary,
                    expanded = selectedSectionKey == SettingsSection.MEDIA_DOWNLOADS.routeKey,
                    onToggle = { openSettingsSection(SettingsSection.MEDIA_DOWNLOADS) },
                    showHeader = selectedSectionKey == null
                ) {
                    com.getter.ui.components.MediaSettingsPanel()
                }
            
                }
            }

            item(key = "sec_browser") {
                if (selectedSectionKey == null || selectedSectionKey == SettingsSection.BROWSER.routeKey) {
                    SettingsAccordionCard(
                        title = tr(SettingsSection.BROWSER.title),
                        subtitle = "Popup prompts and website logins",
                        icon = Icons.Default.Key,
                        expanded = selectedSectionKey == SettingsSection.BROWSER.routeKey,
                        onToggle = { openSettingsSection(SettingsSection.BROWSER) },
                        showHeader = selectedSectionKey == null
                    ) {
                    SettingsQuickSwitchRow(
                        title = tr("Allow Once Prompt"),
                        subtitle = tr("Show a bar in browser tabs when a popup or trap link is blocked, so you can open it once"),
                        checked = browserAllowOncePrompt,
                        onCheckedChange = { enabled ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            UserPreferencesManager.setBrowserAllowOncePrompt(enabled)
                        }
                    )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                        com.getter.ui.components.SiteLoginsPanel()
                    }
                }
            }

            item(key = "settings_group_connectivity") {
                if (selectedSectionKey == null) {
                    SettingsGroupHeader(SettingsSection.NETWORK_DATA.groupTitle)
                }
            }

            item(key = "sec_network_data") {
                if (selectedSectionKey == null || selectedSectionKey == SettingsSection.NETWORK_DATA.routeKey) {
                    SettingsAccordionCard(
                        title = tr(SettingsSection.NETWORK_DATA.title),
                        subtitle = tr("Mobile data, speed limits, schedules and connection settings"),
                        icon = Icons.Default.Speed,
                        expanded = selectedSectionKey == SettingsSection.NETWORK_DATA.routeKey,
                        onToggle = { openSettingsSection(SettingsSection.NETWORK_DATA) },
                        showHeader = selectedSectionKey == null
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DataSaverSettingsCard(
                                wifiOnlyDownloads = wifiOnlyDownloads,
                                pauseOnMeteredData = pauseOnMeteredData,
                                dailyCellularCapMb = dailyCellularCapMb,
                                dailyCellularUsedBytes = dailyCellularUsedBytes,
                                perTaskCellularCapMb = perTaskCellularCapMb,
                                freeNightDataEnabled = freeNightDataEnabled,
                                freeNightStartMinute = freeNightStartMinute,
                                freeNightEndMinute = freeNightEndMinute,
                                onWifiOnlyChange = onWifiOnlyChange,
                                onPauseOnMeteredChange = onPauseOnMeteredChange,
                                onDailyCapChange = onDailyCapChange,
                                onResetDailyUsage = onResetDailyUsage,
                                onPerTaskCapChange = onPerTaskCapChange,
                                onFreeNightToggle = onFreeNightToggle,
                                onOpenFreeNightDialog = onOpenFreeNightDialog,
                                onTurnOffAllLimits = onTurnOffAllDataLimits
                            )
                            BandwidthPrioritySettingsCard(
                                enabled = bandwidthPriorityMode,
                                isDataUnrestricted = isDataUnrestricted,
                                isBatteryUnrestricted = isBatteryUnrestricted,
                                onToggle = onBandwidthPriorityToggle,
                                onRequestUnrestrictedData = onRequestUnrestrictedData,
                                onRequestBatteryExemption = onRequestBatteryExemption
                            )
                            PowerNetworkSettingsContent(
                                globalSpeedLimitKbps = globalSpeedLimitKbps,
                                throttleOnlyOnMetered = throttleOnlyOnMetered,
                                onOpenSpeedLimitDialog = onOpenSpeedLimitDialog,
                                onThrottleMeteredChange = onThrottleMeteredChange,
                                schedulerEnabled = schedulerEnabled,
                                schedulerStartMinute = schedulerStartMinute,
                                schedulerEndMinute = schedulerEndMinute,
                                onSchedulerToggle = onSchedulerToggle,
                                onOpenSchedulerDialog = onOpenSchedulerDialog,
                                dnsProvider = dnsProvider,
                                onDnsProviderChange = onDnsProviderChange,
                                proxyType = proxyType,
                                proxyHost = proxyHost,
                                proxyPort = proxyPort,
                                proxyUsername = proxyUsername,
                                proxyPassword = proxyPassword,
                                onSaveProxyConfig = onSaveProxyConfig,
                                realDebridApiKey = realDebridApiKey,
                                allDebridApiKey = allDebridApiKey,
                                onSaveRealDebridKey = onSaveRealDebridKey,
                                onSaveAllDebridKey = onSaveAllDebridKey
                            )
                        }
                    }
                }
            }

            item(key = "sec_background_safety") {
                if (selectedSectionKey == null || selectedSectionKey == SettingsSection.BACKGROUND_RELIABILITY.routeKey) {
                SettingsAccordionCard(
                    title = tr(SettingsSection.BACKGROUND_RELIABILITY.title),
                    subtitle = backgroundReliabilitySummary,
                    icon = Icons.Default.Shield,
                    expanded = selectedSectionKey == SettingsSection.BACKGROUND_RELIABILITY.routeKey,
                    onToggle = { openSettingsSection(SettingsSection.BACKGROUND_RELIABILITY) },
                    showHeader = selectedSectionKey == null
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        BackgroundReliabilitySettingsCard(
                            isBatteryUnrestricted = isBatteryUnrestricted,
                            canScheduleExactAlarms = canScheduleExactAlarms,
                            autoResumeOnReconnect = autoResumeOnReconnect,
                            autoRefreshExpiredLinks = autoRefreshExpiredLinks,
                            batterySaverEnabled = batterySaverEnabled,
                            onBatterySaverChange = onBatterySaverChange,
                            onRequestBatteryExemption = onRequestBatteryExemption,
                            onRequestExactAlarms = onRequestExactAlarms,
                            onAutoResumeChange = onAutoResumeChange,
                            onAutoRefreshLinksChange = onAutoRefreshLinksChange,
                            oemGuide = oemGuide,
                            oemAutostartAllowed = oemAutostartAllowed,
                            oemAcknowledged = oemAcknowledged,
                            onOpenOemSettings = onOpenOemSettings,
                            onOemAcknowledgedChange = onOemAcknowledgedChange,
                            resumeInterruptedTransfers = resumeInterruptedTransfers,
                            onResumeInterruptedChange = onResumeInterruptedChange
                        )
                    }
                }
            
                }
            }

            item(key = "sec_storage") {
                if (selectedSectionKey == null || selectedSectionKey == SettingsSection.STORAGE.routeKey) {
                SettingsAccordionCard(
                    title = tr(SettingsSection.STORAGE.title),
                    subtitle = com.getter.ui.components.storageSettingsSummary(),
                    icon = Icons.Default.Storage,
                    expanded = selectedSectionKey == SettingsSection.STORAGE.routeKey,
                    onToggle = { openSettingsSection(SettingsSection.STORAGE) },
                    showHeader = selectedSectionKey == null
                ) {
                        Text(
                            text = tr("Save Folder"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SaveLocationSelectorRow(
                            selectedDirectoryPath = downloadDirectory,
                            selectedTreeUri = downloadDirectoryTreeUri,
                            isCustomLocation = isCustomDefaultFolder,
                            onPickFolderClick = {
                                runCatching { defaultFolderPicker.launch(null) }
                                    .onFailure {
                                        Toast.makeText(
                                            context,
                                            tr("No system folder picker available"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            },
                            onResetDefaultClick = if (isCustomDefaultFolder) {
                                {
                                    onResetDownloadDirectory()
                                    Toast.makeText(
                                        context,
                                        tr("Restored default Downloads folder"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } else null
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        CategoryFoldersRow()
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    com.getter.ui.components.StorageSettingsPanel()
                }
            
                }
            }

            item(key = "settings_group_personalisation") {
                if (selectedSectionKey == null) {
                    SettingsGroupHeader(SettingsSection.APPEARANCE.groupTitle)
                }
            }

            item(key = "sec_appearance") {
                if (selectedSectionKey == null || selectedSectionKey == SettingsSection.APPEARANCE.routeKey) {
                SettingsAccordionCard(
                    title = tr(SettingsSection.APPEARANCE.title),
                    subtitle = themeSummary(),
                    icon = Icons.Default.Palette,
                    expanded = selectedSectionKey == SettingsSection.APPEARANCE.routeKey,
                    onToggle = { openSettingsSection(SettingsSection.APPEARANCE) },
                    showHeader = selectedSectionKey == null
                ) {
                    ThemePicker()

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    AppIconPicker()

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Text(
                        text = tr("Card Size"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = tr("Size of download cards"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val cardSizes = TransferCardSize.entries
                        cardSizes.forEachIndexed { index, size ->
                            SegmentedButton(
                                selected = transferCardSize == size,
                                onClick = {
                                    if (transferCardSize != size) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onTransferCardSizeChange(size)
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index, cardSizes.size),
                                icon = {},
                                label = { AutoFitText(size.displayName) }
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SettingsQuickSwitchRow(
                        title = tr("File & Media Previews"),
                        subtitle = tr("Show thumbnails and icons on download cards"),
                        checked = showFilePreviews,
                        onCheckedChange = onShowFilePreviewsChange
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )


                }
            
                }
            }

            item(key = "sec_backup") {
                if (selectedSectionKey == null || selectedSectionKey == SettingsSection.BACKUP_RESTORE.routeKey) {
                SettingsAccordionCard(
                    title = tr(SettingsSection.BACKUP_RESTORE.title),
                    subtitle = tr("Save your settings and lists, or bring them back"),
                    icon = Icons.Default.SettingsBackupRestore,
                    expanded = selectedSectionKey == SettingsSection.BACKUP_RESTORE.routeKey,
                    onToggle = { openSettingsSection(SettingsSection.BACKUP_RESTORE) },
                    showHeader = selectedSectionKey == null
                ) {
                    com.getter.ui.components.BackupSettingsPanel()
                }
            
                }
            }

            item(key = "sec_about_updates") {
                if (selectedSectionKey == null || selectedSectionKey == SettingsSection.APP_UPDATES.routeKey) {
                val aboutSubtitle = when (appUpdateState) {
                    is AppUpdateState.Available -> tr("Update ready: v{0}", appUpdateState.release.versionName)
                    is AppUpdateState.ReadyToInstall -> tr("Ready to install: v{0}", appUpdateState.release.versionName)
                    is AppUpdateState.Downloading -> tr("Downloading v{0}…", appUpdateState.release.versionName)
                    is AppUpdateState.Checking -> tr("Checking for updates…")
                    else -> tr("Version {0}", BuildConfig.VERSION_NAME)
                }
                SettingsAccordionCard(
                    title = tr(SettingsSection.APP_UPDATES.title),
                    subtitle = aboutSubtitle,
                    icon = Icons.Default.SystemUpdate,
                    expanded = selectedSectionKey == SettingsSection.APP_UPDATES.routeKey,
                    onToggle = { openSettingsSection(SettingsSection.APP_UPDATES) },
                    showHeader = selectedSectionKey == null
                ) {
                    AboutUpdatesSettingsCard(
                        autoCheckAppUpdates = autoCheckAppUpdates,
                        onAutoCheckAppUpdatesChange = onAutoCheckAppUpdatesChange,
                        appUpdateState = appUpdateState,
                        lastAppUpdateCheckAtMs = lastAppUpdateCheckAtMs,
                        onCheckNow = onCheckAppUpdatesNow,
                        onOpenUpdateDialog = onOpenAppUpdateDialog
                    )
                }
            
                }
            }


        }
    }
}

@Composable
internal fun SettingsQuickSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        // One switch for screen readers, which then say its name too.
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun SettingsAccordionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    showHeader: Boolean = true,
    content: @Composable () -> Unit
) {
    if (showHeader) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 8.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(start = 64.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
            )
        }
    }

    if (expanded) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsGroupHeader(title: String) {
    Text(
        text = tr(title),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 8.dp, top = 18.dp, bottom = 6.dp)
    )
}
