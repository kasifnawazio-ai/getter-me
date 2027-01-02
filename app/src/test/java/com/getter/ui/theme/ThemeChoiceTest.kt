package com.getter.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeChoiceTest {
    @Test
    fun systemModeFollowsTheCurrentPhoneBrightness() {
        val choice = ThemeChoice()
        assertEquals(ActiveTheme(AppThemeStyle.MATERIAL_YOU_LIGHT, false), choice.active(phoneIsDark = false))
        assertEquals(ActiveTheme(AppThemeStyle.MATERIAL_YOU_DARK, true), choice.active(phoneIsDark = true))
    }

    @Test
    fun lightAndDarkModesStayIndependentOfThePhone() {
        assertEquals(
            ActiveTheme(AppThemeStyle.MATERIAL_YOU_LIGHT, false),
            ThemeChoice(ThemeMode.LIGHT).active(phoneIsDark = true)
        )
        assertEquals(
            ActiveTheme(AppThemeStyle.MATERIAL_YOU_DARK, true),
            ThemeChoice(ThemeMode.DARK).active(phoneIsDark = false)
        )
    }

    @Test
    fun invalidStoredModeFallsBackToSystem() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromName("not-a-mode"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromName(null))
    }
}
