package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors

@Composable
fun AboutScreen(
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.chassisBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("about_screen")
    ) {
        CalqSectionTopBar(
            title = "About",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.screenBg,
                    border = BorderStroke(1.dp, colors.chassisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.keyNumBg,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Calculate,
                                    contentDescription = null,
                                    tint = colors.keyNumText,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "CALQ",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            letterSpacing = 3.sp,
                            color = colors.screenText
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Version ${BuildConfig.VERSION_NAME}",
                            fontFamily = ChakraPetchFontFamily,
                            fontSize = 13.sp,
                            color = colors.keyOpBg,
                            modifier = Modifier.testTag("about_version_text")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "CALQ is an offline-first mathematical utility application designed for students and mathematics learners. It combines a retro-modern tactile standard and scientific calculator with 2D Cartesian graphing, matrix algebra, unit conversions, an offline formula reference library, and local calculation history.",
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = colors.screenSubtext
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.screenBg,
                    border = BorderStroke(1.dp, colors.chassisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "CORE CAPABILITIES",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.4.sp,
                            color = colors.keyOpBg
                        )
                        val items = listOf(
                            "Standard & Scientific Calculator (Pure Kotlin Shunting-Yard Engine)",
                            "2D Cartesian Graphing Calculator with Zoom & Pan",
                            "2×2 to 4×4 Matrix Algebra Calculator",
                            "Offline Unit Converter (7 Categories)",
                            "Student Formula Library with Local Bookmarks",
                            "Persistent Calculation History & Saved Calculations"
                        )
                        items.forEach { line ->
                            Text(
                                text = "• $line",
                                fontFamily = InterFontFamily,
                                fontSize = 13.sp,
                                color = colors.screenText
                            )
                        }
                    }
                }
            }
        }
    }
}
