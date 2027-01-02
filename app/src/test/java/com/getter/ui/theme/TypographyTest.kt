package com.getter.ui.theme

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TypographyTest {
    @Test
    fun allMaterialStylesUseTheUnifiedFontScale() {
        val typography = buildTypography()
        val styles = listOf(
            typography.displayLarge, typography.displayMedium, typography.displaySmall,
            typography.headlineLarge, typography.headlineMedium, typography.headlineSmall,
            typography.titleLarge, typography.titleMedium, typography.titleSmall,
            typography.bodyLarge, typography.bodyMedium, typography.bodySmall,
            typography.labelLarge, typography.labelMedium, typography.labelSmall
        )
        for (style in styles) {
            assertNotNull(style.fontFamily)
            assertTrue(style.fontSize.value > 0f)
            assertTrue(style.lineHeight.value >= style.fontSize.value)
            assertTrue(style.letterSpacing.value.isNaN() || style.letterSpacing.value >= 0f)
        }
    }
}
