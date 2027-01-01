package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.components.elasticOverscroll
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.viewmodel.CalculatorMode

@Composable
fun ModesScreen(
    currentCalculatorMode: CalculatorMode,
    onOpenMenu: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    onSelectStandard: () -> Unit,
    onSelectScientific: () -> Unit,
    onSelectGraphing: () -> Unit,
    onSelectMatrix: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .testTag("modes_screen")
    ) {
        CalqSectionTopBar(
            title = "Modes",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .elasticOverscroll(Orientation.Vertical),
            contentPadding = PaddingValues(CalqSpacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ModeOptionCard(
                    title = "Standard",
                    description = "Basic arithmetic, percentages, sign toggle, and live expression preview.",
                    icon = Icons.Outlined.Calculate,
                    isActive = currentCalculatorMode == CalculatorMode.STANDARD,
                    testTag = "mode_card_standard",
                    onClick = onSelectStandard
                )
            }
            item {
                ModeOptionCard(
                    title = "Scientific",
                    description = "Trigonometry (DEG/RAD), inverse functions, logarithms, roots, powers, and factorials.",
                    icon = Icons.Outlined.Functions,
                    isActive = currentCalculatorMode == CalculatorMode.SCIENTIFIC,
                    testTag = "mode_card_scientific",
                    onClick = onSelectScientific
                )
            }
            item {
                ModeOptionCard(
                    title = "Graphing",
                    description = "2D Cartesian plotter for y = f(x) functions with multi-curve overlays, zoom, and pan.",
                    icon = Icons.AutoMirrored.Outlined.ShowChart,
                    isActive = false,
                    testTag = "mode_card_graphing",
                    onClick = onSelectGraphing
                )
            }
            item {
                ModeOptionCard(
                    title = "Matrix",
                    description = "2×2 to 4×4 matrix addition, multiplication, scalar scaling, transpose, determinant, and inverse.",
                    icon = Icons.Outlined.GridOn,
                    isActive = false,
                    testTag = "mode_card_matrix",
                    onClick = onSelectMatrix
                )
            }
        }
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    isActive: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalCalqColors.current
    val containerColor = if (isActive) {
        colors.primary
    } else if (colors.isDark) {
        colors.surfaceContainerLow
    } else {
        colors.surfaceContainerLowest
    }
    val borderColor = if (isActive) colors.primary else colors.gridBorder
    val titleColor = if (isActive) colors.onPrimary else colors.onSurface
    val descColor = if (isActive) colors.onPrimary.copy(alpha = 0.86f) else colors.onSurfaceVariant
    val iconContainerBg = if (isActive) colors.onPrimary.copy(alpha = 0.16f) else colors.surfaceContainerLow
    val iconTint = if (isActive) colors.onPrimary else colors.onSurface

    Surface(
        onClick = onClick,
        shape = CalqShapes.md,
        color = containerColor,
        tonalElevation = if (isActive) 2.dp else 1.dp,
        border = BorderStroke(CalqSpacing.divider, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CalqShapes.default,
                color = iconContainerBg,
                border = if (isActive) null else BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = descColor
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open $title mode",
                tint = if (isActive) colors.onPrimary else colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
