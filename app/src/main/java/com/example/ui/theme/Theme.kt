package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.example.data.preferences.AccentColorPreset

private fun buildCalqPalette(
    darkTheme: Boolean,
    accentPreset: AccentColorPreset
): CalqThemeColors {
    val primaryKey = Color(accentPreset.primaryHex)
    val operatorKey = Color(accentPreset.secondaryHex)

    return if (darkTheme) {
        CalqThemeColors(
            chassisBg = CalqCharcoalChassisDark,
            chassisBorder = CalqChassisBorderDark,
            screenBg = CalqScreenBgDark,
            screenText = CalqScreenTextDark,
            screenSubtext = CalqScreenSubtextDark,
            keyNumBg = primaryKey,
            keyNumText = CalqKeyNumTextDark,
            keyOpBg = operatorKey,
            keyOpText = CalqKeyOpTextDark,
            keyUtilBg = CalqKeyUtilBgDark,
            keyUtilText = CalqKeyUtilTextDark,
            bevelHighlight = CalqBevelHighlightDark,
            bevelShadow = CalqBevelShadowDark,
            isDark = true
        )
    } else {
        CalqThemeColors(
            chassisBg = CalqSandChassisLight,
            chassisBorder = CalqChassisBorderLight,
            screenBg = CalqScreenBgLight,
            screenText = CalqScreenTextLight,
            screenSubtext = CalqScreenSubtextLight,
            keyNumBg = primaryKey,
            keyNumText = CalqKeyNumTextLight,
            keyOpBg = operatorKey,
            keyOpText = CalqKeyOpTextLight,
            keyUtilBg = CalqKeyUtilBgLight,
            keyUtilText = CalqKeyUtilTextLight,
            bevelHighlight = CalqBevelHighlightLight,
            bevelShadow = CalqBevelShadowLight,
            isDark = false
        )
    }
}

@Composable
fun CalqTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentPreset: AccentColorPreset = AccentColorPreset.CORAL_SLATE,
    content: @Composable () -> Unit
) {
    val calqColors = remember(darkTheme, accentPreset) {
        buildCalqPalette(darkTheme, accentPreset)
    }

    val colorScheme = remember(calqColors) {
        if (calqColors.isDark) {
            darkColorScheme(
                primary = calqColors.keyNumBg,
                secondary = calqColors.keyOpBg,
                tertiary = calqColors.keyUtilBg,
                background = calqColors.chassisBg,
                surface = calqColors.screenBg,
                onPrimary = calqColors.keyNumText,
                onSecondary = calqColors.keyOpText,
                onBackground = calqColors.screenBg,
                onSurface = calqColors.screenText
            )
        } else {
            lightColorScheme(
                primary = calqColors.keyNumBg,
                secondary = calqColors.keyOpBg,
                tertiary = calqColors.keyUtilBg,
                background = calqColors.chassisBg,
                surface = calqColors.screenBg,
                onPrimary = calqColors.keyNumText,
                onSecondary = calqColors.keyOpText,
                onBackground = calqColors.screenBg,
                onSurface = calqColors.screenText
            )
        }
    }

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
