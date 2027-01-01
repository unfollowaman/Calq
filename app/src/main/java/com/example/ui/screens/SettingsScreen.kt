package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.LocalTactileFeedback
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.AppThemeMode
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.ui.components.CalqPillSwitch
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.components.elasticOverscroll
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.LocalThemeWipeController
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenMenu: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val themeWipeController = LocalThemeWipeController.current
    val view = LocalView.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .testTag("settings_screen")
    ) {
        CalqSectionTopBar(
            title = "Settings",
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
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // 1. Angle Unit Dropdown Row
            item {
                SettingsDropdownRow(
                    title = "Angle Unit",
                    subtitle = "Trigonometric input and evaluation unit",
                    selectedLabel = if (prefs.angleUnit == AngleUnit.DEG) "Degree (DEG)" else "Radian (RAD)",
                    options = AngleUnit.entries,
                    optionLabel = { unit -> if (unit == AngleUnit.DEG) "Degree (DEG)" else "Radian (RAD)" },
                    isOptionSelected = { it == prefs.angleUnit },
                    onSelect = { viewModel.setAngleUnit(it) },
                    testTag = "settings_angle_${prefs.angleUnit.name}",
                    optionTestTag = { "settings_angle_${it.name}" }
                )
                SettingsRowDivider()
            }

            // 2. Display Format Dropdown Row (with live numeric preview)
            item {
                val currentSample = NumberFormatter.formatDouble(12345.6789, prefs.numberFormat)
                SettingsDropdownRow(
                    title = "Display Format",
                    subtitle = "Preview: $currentSample",
                    selectedLabel = prefs.numberFormat.label,
                    options = NumberFormatStyle.entries,
                    optionLabel = { style ->
                        "${style.label}  (${NumberFormatter.formatDouble(12345.6789, style)})"
                    },
                    isOptionSelected = { it == prefs.numberFormat },
                    onSelect = { viewModel.setNumberFormat(it) },
                    testTag = "settings_format_${prefs.numberFormat.name}",
                    optionTestTag = { "settings_format_${it.name}" }
                )
                SettingsRowDivider()
            }

            // 3. Haptic Feedback Monochrome Pill Switch
            item {
                SettingsToggleRow(
                    title = "Haptic Feedback",
                    subtitle = "Subtle key press vibration",
                    checked = prefs.isHapticsEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.setHapticsEnabled(enabled)
                        if (enabled) {
                            tactile?.previewHaptic(view)
                        }
                    },
                    testTag = "settings_haptics_switch"
                )
                SettingsRowDivider()
            }

            // 4. Sound Effects Monochrome Pill Switch
            item {
                SettingsToggleRow(
                    title = "Sound Effects",
                    subtitle = "Acoustic tactile key clicks",
                    checked = prefs.isSoundEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.setSoundEnabled(enabled)
                        if (enabled) {
                            tactile?.previewClickSound()
                        }
                    },
                    testTag = "settings_sound_switch"
                )
                SettingsRowDivider()
            }

            // 5. Accent Color Circular Swatches (all 5 AccentColorPresets with >= 48dp touch targets)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CalqSpacing.pageMargin, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Accent Color",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )
                        Text(
                            text = prefs.accentColor.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AccentColorPreset.entries.forEach { preset ->
                            val selected = prefs.accentColor == preset
                            val swatchColor = if (colors.isDark) {
                                Color(preset.darkPrimaryHex)
                            } else {
                                Color(preset.accentHex)
                            }
                            val checkColor = if (colors.isDark) {
                                Color(preset.onDarkPrimaryHex)
                            } else {
                                Color.White
                            }

                            Box(
                                modifier = Modifier
                                    .size(CalqSpacing.touchTarget)
                                    .clip(CalqShapes.full)
                                    .clickable(role = Role.RadioButton) { viewModel.setAccentColor(preset) }
                                    .testTag("accent_preset_${preset.name}")
                                    .semantics {
                                        contentDescription = "${preset.displayName}${if (selected) ", selected" else ""}"
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CalqShapes.full)
                                        .then(
                                            if (selected) {
                                                Modifier.border(2.dp, colors.onSurface, CalqShapes.full)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .padding(if (selected) 3.dp else 0.dp)
                                        .clip(CalqShapes.full)
                                        .background(swatchColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = checkColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                SettingsRowDivider()
            }

            // 6. Theme Selector Row (Light / Dark / System)
            item {
                SettingsDropdownRow(
                    title = "Theme",
                    subtitle = prefs.themeMode.subtitle,
                    selectedLabel = prefs.themeMode.displayName,
                    options = AppThemeMode.entries,
                    optionLabel = { mode -> mode.displayName },
                    isOptionSelected = { it == prefs.themeMode },
                    onBeforeSelect = { toggleOrigin ->
                        if (toggleOrigin != null) {
                            themeWipeController?.prepareWipeFrom(toggleOrigin)
                        }
                    },
                    onSelect = { viewModel.setThemeMode(it) },
                    testTag = "settings_dark_theme_switch",
                    optionTestTag = { mode ->
                        when (mode) {
                            AppThemeMode.LIGHT -> "settings_theme_light"
                            AppThemeMode.DARK -> "settings_theme_dark"
                            AppThemeMode.SYSTEM -> "settings_theme_system"
                        }
                    }
                )
                SettingsRowDivider()
            }

            item {
                Text(
                    text = "All preferences are persisted locally on your device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = CalqSpacing.pageMargin, vertical = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsRowDivider() {
    val colors = LocalCalqColors.current
    HorizontalDivider(
        thickness = CalqSpacing.divider,
        color = colors.outlineVariant,
        modifier = Modifier.padding(horizontal = CalqSpacing.pageMargin)
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val colors = LocalCalqColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(horizontal = CalqSpacing.pageMargin, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }

        CalqPillSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            contentDescriptionText = title,
            testTag = testTag
        )
    }
}

@Composable
private fun <T> SettingsDropdownRow(
    title: String,
    subtitle: String,
    selectedLabel: String,
    options: List<T>,
    optionLabel: (T) -> String,
    isOptionSelected: (T) -> Boolean,
    onBeforeSelect: ((Offset?) -> Unit)? = null,
    onSelect: (T) -> Unit,
    testTag: String,
    optionTestTag: (T) -> String
) {
    val colors = LocalCalqColors.current
    val reducedMotion = rememberReducedMotion()
    var expanded by remember { mutableStateOf(false) }
    var anchorCenterInRoot by remember { mutableStateOf<Offset?>(null) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            tween(
                durationMillis = CalqMotion.dropdownChevronDurationMs,
                easing = FastOutSlowInEasing
            )
        },
        label = "settingsDropdownChevronRotation"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
            .clickable(role = Role.DropdownList) { expanded = true }
            .padding(horizontal = CalqSpacing.pageMargin, vertical = 12.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }

        Box {
            Surface(
                onClick = { expanded = true },
                shape = CalqShapes.default,
                color = colors.surfaceContainerLow,
                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                modifier = Modifier
                    .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                    .onGloballyPositioned { coords ->
                        anchorCenterInRoot = coords.boundsInRoot().center
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Change $title",
                        tint = colors.onSurface,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .background(if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest)
                    .border(CalqSpacing.divider, colors.outlineVariant, CalqShapes.default)
            ) {
                options.forEach { option ->
                    val selected = isOptionSelected(option)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = optionLabel(option),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) colors.primary else colors.onSurface
                            )
                        },
                        onClick = {
                            onBeforeSelect?.invoke(anchorCenterInRoot)
                            onSelect(option)
                            expanded = false
                        },
                        modifier = Modifier.testTag(optionTestTag(option))
                    )
                }
            }
        }
    }
}
