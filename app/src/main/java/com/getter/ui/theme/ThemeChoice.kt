package com.getter.ui.theme

/** The theme currently rendered by the app. */
data class ActiveTheme(val style: AppThemeStyle, val isDark: Boolean)

/** The only user-selectable theme modes. System is the default. */
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromName(raw: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

/** Stores only the requested brightness; every mode uses the same wallpaper-derived palette. */
data class ThemeChoice(val mode: ThemeMode = ThemeMode.SYSTEM) {
    fun active(phoneIsDark: Boolean): ActiveTheme {
        val dark = when (mode) {
            ThemeMode.SYSTEM -> phoneIsDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
        return ActiveTheme(
            style = if (dark) AppThemeStyle.MATERIAL_YOU_DARK else AppThemeStyle.MATERIAL_YOU_LIGHT,
            isDark = dark
        )
    }
}

/** The two internal style markers denote dynamic Material You brightness, not user-selectable palettes. */
val AppThemeStyle.isMaterialYou: Boolean
    get() = this == AppThemeStyle.MATERIAL_YOU_LIGHT || this == AppThemeStyle.MATERIAL_YOU_DARK
