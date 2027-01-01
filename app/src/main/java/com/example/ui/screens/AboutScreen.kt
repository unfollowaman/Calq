package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.components.CalqDialog
import com.example.ui.components.CalqLogo
import com.example.ui.components.CalqLogoSizes
import com.example.ui.components.CalqPrimaryButton
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.components.LateStudentRunnerGame
import com.example.ui.components.elasticOverscroll
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.rememberReducedMotion

@Composable
fun AboutScreen(
    onOpenMenu: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    runnerHighScore: Int = 0,
    onRunnerHighScoreChanged: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val reducedMotion = rememberReducedMotion()
    var showLicensesDialog by remember { mutableStateOf(false) }
    var showAcknowledgmentsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var isRunnerExpanded by rememberSaveable { mutableStateOf(false) }

    val cardContainer = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .testTag("about_screen")
    ) {
        CalqSectionTopBar(
            title = "About",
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
            contentPadding = PaddingValues(
                horizontal = CalqSpacing.pageMargin,
                vertical = CalqSpacing.lg20
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Brand Identity Block
            item {
                Surface(
                    shape = CalqShapes.md,
                    color = cardContainer,
                    tonalElevation = 1.dp,
                    border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(CalqSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalqLogo(
                            size = CalqLogoSizes.About,
                            contentDescription = "CALQ",
                            modifier = Modifier.testTag("about_brand_logo")
                        )
                        Text(
                            text = "A scientific and educational calculator for Android, built for mathematical clarity across arithmetic, trigonometry, 2D graphing, matrices, unit conversions, and reference formulas.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }

            // 2. Application Details
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Application",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Surface(
                        shape = CalqShapes.md,
                        color = cardContainer,
                        tonalElevation = 1.dp,
                        border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            AboutKeyValueRow(
                                label = "Version",
                                value = BuildConfig.VERSION_NAME,
                                monospaceValue = true,
                                valueTestTag = "about_version_text"
                            )
                            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                            AboutKeyValueRow(
                                label = "Platform",
                                value = "Android (Jetpack Compose)"
                            )
                            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                            AboutKeyValueRow(
                                label = "Storage",
                                value = "On-device Room & DataStore"
                            )
                        }
                    }
                }
            }

            // 3. Credits & Licenses
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Credits & Licenses",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Surface(
                        shape = CalqShapes.md,
                        color = cardContainer,
                        tonalElevation = 1.dp,
                        border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            AboutActionRow(
                                label = "Open-source licenses",
                                testTag = "about_licenses_button",
                                onClick = { showLicensesDialog = true }
                            )
                            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                            AboutActionRow(
                                label = "Acknowledgments",
                                testTag = "about_acknowledgments_button",
                                onClick = { showAcknowledgmentsDialog = true }
                            )
                            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                            AboutActionRow(
                                label = "Privacy notice",
                                testTag = "about_privacy_button",
                                onClick = { showPrivacyDialog = true }
                            )
                        }
                    }
                }
            }

            // 4. Optional Collapsible Study Break Card (Morning Rush Mini-Game)
            item {
                Surface(
                    shape = CalqShapes.md,
                    color = cardContainer,
                    tonalElevation = 1.dp,
                    border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_runner_card")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 60.dp)
                                .clickable(role = Role.Button) {
                                    isRunnerExpanded = !isRunnerExpanded
                                }
                                .semantics {
                                    stateDescription = if (isRunnerExpanded) "Expanded" else "Collapsed"
                                }
                                .padding(horizontal = CalqSpacing.md, vertical = 12.dp)
                                .testTag("about_runner_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SportsEsports,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Morning Rush · Study Break",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onSurface
                                )
                                Text(
                                    text = if (isRunnerExpanded) "Tap to collapse mini-game" else "Optional offline mini-game · Tap to play",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = CalqShapes.sm,
                                color = colors.surfaceContainer,
                                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant)
                            ) {
                                Text(
                                    text = "HI ${runnerHighScore.coerceAtLeast(0).toString().padStart(4, '0')}",
                                    style = CalqMonoTypography.monoSmall,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("about_runner_high_score_badge")
                                )
                            }
                            Icon(
                                imageVector = if (isRunnerExpanded) {
                                    Icons.Outlined.KeyboardArrowUp
                                } else {
                                    Icons.Outlined.KeyboardArrowDown
                                },
                                contentDescription = if (isRunnerExpanded) "Collapse study break game" else "Expand study break game",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        AnimatedVisibility(
                            visible = isRunnerExpanded,
                            enter = if (reducedMotion) {
                                fadeIn(tween(0))
                            } else {
                                expandVertically(tween(CalqMotion.enterDurationMs)) +
                                    fadeIn(tween(CalqMotion.enterDurationMs))
                            },
                            exit = if (reducedMotion) {
                                fadeOut(tween(0))
                            } else {
                                shrinkVertically(tween(CalqMotion.exitDurationMs)) +
                                    fadeOut(tween(CalqMotion.exitDurationMs))
                            }
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                                Spacer(modifier = Modifier.height(12.dp))
                                LateStudentRunnerGame(
                                    persistedHighScore = runnerHighScore,
                                    onHighScoreUpdated = onRunnerHighScoreChanged
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showLicensesDialog) {
        CalqDialog(
            title = "Open-source licenses",
            onDismissRequest = { showLicensesDialog = false },
            confirmAction = {
                CalqPrimaryButton(
                    text = "Close",
                    onClick = { showLicensesDialog = false }
                )
            }
        ) {
            Text(
                text = "CALQ incorporates the following open-source libraries and typefaces:",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            val notices = listOf(
                "AndroidX Jetpack Compose, Material 3, Room, DataStore & Navigation — Apache License 2.0",
                "Kotlin Standard Library & Kotlinx Coroutines — Apache License 2.0",
                "Mulish, Instrument Sans & Spline Sans Mono typefaces — SIL Open Font License 1.1"
            )
            notices.forEach { line ->
                Text(
                    text = "• $line",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurface,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }
    }

    if (showAcknowledgmentsDialog) {
        CalqDialog(
            title = "Acknowledgments",
            onDismissRequest = { showAcknowledgmentsDialog = false },
            confirmAction = {
                CalqPrimaryButton(
                    text = "Close",
                    onClick = { showAcknowledgmentsDialog = false }
                )
            }
        ) {
            Text(
                text = "Designed for students, engineers, and lifelong learners who want a fast, offline-first mathematical tool without distractions or telemetry.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "All calculations, 2D function plots, matrix operations, unit conversions, and formula bookmarks run 100% locally on your Android device.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }

    if (showPrivacyDialog) {
        CalqDialog(
            title = "Privacy notice",
            onDismissRequest = { showPrivacyDialog = false },
            confirmAction = {
                CalqPrimaryButton(
                    text = "Close",
                    onClick = { showPrivacyDialog = false }
                )
            }
        ) {
            Text(
                text = "CALQ operates completely offline with zero network permissions, analytics, ads, or user accounts.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Calculation history, saved entries, formula bookmarks, mini-game high scores, and preferences remain stored exclusively on your device via Android Room and DataStore unless exported by you via the system share or save sheets. The full Privacy Policy URL is listed on CALQ's Google Play Store page.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AboutKeyValueRow(
    label: String,
    value: String,
    monospaceValue: Boolean = false,
    valueTestTag: String? = null
) {
    val colors = LocalCalqColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
            .padding(horizontal = CalqSpacing.pageMargin, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface
        )
        Text(
            text = value,
            style = if (monospaceValue) CalqMonoTypography.monoMedium else MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            modifier = if (valueTestTag != null) Modifier.testTag(valueTestTag) else Modifier
        )
    }
}

@Composable
private fun AboutActionRow(
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalCalqColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = CalqSpacing.pageMargin, vertical = 12.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
