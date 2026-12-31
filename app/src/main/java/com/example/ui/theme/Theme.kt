package com.example.ui.theme

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Shapes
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
    val lightPrimary = Color(accentPreset.primaryHex)
    val darkPrimary = Color(accentPreset.darkPrimaryHex)
    val accentColor = Color(accentPreset.accentHex)

    return if (darkTheme) {
        val secondary = Color(accentPreset.darkSecondaryHex)
        CalqThemeColors(
            accent = darkPrimary,
            primary = darkPrimary,
            onPrimary = Color(accentPreset.onDarkPrimaryHex),
            primaryContainer = Color(accentPreset.darkContainerHex),
            onPrimaryContainer = Color(accentPreset.onDarkContainerHex),
            secondary = secondary,
            onSecondary = Color(accentPreset.onDarkSecondaryHex),
            secondaryContainer = Color(accentPreset.darkSecondaryContainerHex),
            onSecondaryContainer = Color(accentPreset.onDarkSecondaryContainerHex),
            tertiary = StitchTertiaryDark,
            onTertiary = StitchOnTertiaryDark,
            tertiaryContainer = StitchTertiaryContainerDark,
            onTertiaryContainer = StitchOnTertiaryContainerDark,
            error = StitchErrorDark,
            onError = StitchOnErrorDark,
            errorContainer = StitchErrorContainerDark,
            onErrorContainer = StitchOnErrorContainerDark,
            background = StitchBackgroundDark,
            surface = StitchSurfaceDark,
            onSurface = StitchOnSurfaceDark,
            onSurfaceVariant = StitchOnSurfaceVariantDark,
            surfaceDim = StitchSurfaceDimDark,
            surfaceBright = StitchSurfaceBrightDark,
            surfaceContainerLowest = StitchSurfaceContainerLowestDark,
            surfaceContainerLow = StitchSurfaceContainerLowDark,
            surfaceContainer = StitchSurfaceContainerDark,
            surfaceContainerHigh = StitchSurfaceContainerHighDark,
            surfaceContainerHighest = StitchSurfaceContainerHighestDark,
            outline = StitchOutlineDark,
            outlineVariant = StitchOutlineVariantDark,
            inverseSurface = StitchInverseSurfaceDark,
            inverseOnSurface = StitchInverseOnSurfaceDark,
            gridBorder = StitchGridBorderDark,
            keypadCellBg = StitchSurfaceContainerLowDark,
            keypadCellPressedBg = StitchSurfaceContainerHighDark,
            keypadOperatorBg = darkPrimary,
            keypadOperatorContent = Color(accentPreset.onDarkPrimaryHex),
            keypadOperatorPressedBg = darkPrimary.copy(alpha = 0.85f),
            isDark = true
        )
    } else {
        CalqThemeColors(
            accent = accentColor,
            primary = lightPrimary,
            onPrimary = Color.White,
            primaryContainer = Color(accentPreset.lightContainerHex),
            onPrimaryContainer = Color(accentPreset.onLightContainerHex),
            secondary = Color(accentPreset.secondaryHex),
            onSecondary = StitchOnSecondaryLight,
            secondaryContainer = Color(accentPreset.lightSecondaryContainerHex),
            onSecondaryContainer = Color(accentPreset.onLightSecondaryContainerHex),
            tertiary = StitchTertiaryLight,
            onTertiary = StitchOnTertiaryLight,
            tertiaryContainer = StitchTertiaryContainerLight,
            onTertiaryContainer = StitchOnTertiaryContainerLight,
            error = StitchErrorLight,
            onError = StitchOnErrorLight,
            errorContainer = StitchErrorContainerLight,
            onErrorContainer = Color(0xFF93000A),
            background = StitchBackgroundLight,
            surface = StitchSurfaceLight,
            onSurface = StitchOnSurfaceLight,
            onSurfaceVariant = StitchOnSurfaceVariantLight,
            surfaceDim = StitchSurfaceDimLight,
            surfaceBright = StitchSurfaceBrightLight,
            surfaceContainerLowest = StitchSurfaceContainerLowestLight,
            surfaceContainerLow = StitchSurfaceContainerLowLight,
            surfaceContainer = StitchSurfaceContainerLight,
            surfaceContainerHigh = StitchSurfaceContainerHighLight,
            surfaceContainerHighest = StitchSurfaceContainerHighestLight,
            outline = StitchOutlineLight,
            outlineVariant = StitchOutlineVariantLight,
            inverseSurface = StitchInverseSurfaceLight,
            inverseOnSurface = StitchInverseOnSurfaceLight,
            gridBorder = StitchGridBorderLight,
            keypadCellBg = StitchSurfaceContainerLowestLight,
            keypadCellPressedBg = StitchSurfaceContainerLowLight,
            keypadOperatorBg = lightPrimary,
            keypadOperatorContent = Color.White,
            keypadOperatorPressedBg = Color(accentPreset.onLightContainerHex),
            isDark = false
        )
    }
}

