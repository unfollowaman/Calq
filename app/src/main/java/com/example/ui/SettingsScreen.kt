package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.AccentColorPreset
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqScreenRadioColors
import com.example.ui.theme.calqScreenSwitchColors
import com.example.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.chassisBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("settings_screen")
    ) {
        CalqSectionTopBar(
            title = "Settings",
            subtitle = "Preferences are saved automatically",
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
            // 1. Appearance: Theme & Accent Color
            item {
                SettingsCard(title = "APPEARANCE") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dark Theme",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = colors.screenText
                            )
                            Text(
                                text = if (prefs.isDarkTheme) "Matte charcoal chassis, cream display" else "Warm sand chassis, charcoal display",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = colors.screenSubtext
                            )
                        }
                        Switch(
                            checked = prefs.isDarkTheme,
                            onCheckedChange = { viewModel.setDarkTheme(it) },
                            colors = calqScreenSwitchColors(),
                            modifier = Modifier.testTag("settings_dark_theme_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = colors.screenSubtext.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Accent Color",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = colors.screenText
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccentColorPreset.entries.forEach { preset ->
                            val selected = prefs.accentColor == preset
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) colors.keyOpBg.copy(alpha = 0.16f) else Color.Transparent
                                    )
                                    .clickable { viewModel.setAccentColor(preset) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("accent_preset_${preset.name}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(Color(preset.primaryHex))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(Color(preset.secondaryHex))
                                        )
                                    }
                                    Text(
                                        text = preset.displayName,
                                        fontFamily = InterFontFamily,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        fontSize = 14.sp,
                                        color = colors.screenText
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = colors.keyNumBg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Mathematics: Angle Unit & Number Format
            item {
                SettingsCard(title = "MATHEMATICS & DISPLAY") {
                    Text(
                        text = "Angle Unit",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = colors.screenText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AngleUnit.entries.forEach { unit ->
                            val selected = prefs.angleUnit == unit
                            Surface(
                                onClick = { viewModel.setAngleUnit(unit) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) colors.keyOpBg else Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) colors.keyOpBg else colors.screenSubtext.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_angle_${unit.name}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (unit == AngleUnit.DEG) "Degrees (DEG)" else "Radians (RAD)",
                                        fontFamily = ChakraPetchFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (selected) Color.White else colors.screenText
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = colors.screenSubtext.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Number Display Format",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = colors.screenText
                    )
                    Text(
                        text = "Formatting changes presentation only; internal calculation precision is unaffected.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = colors.screenSubtext
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberFormatStyle.entries.forEach { style ->
                            val selected = prefs.numberFormat == style
                            val samplePreview = NumberFormatter.formatDouble(12345.6789, style)
                            Surface(
                                onClick = { viewModel.setNumberFormat(style) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) colors.keyOpBg.copy(alpha = 0.16f) else Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) colors.keyOpBg else colors.screenSubtext.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_format_${style.name}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = style.label,
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = colors.screenText
                                        )
                                        Text(
                                            text = "Preview: $samplePreview",
                                            fontFamily = ChakraPetchFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.keyOpBg
                                        )
                                    }
                                    RadioButton(
                                        selected = selected,
                                        onClick = { viewModel.setNumberFormat(style) },
                                        colors = calqScreenRadioColors()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Tactile Feedback: Haptics & Mechanical Sounds
            item {
                SettingsCard(title = "TACTILE FEEDBACK") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Haptic Feedback",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = colors.screenText
                            )
                            Text(
                                text = "Subtle key press vibration",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = colors.screenSubtext
                            )
                        }
                        Switch(
                            checked = prefs.isHapticsEnabled,
                            onCheckedChange = { viewModel.setHapticsEnabled(it) },
                            colors = calqScreenSwitchColors(),
                            modifier = Modifier.testTag("settings_haptics_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = colors.screenSubtext.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mechanical Key Sounds",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = colors.screenText
                            )
                            Text(
                                text = "Synthesized acoustic click feedback",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = colors.screenSubtext
                            )
                        }
                        Switch(
                            checked = prefs.isSoundEnabled,
                            onCheckedChange = { viewModel.setSoundEnabled(it) },
                            colors = calqScreenSwitchColors(),
                            modifier = Modifier.testTag("settings_sound_switch")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalCalqColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.screenBg,
        border = BorderStroke(1.dp, colors.chassisBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.4.sp,
                color = colors.keyOpBg
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
