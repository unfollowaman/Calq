package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// -----------------------------------------------------------------------------
// Stitch Design System — Brand & Surface Palette (Light & Dark)
// -----------------------------------------------------------------------------

// Signature Brand Accent
val StitchAccent = Color(0xFFF43F50)
val StitchOnAccentDark = Color(0xFF1E1E1E)

// Light Theme Surfaces & Neutrals
val StitchBackgroundLight = Color(0xFFF8F6F2)
val StitchSurfaceLight = Color(0xFFF8F6F2)
val StitchOnSurfaceLight = Color(0xFF111111)
val StitchOnSurfaceVariantLight = Color(0xFF5C5A56)
val StitchSurfaceDimLight = Color(0xFFECE9E2)
val StitchSurfaceBrightLight = Color(0xFFFFFFFF)
val StitchSurfaceContainerLowestLight = Color(0xFFFFFFFF)
val StitchSurfaceContainerLowLight = Color(0xFFF3F0EA)
val StitchSurfaceContainerLight = Color(0xFFECE8E0)
val StitchSurfaceContainerHighLight = Color(0xFFE4DFD6)
val StitchSurfaceContainerHighestLight = Color(0xFFDAD4CA)
val StitchOutlineLight = Color(0xFF8C8881)
val StitchOutlineVariantLight = Color(0xFFE2DFD9)
val StitchInverseSurfaceLight = Color(0xFF1C1C1A)
val StitchInverseOnSurfaceLight = Color(0xFFF5F3EE)
val StitchGridBorderLight = Color(0xFF111111)

// Light Theme Semantic Accents
val StitchPrimaryLight = Color(0xFFC91F30)
val StitchOnPrimaryLight = Color(0xFFFFFFFF)
val StitchPrimaryContainerLight = Color(0xFFFFEDEC)
val StitchOnPrimaryContainerLight = Color(0xFF680013)
val StitchSecondaryLight = Color(0xFF2B59C3)
val StitchOnSecondaryLight = Color(0xFFFFFFFF)
val StitchSecondaryContainerLight = Color(0xFFE8EEFF)
val StitchOnSecondaryContainerLight = Color(0xFF0F296B)
val StitchTertiaryLight = Color(0xFF007A63)
val StitchOnTertiaryLight = Color(0xFFFFFFFF)
val StitchTertiaryContainerLight = Color(0xFFE0F5F0)
val StitchOnTertiaryContainerLight = Color(0xFF00382B)
val StitchErrorLight = Color(0xFFBA1A1A)
val StitchOnErrorLight = Color(0xFFFFFFFF)
val StitchErrorContainerLight = Color(0xFFFFDAD6)
val StitchOnErrorContainerLight = Color(0xFF93000A)

// Dark Theme Surfaces & Neutrals
val StitchBackgroundDark = Color(0xFF141413)
val StitchSurfaceDark = Color(0xFF141413)
val StitchOnSurfaceDark = Color(0xFFF5F3EE)
val StitchOnSurfaceVariantDark = Color(0xFFA8A49C)
val StitchSurfaceDimDark = Color(0xFF0F0F0E)
val StitchSurfaceBrightDark = Color(0xFF2A2A27)
val StitchSurfaceContainerLowestDark = Color(0xFF10100F)
val StitchSurfaceContainerLowDark = Color(0xFF1C1C1A)
val StitchSurfaceContainerDark = Color(0xFF242422)
val StitchSurfaceContainerHighDark = Color(0xFF2E2E2B)
val StitchSurfaceContainerHighestDark = Color(0xFF383834)
val StitchOutlineDark = Color(0xFF73706A)
val StitchOutlineVariantDark = Color(0xFF2F2F2C)
val StitchInverseSurfaceDark = Color(0xFFF5F3EE)
val StitchInverseOnSurfaceDark = Color(0xFF1C1C1A)
val StitchGridBorderDark = Color(0xFFF5F3EE)

// Dark Theme Semantic Accents
val StitchPrimaryDark = Color(0xFFFF5A68)
val StitchOnPrimaryDark = Color(0xFF2B0005)
val StitchPrimaryContainerDark = Color(0xFF5C101B)
val StitchOnPrimaryContainerDark = Color(0xFFFFDAD9)
val StitchSecondaryDark = Color(0xFF7AA2FF)
val StitchOnSecondaryDark = Color(0xFF0A1E52)
val StitchSecondaryContainerDark = Color(0xFF1B3370)
val StitchOnSecondaryContainerDark = Color(0xFFDCE5FF)
val StitchTertiaryDark = Color(0xFF47BE9D)
val StitchOnTertiaryDark = Color(0xFF002920)
val StitchTertiaryContainerDark = Color(0xFF004D3C)
val StitchOnTertiaryContainerDark = Color(0xFFBAFFE6)
val StitchErrorDark = Color(0xFFFFB4AB)
val StitchOnErrorDark = Color(0xFF690005)
val StitchErrorContainerDark = Color(0xFF93000A)
val StitchOnErrorContainerDark = Color(0xFFFFDAD6)

// -----------------------------------------------------------------------------
// Stitch Spacing, Shape & Motion Constants
// -----------------------------------------------------------------------------

object CalqSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md12 = 12.dp
    val md = 16.dp
    val pageMargin = 16.dp
    val lg20 = 20.dp
    val lg = 24.dp
    val xl = 32.dp
    val touchTarget = 48.dp
    val divider = 1.dp
}

