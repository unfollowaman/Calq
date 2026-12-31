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

enum class DrawerSection(val title: String) {
    WORKSPACE("Calculate"),
    LIBRARY("Library & Records"),
    APP("Application")
}

enum class DrawerDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val section: DrawerSection
) {
    CALCULATOR(CalqRoutes.CALCULATOR, "Calculator", Icons.Outlined.Calculate, DrawerSection.WORKSPACE),
    MODES(CalqRoutes.MODES, "Modes", Icons.Outlined.GridView, DrawerSection.WORKSPACE),
    CONVERSIONS(CalqRoutes.CONVERSIONS, "Conversions", Icons.Outlined.SwapHoriz, DrawerSection.WORKSPACE),
    HISTORY(CalqRoutes.HISTORY, "History", Icons.Outlined.History, DrawerSection.LIBRARY),
    SAVED(CalqRoutes.SAVED, "Saved", Icons.Outlined.BookmarkBorder, DrawerSection.LIBRARY),
    FORMULA_LIBRARY(CalqRoutes.FORMULA_LIBRARY, "Formula Library", Icons.AutoMirrored.Outlined.MenuBook, DrawerSection.LIBRARY),
    SETTINGS(CalqRoutes.SETTINGS, "Settings", Icons.Outlined.Settings, DrawerSection.APP),
    ABOUT(CalqRoutes.ABOUT, "About", Icons.Outlined.Info, DrawerSection.APP);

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
