package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Theme (Warm sand/beige chassis + Charcoal screen)
val CalqSandChassisLight = Color(0xFFE4DCD3)
val CalqScreenBgLight = Color(0xFF1E2124)
val CalqScreenTextLight = Color(0xFFE5DDD3)
val CalqScreenSubtextLight = Color(0xFF868B91)
val CalqKeyNumBgLight = Color(0xFFE75A4D)
val CalqKeyNumTextLight = Color(0xFFFFFFFF)
val CalqKeyOpBgLight = Color(0xFF6B8FA7)
val CalqKeyOpTextLight = Color(0xFFFFFFFF)
val CalqKeyUtilBgLight = Color(0xFF8E9196)
val CalqKeyUtilTextLight = Color(0xFFFFFFFF)
val CalqBevelHighlightLight = Color(0x35FFFFFF)
val CalqBevelShadowLight = Color(0x2E000000)
val CalqChassisBorderLight = Color(0xFFD6CBC0)

// Dark Theme (Matte charcoal chassis + Warm cream screen)
val CalqCharcoalChassisDark = Color(0xFF1B1D1F)
val CalqScreenBgDark = Color(0xFFE5DDD3)
val CalqScreenTextDark = Color(0xFF1B1D1F)
val CalqScreenSubtextDark = Color(0xFF6D6A64)
val CalqKeyNumBgDark = Color(0xFFE75A4D)
val CalqKeyNumTextDark = Color(0xFFFFFFFF)
val CalqKeyOpBgDark = Color(0xFF6B8FA7)
val CalqKeyOpTextDark = Color(0xFFFFFFFF)
val CalqKeyUtilBgDark = Color(0xFF43474B)
val CalqKeyUtilTextDark = Color(0xFFE5DDD3)
val CalqBevelHighlightDark = Color(0x25FFFFFF)
val CalqBevelShadowDark = Color(0x55000000)
val CalqChassisBorderDark = Color(0xFF2C2F33)

@Immutable
data class CalqThemeColors(
    val chassisBg: Color,
    val chassisBorder: Color,
    val screenBg: Color,
    val screenText: Color,
    val screenSubtext: Color,
    val keyNumBg: Color,
    val keyNumText: Color,
    val keyOpBg: Color,
    val keyOpText: Color,
    val keyUtilBg: Color,
    val keyUtilText: Color,
    val bevelHighlight: Color,
    val bevelShadow: Color,
    val isDark: Boolean
)

val LocalCalqColors = staticCompositionLocalOf {
    CalqThemeColors(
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
}
