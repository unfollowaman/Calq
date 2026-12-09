package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val CalqLightPalette = CalqThemeColors(
    chassisBg = CalqSandChassisLight,
    chassisBorder = CalqChassisBorderLight,
    screenBg = CalqScreenBgLight,
    screenText = CalqScreenTextLight,
    screenSubtext = CalqScreenSubtextLight,
    keyNumBg = CalqKeyNumBgLight,
    keyNumText = CalqKeyNumTextLight,
    keyOpBg = CalqKeyOpBgLight,
    keyOpText = CalqKeyOpTextLight,
    keyUtilBg = CalqKeyUtilBgLight,
    keyUtilText = CalqKeyUtilTextLight,
    bevelHighlight = CalqBevelHighlightLight,
    bevelShadow = CalqBevelShadowLight,
    isDark = false
)

private val CalqDarkPalette = CalqThemeColors(
    chassisBg = CalqCharcoalChassisDark,
    chassisBorder = CalqChassisBorderDark,
    screenBg = CalqScreenBgDark,
    screenText = CalqScreenTextDark,
    screenSubtext = CalqScreenSubtextDark,
    keyNumBg = CalqKeyNumBgDark,
    keyNumText = CalqKeyNumTextDark,
    keyOpBg = CalqKeyOpBgDark,
    keyOpText = CalqKeyOpTextDark,
    keyUtilBg = CalqKeyUtilBgDark,
    keyUtilText = CalqKeyUtilTextDark,
    bevelHighlight = CalqBevelHighlightDark,
    bevelShadow = CalqBevelShadowDark,
    isDark = true
)

private val LightColorScheme = lightColorScheme(
    primary = CalqKeyNumBgLight,
    secondary = CalqKeyOpBgLight,
    tertiary = CalqKeyUtilBgLight,
    background = CalqSandChassisLight,
    surface = CalqScreenBgLight,
    onPrimary = CalqKeyNumTextLight,
    onSecondary = CalqKeyOpTextLight,
    onBackground = CalqScreenBgLight,
    onSurface = CalqScreenTextLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CalqKeyNumBgDark,
    secondary = CalqKeyOpBgDark,
    tertiary = CalqKeyUtilBgDark,
    background = CalqCharcoalChassisDark,
    surface = CalqScreenBgDark,
    onPrimary = CalqKeyNumTextDark,
    onSecondary = CalqKeyOpTextDark,
    onBackground = CalqScreenBgDark,
    onSurface = CalqScreenTextDark
)

@Composable
fun CalqTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val calqColors = if (darkTheme) CalqDarkPalette else CalqLightPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalCalqColors provides calqColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalqTypography,
            content = content
        )
    }
}