internal fun buildCalqMaterialColorScheme(calqColors: CalqThemeColors): ColorScheme {
    return if (calqColors.isDark) {
        darkColorScheme(
            primary = calqColors.primary,
            onPrimary = calqColors.onPrimary,
            primaryContainer = calqColors.primaryContainer,
            onPrimaryContainer = calqColors.onPrimaryContainer,
            secondary = calqColors.secondary,
            onSecondary = calqColors.onSecondary,
            secondaryContainer = calqColors.secondaryContainer,
            onSecondaryContainer = calqColors.onSecondaryContainer,
            tertiary = calqColors.tertiary,
            onTertiary = calqColors.onTertiary,
            tertiaryContainer = calqColors.tertiaryContainer,
            onTertiaryContainer = calqColors.onTertiaryContainer,
            error = calqColors.error,
            onError = calqColors.onError,
            errorContainer = calqColors.errorContainer,
            onErrorContainer = calqColors.onErrorContainer,
            background = calqColors.background,
            onBackground = calqColors.onSurface,
            surface = calqColors.surface,
            onSurface = calqColors.onSurface,
            surfaceVariant = calqColors.surfaceContainer,
            onSurfaceVariant = calqColors.onSurfaceVariant,
            surfaceDim = calqColors.surfaceDim,
            surfaceBright = calqColors.surfaceBright,
            surfaceContainerLowest = calqColors.surfaceContainerLowest,
            surfaceContainerLow = calqColors.surfaceContainerLow,
            surfaceContainer = calqColors.surfaceContainer,
            surfaceContainerHigh = calqColors.surfaceContainerHigh,
            surfaceContainerHighest = calqColors.surfaceContainerHighest,
            outline = calqColors.outline,
            outlineVariant = calqColors.outlineVariant,
            inverseSurface = calqColors.inverseSurface,
            inverseOnSurface = calqColors.inverseOnSurface,
            inversePrimary = StitchPrimaryLight
        )
    } else {
        lightColorScheme(
            primary = calqColors.primary,
            onPrimary = calqColors.onPrimary,
            primaryContainer = calqColors.primaryContainer,
            onPrimaryContainer = calqColors.onPrimaryContainer,
            secondary = calqColors.secondary,
            onSecondary = calqColors.onSecondary,
            secondaryContainer = calqColors.secondaryContainer,
            onSecondaryContainer = calqColors.onSecondaryContainer,
            tertiary = calqColors.tertiary,
            onTertiary = calqColors.onTertiary,
            tertiaryContainer = calqColors.tertiaryContainer,
            onTertiaryContainer = calqColors.onTertiaryContainer,
            error = calqColors.error,
            onError = calqColors.onError,
            errorContainer = calqColors.errorContainer,
            onErrorContainer = calqColors.onErrorContainer,
            background = calqColors.background,
            onBackground = calqColors.onSurface,
            surface = calqColors.surface,
            onSurface = calqColors.onSurface,
            surfaceVariant = calqColors.surfaceContainer,
            onSurfaceVariant = calqColors.onSurfaceVariant,
            surfaceDim = calqColors.surfaceDim,
            surfaceBright = calqColors.surfaceBright,
            surfaceContainerLowest = calqColors.surfaceContainerLowest,
            surfaceContainerLow = calqColors.surfaceContainerLow,
            surfaceContainer = calqColors.surfaceContainer,
            surfaceContainerHigh = calqColors.surfaceContainerHigh,
            surfaceContainerHighest = calqColors.surfaceContainerHighest,
            outline = calqColors.outline,
            outlineVariant = calqColors.outlineVariant,
            inverseSurface = calqColors.inverseSurface,
            inverseOnSurface = calqColors.inverseOnSurface,
            inversePrimary = StitchPrimaryDark
        )
    }
}

private val CalqMaterialShapes = Shapes(
    extraSmall = CalqShapes.sm,
    small = CalqShapes.default,
    medium = CalqShapes.md,
    large = CalqShapes.lg,
    extraLarge = CalqShapes.lg
)

/**
 * Stitch-styled OutlinedTextField colors for primary surfaces (Search, Graphing input, Dialogs).
 */