object CalqShapes {
    val none = RoundedCornerShape(0.dp)
    val sm = RoundedCornerShape(4.dp)
    val default = RoundedCornerShape(8.dp)
    val md = RoundedCornerShape(12.dp)
    val lg = RoundedCornerShape(16.dp)
    val full = CircleShape
}

object CalqMotion {
    const val pressDurationMs = 90
    const val keyPressInDurationMs = 65
    const val keyReleaseDurationMs = 110
    const val keyPressGlyphScale = 0.98f
    const val labelSwapDurationMs = 100
    const val microDurationMs = 140
    const val exitDurationMs = 150
    const val dropdownChevronDurationMs = 180
    const val enterDurationMs = 220
    const val hamburgerMorphDurationMs = 280
    const val themeWipeDurationMs = 440

    // Home display numeral vanish (C / AC)
    const val clearVanishDurationMs = 185
    const val clearZeroSettleDelayMs = 70
    const val clearZeroSettleDurationMs = 140
    const val allClearPulseDurationMs = 150
    const val clearVanishScale = 0.962f
    const val clearExpressionVanishScale = 0.975f
    const val clearVanishLiftDp = 8f
    const val clearExpressionLiftDp = 5f
    const val clearVanishBlurDp = 2.0f

    // 3D paper-unfold navigation drawer
    const val drawerFoldedRotationYDeg = -95f
    const val drawerOpenRotationYDeg = 0f
    const val drawerUnfoldDurationMs = 420
    const val drawerFoldDurationMs = 300
    const val drawerCameraDistanceMultiplier = 16f
    const val drawerMaxScrimAlpha = 0.44f
    const val drawerMaxCreaseAlpha = 0.42f
}

/**
 * Returns true when Android system animations are disabled (e.g. "Remove animations" accessibility setting).
 * Re-checks on lifecycle resume so toggling the system setting takes effect cleanly when returning to CALQ.
 */
@androidx.compose.runtime.Composable
fun rememberReducedMotion(): Boolean {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val readSetting: () -> Boolean = {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            !android.animation.ValueAnimator.areAnimatorsEnabled()
        } else {
            val scale = android.provider.Settings.Global.getFloat(
                context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        }
    }
    val reduced = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(readSetting()) }
    androidx.compose.runtime.DisposableEffect(lifecycleOwner, context) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                reduced.value = readSetting()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return reduced.value
}

// -----------------------------------------------------------------------------
// Unified CALQ Theme Palette (Stitch Tokens + Backwards-Compatible Aliases)
// -----------------------------------------------------------------------------

@Immutable
data class CalqThemeColors(
    // Stitch Design System Tokens
    val accent: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val background: Color,
    val surface: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val surfaceDim: Color,
    val surfaceBright: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val outline: Color,
    val outlineVariant: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val gridBorder: Color,
    val keypadCellBg: Color,
    val keypadCellPressedBg: Color,
    val keypadOperatorBg: Color,
    val keypadOperatorContent: Color,
    val keypadOperatorPressedBg: Color,
    val isDark: Boolean,

    // Legacy aliases mapped cleanly to Stitch tokens so existing tests & helpers stay valid
    val chassisBg: Color = background,
    val onChassis: Color = onSurface,
    val onChassisSubtext: Color = onSurfaceVariant,
    val chassisInputBg: Color = surfaceContainerLow,
    val chassisBorder: Color = outlineVariant,
    val screenBg: Color = if (isDark) surfaceContainerLow else surfaceContainerLowest,
    val screenInputBg: Color = if (isDark) surfaceContainer else surfaceContainerLow,
    val screenText: Color = onSurface,
    val screenSubtext: Color = onSurfaceVariant,
    val keyNumBg: Color = primary,
    val keyNumText: Color = onPrimary,
    val keyOpBg: Color = secondary,
    val keyOpText: Color = onSecondary,
    val keyUtilBg: Color = surfaceContainerHigh,
    val keyUtilText: Color = onSurface,
    val bevelHighlight: Color = Color.Transparent,
    val bevelShadow: Color = Color.Transparent
)

val LocalCalqColors = staticCompositionLocalOf {
    CalqThemeColors(
        accent = StitchAccent,
        primary = StitchPrimaryLight,
        onPrimary = StitchOnPrimaryLight,
        primaryContainer = StitchPrimaryContainerLight,
        onPrimaryContainer = StitchOnPrimaryContainerLight,
        secondary = StitchSecondaryLight,
        onSecondary = StitchOnSecondaryLight,
        secondaryContainer = StitchSecondaryContainerLight,
        onSecondaryContainer = StitchOnSecondaryContainerLight,
        tertiary = StitchTertiaryLight,
        onTertiary = StitchOnTertiaryLight,
        tertiaryContainer = StitchTertiaryContainerLight,
        onTertiaryContainer = StitchOnTertiaryContainerLight,
        error = StitchErrorLight,
        onError = StitchOnErrorLight,
        errorContainer = StitchErrorContainerLight,
        onErrorContainer = StitchOnErrorContainerLight,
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
        keypadOperatorBg = StitchAccent,
        keypadOperatorContent = Color.White,
        keypadOperatorPressedBg = StitchPrimaryLight,
        isDark = false
    )
}
