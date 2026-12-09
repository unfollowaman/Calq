package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.viewmodel.CalculatorMode

@Composable
fun ModesScreen(
    currentCalculatorMode: CalculatorMode,
    onOpenMenu: () -> Unit,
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
            .background(colors.chassisBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("modes_screen")
    ) {
        CalqSectionTopBar(
            title = "Modes",
            subtitle = "Select a mathematical calculator mode",
            onOpenMenu = onOpenMenu
        )

        HorizontalDivider(color = colors.chassisBorder)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ModeOptionCard(
                    title = "Standard",
                    description = "Everyday arithmetic, percentages, parentheses, and live expression preview.",
                    icon = Icons.Outlined.Calculate,
                    badge = if (currentCalculatorMode == CalculatorMode.STANDARD) "ACTIVE" else null,
                    testTag = "mode_card_standard",
                    onClick = onSelectStandard
                )
            }
            item {
                ModeOptionCard(
                    title = "Scientific",
                    description = "Trigonometry (DEG/RAD), inverse functions, logarithms, roots, powers, factorials, π & e.",
                    icon = Icons.Outlined.Functions,
                    badge = if (currentCalculatorMode == CalculatorMode.SCIENTIFIC) "ACTIVE" else null,
                    testTag = "mode_card_scientific",
                    onClick = onSelectScientific
                )
            }
            item {
                ModeOptionCard(
                    title = "Graphing",
                    description = "Interactive 2D Cartesian plotter for f(x) functions with zoom, pan, and multi-curve overlays.",
                    icon = Icons.AutoMirrored.Outlined.ShowChart,
                    badge = "2D PLOT",
                    testTag = "mode_card_graphing",
                    onClick = onSelectGraphing
                )
            }
            item {
                ModeOptionCard(
                    title = "Matrix",
                    description = "2×2 to 4×4 matrix addition, subtraction, multiplication, scalar scaling, transpose, determinant & inverse.",
                    icon = Icons.Outlined.GridOn,
                    badge = "2×2 – 4×4",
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
    badge: String?,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalCalqColors.current

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = colors.screenBg,
        border = BorderStroke(1.dp, colors.chassisBorder),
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
                shape = RoundedCornerShape(14.dp),
                color = colors.keyNumBg.copy(alpha = 0.16f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.keyNumBg,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colors.screenText
                    )
                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.keyOpBg.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = badge,
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = colors.keyOpBg,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = colors.screenSubtext,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open $title mode",
                tint = colors.screenSubtext
            )
        }
    }
}
