package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.example.data.preferences.AccentColorPreset

internal fun buildCalqPalette(
    darkTheme: Boolean,
    accentPreset: AccentColorPreset
): CalqThemeColors {
    val primaryKey = Color(accentPreset.primaryHex)
    val operatorKey = Color(accentPreset.secondaryHex)

    return if (darkTheme) {
        CalqThemeColors(
            chassisBg = CalqCharcoalChassisDark,
            onChassis = CalqOnChassisDark,
            onChassisSubtext = CalqOnChassisSubtextDark,
            chassisInputBg = CalqChassisInputBgDark,
            chassisBorder = CalqChassisBorderDark,
            screenBg = CalqScreenBgDark,
            screenInputBg = CalqScreenInputBgDark,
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
            onChassis = CalqOnChassisLight,
            onChassisSubtext = CalqOnChassisSubtextLight,
            chassisInputBg = CalqChassisInputBgLight,
            chassisBorder = CalqChassisBorderLight,
            screenBg = CalqScreenBgLight,
            screenInputBg = CalqScreenInputBgLight,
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

internal fun buildCalqMaterialColorScheme(calqColors: CalqThemeColors): ColorScheme {
    return if (calqColors.isDark) {
        darkColorScheme(
            primary = calqColors.keyNumBg,
            onPrimary = calqColors.keyNumText,
            secondary = calqColors.keyOpBg,
            onSecondary = calqColors.keyOpText,
            tertiary = calqColors.keyUtilBg,
            onTertiary = calqColors.keyUtilText,
            background = calqColors.chassisBg,
            onBackground = calqColors.onChassis,
            surface = calqColors.chassisBg,
            onSurface = calqColors.onChassis,
            surfaceVariant = calqColors.chassisInputBg,
            onSurfaceVariant = calqColors.onChassisSubtext,
            surfaceContainer = calqColors.chassisInputBg,
            surfaceContainerHigh = calqColors.chassisInputBg,
            outline = calqColors.onChassisSubtext,
            outlineVariant = calqColors.chassisBorder,
            error = calqColors.keyNumBg,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = calqColors.keyNumBg,
            onPrimary = calqColors.keyNumText,
            secondary = calqColors.keyOpBg,
            onSecondary = calqColors.keyOpText,
            tertiary = calqColors.keyUtilBg,
            onTertiary = calqColors.keyUtilText,
            background = calqColors.chassisBg,
            onBackground = calqColors.onChassis,
            surface = calqColors.chassisBg,
            onSurface = calqColors.onChassis,
            surfaceVariant = calqColors.chassisInputBg,
            onSurfaceVariant = calqColors.onChassisSubtext,
            surfaceContainer = calqColors.chassisInputBg,
            surfaceContainerHigh = calqColors.chassisInputBg,
            outline = calqColors.onChassisSubtext,
            outlineVariant = calqColors.chassisBorder,
            error = calqColors.keyNumBg,
            onError = Color.White
        )
    }
}

/**
 * Explicit high-contrast colors for OutlinedTextFields placed on chassisBg
 * (e.g., Search bars, Graphing function input, and AlertDialogs).
 */
@Composable
fun calqChassisTextFieldColors(): TextFieldColors {
    val colors = LocalCalqColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.onChassis,
        unfocusedTextColor = colors.onChassis,
        disabledTextColor = colors.onChassisSubtext.copy(alpha = 0.6f),
        errorTextColor = colors.onChassis,
        focusedContainerColor = colors.chassisInputBg,
        unfocusedContainerColor = colors.chassisInputBg,
        disabledContainerColor = colors.chassisInputBg.copy(alpha = 0.6f),
        errorContainerColor = colors.chassisInputBg,
        cursorColor = colors.keyNumBg,
        errorCursorColor = colors.keyNumBg,
        focusedBorderColor = colors.keyOpBg,
        unfocusedBorderColor = colors.onChassisSubtext.copy(alpha = 0.55f),
        disabledBorderColor = colors.chassisBorder,
        errorBorderColor = colors.keyNumBg,
        focusedLabelColor = colors.keyOpBg,
        unfocusedLabelColor = colors.onChassisSubtext,
        disabledLabelColor = colors.onChassisSubtext.copy(alpha = 0.6f),
        errorLabelColor = colors.keyNumBg,
        focusedPlaceholderColor = colors.onChassisSubtext,
        unfocusedPlaceholderColor = colors.onChassisSubtext,
        focusedLeadingIconColor = colors.keyOpBg,
        unfocusedLeadingIconColor = colors.onChassisSubtext,
        focusedTrailingIconColor = colors.onChassis,
        unfocusedTrailingIconColor = colors.onChassisSubtext,
        focusedSupportingTextColor = colors.onChassisSubtext,
        unfocusedSupportingTextColor = colors.onChassisSubtext,
        errorSupportingTextColor = colors.keyNumBg
    )
}

/**
 * Explicit high-contrast colors for OutlinedTextFields placed inside inverted screenBg cards
 * (e.g., UnitConverterScreen and MatrixScreen).
 */
@Composable
fun calqScreenTextFieldColors(): TextFieldColors {
    val colors = LocalCalqColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.screenText,
        unfocusedTextColor = colors.screenText,
        disabledTextColor = colors.screenSubtext.copy(alpha = 0.6f),
        errorTextColor = colors.screenText,
        focusedContainerColor = colors.screenInputBg,
        unfocusedContainerColor = colors.screenInputBg,
        disabledContainerColor = colors.screenInputBg.copy(alpha = 0.6f),
        errorContainerColor = colors.screenInputBg,
        cursorColor = colors.keyNumBg,
        errorCursorColor = colors.keyNumBg,
        focusedBorderColor = colors.keyOpBg,
        unfocusedBorderColor = colors.screenSubtext.copy(alpha = 0.6f),
        disabledBorderColor = colors.screenSubtext.copy(alpha = 0.3f),
        errorBorderColor = colors.keyNumBg,
        focusedLabelColor = colors.keyOpBg,
        unfocusedLabelColor = colors.screenSubtext,
        disabledLabelColor = colors.screenSubtext.copy(alpha = 0.6f),
        errorLabelColor = colors.keyNumBg,
        focusedPlaceholderColor = colors.screenSubtext,
        unfocusedPlaceholderColor = colors.screenSubtext,
        focusedLeadingIconColor = colors.keyOpBg,
        unfocusedLeadingIconColor = colors.screenSubtext,
        focusedTrailingIconColor = colors.screenText,
        unfocusedTrailingIconColor = colors.screenSubtext,
        focusedSupportingTextColor = colors.screenSubtext,
        unfocusedSupportingTextColor = colors.screenSubtext,
        errorSupportingTextColor = colors.keyNumBg
    )
}

/**
 * High-contrast Switch colors for controls rendered inside inverted screenBg cards.
 */
@Composable
fun calqScreenSwitchColors(): SwitchColors {
    val colors = LocalCalqColors.current
    return SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = colors.keyNumBg,
        checkedBorderColor = colors.keyNumBg,
        uncheckedThumbColor = colors.screenText,
        uncheckedTrackColor = colors.screenInputBg,
        uncheckedBorderColor = colors.screenSubtext,
        disabledCheckedThumbColor = Color.White.copy(alpha = 0.6f),
        disabledCheckedTrackColor = colors.keyNumBg.copy(alpha = 0.4f),
        disabledUncheckedThumbColor = colors.screenSubtext.copy(alpha = 0.6f),
        disabledUncheckedTrackColor = colors.screenInputBg.copy(alpha = 0.5f),
        disabledUncheckedBorderColor = colors.screenSubtext.copy(alpha = 0.4f)
    )
}

/**
 * High-contrast RadioButton colors for controls rendered inside inverted screenBg cards.
 */
@Composable
fun calqScreenRadioColors(): RadioButtonColors {
    val colors = LocalCalqColors.current
    return RadioButtonDefaults.colors(
        selectedColor = colors.keyNumBg,
        unselectedColor = colors.screenSubtext,
        disabledSelectedColor = colors.keyNumBg.copy(alpha = 0.4f),
        disabledUnselectedColor = colors.screenSubtext.copy(alpha = 0.4f)
    )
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
        buildCalqMaterialColorScheme(calqColors)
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
