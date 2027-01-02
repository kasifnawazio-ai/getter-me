package com.getter.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.getter.R

/**
 * Google Sans Flex supplies the ROND, opsz, GRAD and wght axes.
 * Headings use a rounder, heavier instance; body copy stays less rounded for comfortable reading.
 * The font is fetched at build time from a pinned upstream Git blob and checksum-verified.
 */
@OptIn(ExperimentalTextApi::class)
private fun flexFont(
    weight: FontWeight,
    roundness: Float,
    opticalSize: Float,
    grade: Float = 0f
) = Font(
    R.font.google_sans_flex,
    weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight),
        FontVariation.Setting("ROND", roundness),
        FontVariation.Setting("opsz", opticalSize),
        FontVariation.Setting("GRAD", grade)
    )
)

@OptIn(ExperimentalTextApi::class)
private val BodyFontFamily = FontFamily(
    flexFont(FontWeight.Normal, 24f, 14f),
    flexFont(FontWeight.Medium, 24f, 14f),
    flexFont(FontWeight.SemiBold, 24f, 14f),
    flexFont(FontWeight.Bold, 24f, 14f)
)

@OptIn(ExperimentalTextApi::class)
private val ExpressiveFontFamily = FontFamily(
    flexFont(FontWeight.Medium, 68f, 28f, 12f),
    flexFont(FontWeight.SemiBold, 72f, 32f, 16f),
    flexFont(FontWeight.Bold, 76f, 36f, 20f),
    flexFont(FontWeight.ExtraBold, 80f, 48f, 24f)
)

/** A single Material 3 type scale with expressive display typography and readable body text. */
fun buildTypography(): Typography = Typography(
    displayLarge = TextStyle(fontFamily = ExpressiveFontFamily, fontWeight = FontWeight.Bold, fontSize = 57.sp, lineHeight = 64.sp),
    displayMedium = TextStyle(fontFamily = ExpressiveFontFamily, fontWeight = FontWeight.Bold, fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall = TextStyle(fontFamily = ExpressiveFontFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontFamily = ExpressiveFontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = ExpressiveFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontFamily = ExpressiveFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = ExpressiveFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = ExpressiveFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = ExpressiveFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = BodyFontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = BodyFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = BodyFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = BodyFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = BodyFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp)
)

@Composable
private fun animColor(target: Color, label: String): Color {
    val color by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 240),
        label = label
    )
    return color
}

@Composable
private fun animatedColorScheme(target: ColorScheme): ColorScheme {
    return target.copy(
        primary = animColor(target.primary, "primary"),
        onPrimary = animColor(target.onPrimary, "onPrimary"),
        primaryContainer = animColor(target.primaryContainer, "primaryContainer"),
        onPrimaryContainer = animColor(target.onPrimaryContainer, "onPrimaryContainer"),
        secondary = animColor(target.secondary, "secondary"),
        secondaryContainer = animColor(target.secondaryContainer, "secondaryContainer"),
        onSecondaryContainer = animColor(target.onSecondaryContainer, "onSecondaryContainer"),
        tertiary = animColor(target.tertiary, "tertiary"),
        tertiaryContainer = animColor(target.tertiaryContainer, "tertiaryContainer"),
        onTertiaryContainer = animColor(target.onTertiaryContainer, "onTertiaryContainer"),
        background = animColor(target.background, "background"),
        onBackground = animColor(target.onBackground, "onBackground"),
        surface = animColor(target.surface, "surface"),
        onSurface = animColor(target.onSurface, "onSurface"),
        surfaceVariant = animColor(target.surfaceVariant, "surfaceVariant"),
        onSurfaceVariant = animColor(target.onSurfaceVariant, "onSurfaceVariant"),
        surfaceContainerLowest = animColor(target.surfaceContainerLowest, "surfaceContainerLowest"),
        surfaceContainerLow = animColor(target.surfaceContainerLow, "surfaceContainerLow"),
        surfaceContainer = animColor(target.surfaceContainer, "surfaceContainer"),
        surfaceContainerHigh = animColor(target.surfaceContainerHigh, "surfaceContainerHigh"),
        surfaceContainerHighest = animColor(target.surfaceContainerHighest, "surfaceContainerHighest"),
        outline = animColor(target.outline, "outline"),
        outlineVariant = animColor(target.outlineVariant, "outlineVariant"),
        error = animColor(target.error, "error"),
        errorContainer = animColor(target.errorContainer, "errorContainer"),
        onErrorContainer = animColor(target.onErrorContainer, "onErrorContainer")
    )
}

@Composable
fun GetterTheme(
    theme: ActiveTheme,
    content: @Composable () -> Unit
) {
    val isDark = theme.isDark
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val wallpaper by remember { WallpaperColors.main(context) }.collectAsStateWithLifecycle()
    val targetScheme = remember(isDark, configuration, wallpaper) {
        WallpaperColors.scheme(context, isDark)
            ?: WallpaperColors.schemeFrom(0xFF5F7869.toInt(), isDark)
    }
    val smoothColorScheme = animatedColorScheme(targetScheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.Transparent.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
            // Websites with a light and a dark version read this.
            window.context.theme.applyStyle(if (isDark) R.style.DarkWebsites else R.style.LightWebsites, true)
        }
    }

    MaterialTheme(
        colorScheme = smoothColorScheme,
        typography = buildTypography(),
        content = content
    )
}
