package com.example.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.ui.graphics.vector.ImageVector

import com.example.math.ConversionCategory

object CalqRoutes {
    const val CALCULATOR = "calculator"
    const val MODES = "modes"
    const val HISTORY = "history"
    const val CONVERSIONS = "conversions"
    const val CONVERSION_CATEGORY_ARG = "category"
    const val CONVERSION_DETAIL = "conversions/{$CONVERSION_CATEGORY_ARG}"
    const val SAVED = "saved"
    const val FORMULA_LIBRARY = "formula_library"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val GRAPHING = "graphing"
    const val MATRIX = "matrix"

    fun conversionDetailRoute(category: ConversionCategory): String = "$CONVERSIONS/${category.name}"
}

enum class DrawerDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    CALCULATOR(CalqRoutes.CALCULATOR, "Calculator", Icons.Outlined.Calculate),
    MODES(CalqRoutes.MODES, "Modes", Icons.Outlined.GridView),
    HISTORY(CalqRoutes.HISTORY, "History", Icons.Outlined.History),
    CONVERSIONS(CalqRoutes.CONVERSIONS, "Conversions", Icons.Outlined.SwapHoriz),
    SAVED(CalqRoutes.SAVED, "Saved", Icons.Outlined.BookmarkBorder),
    FORMULA_LIBRARY(CalqRoutes.FORMULA_LIBRARY, "Formula Library", Icons.AutoMirrored.Outlined.MenuBook),
    SETTINGS(CalqRoutes.SETTINGS, "Settings", Icons.Outlined.Settings),
    ABOUT(CalqRoutes.ABOUT, "About", Icons.Outlined.Info);

    companion object {
        fun fromRoute(route: String?): DrawerDestination {
            return when {
                route == CalqRoutes.GRAPHING || route == CalqRoutes.MATRIX -> MODES
                route?.startsWith("${CalqRoutes.CONVERSIONS}/") == true -> CONVERSIONS
                else -> entries.firstOrNull { it.route == route } ?: CALCULATOR
            }
        }
    }
}
