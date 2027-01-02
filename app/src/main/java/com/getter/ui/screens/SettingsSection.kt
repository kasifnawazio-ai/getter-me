package com.getter.ui.screens

/**
 * Single source of truth for the Settings category routes and display names.
 *
 * Keep this list in the same order as the category cards in SettingsScreen.
 * Add a category only when an existing category cannot describe the setting clearly.
 */
internal enum class SettingsSection(
    val routeKey: String,
    val title: String
) {
    DOWNLOADS("downloads", "Downloads"),
    MEDIA_DOWNLOADS("media", "Media Downloads"),
    BROWSER("browser", "Browser"),
    NETWORK_DATA("network_data", "Network & Data"),
    BACKGROUND_RELIABILITY("background_safety", "Background & Reliability"),
    STORAGE("storage", "Storage"),
    APPEARANCE("appearance", "Appearance"),
    BACKUP_RESTORE("backup", "Backup & Restore"),
    APP_UPDATES("about_updates", "App Updates");

    companion object {
        fun fromRouteKey(routeKey: String?): SettingsSection? =
            entries.firstOrNull { it.routeKey == routeKey }
    }
}