@Composable
fun calqChassisTextFieldColors(): TextFieldColors {
    val colors = LocalCalqColors.current
    val container = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.onSurface,
        unfocusedTextColor = colors.onSurface,
        disabledTextColor = colors.onSurfaceVariant.copy(alpha = 0.6f),
        errorTextColor = colors.onSurface,
        focusedContainerColor = container,
        unfocusedContainerColor = container,
        disabledContainerColor = colors.surfaceContainerLow,
        errorContainerColor = container,
        cursorColor = colors.primary,
        errorCursorColor = colors.error,
        focusedBorderColor = colors.onSurface,
        unfocusedBorderColor = colors.outlineVariant,
        disabledBorderColor = colors.outlineVariant,
        errorBorderColor = colors.error,
        focusedLabelColor = colors.onSurface,
        unfocusedLabelColor = colors.onSurfaceVariant,
        disabledLabelColor = colors.onSurfaceVariant.copy(alpha = 0.6f),
        errorLabelColor = colors.error,
        focusedPlaceholderColor = colors.onSurfaceVariant,
        unfocusedPlaceholderColor = colors.onSurfaceVariant,
        focusedLeadingIconColor = colors.onSurface,
        unfocusedLeadingIconColor = colors.onSurfaceVariant,
        focusedTrailingIconColor = colors.onSurface,
        unfocusedTrailingIconColor = colors.onSurfaceVariant,
        focusedSupportingTextColor = colors.onSurfaceVariant,
        unfocusedSupportingTextColor = colors.onSurfaceVariant,
        errorSupportingTextColor = colors.error
    )
}

/**
 * Stitch-styled OutlinedTextField colors for recessed inputs (Matrix cells, Converter input).
 */
@Composable
fun calqScreenTextFieldColors(): TextFieldColors {
    val colors = LocalCalqColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.onSurface,
        unfocusedTextColor = colors.onSurface,
        disabledTextColor = colors.onSurfaceVariant.copy(alpha = 0.6f),
        errorTextColor = colors.onSurface,
        focusedContainerColor = colors.surfaceContainerLow,
        unfocusedContainerColor = colors.surfaceContainerLow,
        disabledContainerColor = colors.surfaceContainerLow.copy(alpha = 0.7f),
        errorContainerColor = colors.errorContainer.copy(alpha = 0.35f),
        cursorColor = colors.primary,
        errorCursorColor = colors.error,
        focusedBorderColor = colors.primary,
        unfocusedBorderColor = colors.gridBorder,
        disabledBorderColor = colors.outlineVariant,
        errorBorderColor = colors.error,
        focusedLabelColor = colors.primary,
        unfocusedLabelColor = colors.onSurfaceVariant,
        disabledLabelColor = colors.onSurfaceVariant.copy(alpha = 0.6f),
        errorLabelColor = colors.error,
        focusedPlaceholderColor = colors.onSurfaceVariant,
        unfocusedPlaceholderColor = colors.onSurfaceVariant,
        focusedLeadingIconColor = colors.primary,
        unfocusedLeadingIconColor = colors.onSurfaceVariant,
        focusedTrailingIconColor = colors.onSurface,
        unfocusedTrailingIconColor = colors.onSurfaceVariant,
        focusedSupportingTextColor = colors.onSurfaceVariant,
        unfocusedSupportingTextColor = colors.onSurfaceVariant,
        errorSupportingTextColor = colors.error
    )
}

@Composable
fun calqScreenSwitchColors(): SwitchColors {
    val colors = LocalCalqColors.current
    return SwitchDefaults.colors(
        checkedThumbColor = colors.surfaceContainerLowest,
        checkedTrackColor = colors.onSurface,
        checkedBorderColor = colors.onSurface,
        uncheckedThumbColor = colors.onSurface,
        uncheckedTrackColor = colors.surfaceContainerHighest,
        uncheckedBorderColor = colors.outlineVariant,
        disabledCheckedThumbColor = colors.surfaceContainerLowest.copy(alpha = 0.6f),
        disabledCheckedTrackColor = colors.onSurface.copy(alpha = 0.4f),
        disabledUncheckedThumbColor = colors.onSurfaceVariant.copy(alpha = 0.6f),
        disabledUncheckedTrackColor = colors.surfaceContainer.copy(alpha = 0.5f),
        disabledUncheckedBorderColor = colors.outlineVariant.copy(alpha = 0.4f)
    )
}

@Composable
fun calqScreenRadioColors(): RadioButtonColors {
    val colors = LocalCalqColors.current
    return RadioButtonDefaults.colors(
        selectedColor = colors.primary,
        unselectedColor = colors.onSurfaceVariant,
        disabledSelectedColor = colors.primary.copy(alpha = 0.4f),
        disabledUnselectedColor = colors.onSurfaceVariant.copy(alpha = 0.4f)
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

    val reducedMotion = LocalReducedMotion.current ?: rememberObservedReducedMotion()

    @OptIn(ExperimentalFoundationApi::class)
    CompositionLocalProvider(
        LocalCalqColors provides calqColors,
        LocalReducedMotion provides reducedMotion,
        LocalOverscrollConfiguration provides null
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalqTypography,
            shapes = CalqMaterialShapes,
            content = content
        )
    }
}
