package com.getter.ui.screens

/**
 * Single source of truth for Settings routes, landing-page groups and detail-page descriptions.
 *
 * Keep this order aligned with the category entries in SettingsScreen.
 * Add a category only when an existing category cannot describe the setting clearly.
 */
internal enum class SettingsSection(
    val routeKey: String,
    val title: String,
    val description: String,
    val groupTitle: String
) {
    DOWNLOADS(
        "downloads",
        "Downloads",
        "Transfer limits, queue behaviour and downloaded-file safety",
        "DOWNLOADS & BROWSER"
    ),
    MEDIA_DOWNLOADS(
        "media",
        "Media Downloads",
        "Preferred video quality, formats and media handling",
        "DOWNLOADS & BROWSER"
    ),
    BROWSER(
        "browser",
        "Browser",
        "Popup permissions and saved website sign-ins",
        "DOWNLOADS & BROWSER"
    ),
    NETWORK_DATA(
        "network_data",
        "Network & Data",
        "Mobile data, speed controls, DNS, proxy and scheduling",
        "CONNECTIVITY & DEVICE"
    ),
    BACKGROUND_RELIABILITY(
        "background_safety",
        "Background & Reliability",
        "Battery restrictions, automatic recovery and background activity",
        "CONNECTIVITY & DEVICE"
    ),
    STORAGE(
        "storage",
        "Storage",
        "Download destinations and storage organisation",
        "CONNECTIVITY & DEVICE"
    ),
    APPEARANCE(
        "appearance",
        "Appearance",
        "Theme, app icon and download-card presentation",
        "PERSONALISATION"
    ),
    BACKUP_RESTORE(
        "backup",
        "Backup & Restore",
        "Keep a local copy of app settings and lists",
        "PERSONALISATION"
    ),
    APP_UPDATES(
        "about_updates",
        "App Updates",
        "Update availability and automatic checks",
        "PERSONALISATION"
    );

    companion object {
        fun fromRouteKey(routeKey: String?): SettingsSection? =
            entries.firstOrNull { it.routeKey == routeKey }
    }
}
