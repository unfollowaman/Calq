package com.example.ui

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.HapticType
import com.example.audio.SoundKeyType
import com.example.audio.TactileFeedbackManager
import com.example.math.AngleUnit
import com.example.math.SaveValidationResult
import com.example.ui.components.CalqDialog
import com.example.ui.components.CalqKeypadCell
import com.example.ui.components.CalqLogo
import com.example.ui.components.CalqLogoSizes
import com.example.ui.components.CalqOutlinedButton
import com.example.ui.components.CalqPrimaryButton
import com.example.ui.components.CalqScientificKey
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.MulishFontFamily
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorUiState
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    soundManager: TactileFeedbackManager,
    onOpenMenu: () -> Unit,
    onSaveCalculation: (expression: String, result: String, title: String) -> Unit,
    onNavigateToGraphing: () -> Unit = {},
    onNavigateToMatrix: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()

    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitle by remember { mutableStateOf("") }
    var modeDropdownExpanded by remember { mutableStateOf(false) }

    val canSave = uiState.canSaveCalculation
    val isScientific = uiState.mode == CalculatorMode.SCIENTIFIC

    val modeChevronRotation by animateFloatAsState(
        targetValue = if (!reducedMotion && modeDropdownExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = CalqMotion.exitDurationMs),
        label = "modeChevronRotation"
    )
    val keypadRowHeight by animateDpAsState(
        targetValue = if (isScientific) 56.dp else 68.dp,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else CalqMotion.enterDurationMs,
            easing = FastOutSlowInEasing
        ),
        label = "keypadRowHeight"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isLandscapeLayout = isCalculatorLandscapeViewport(maxWidth, maxHeight)

        if (isLandscapeLayout) {
            LandscapeCalculatorLayout(
                uiState = uiState,
                viewModel = viewModel,
                soundManager = soundManager,
                canSave = canSave,
                reducedMotion = reducedMotion,
                onOpenSaveDialog = {
                    saveTitle = ""
                    showSaveDialog = true
                },
                availableHeight = maxHeight,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .testTag("calculator_portrait_layout")
            ) {
            // 1. Stitch Top Brand Header: Official CALQ logo + Bookmark + Menu + 1dp structural divider
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(start = CalqSpacing.pageMargin, end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CalqLogo(
                    size = CalqLogoSizes.Header,
                    contentDescription = "CALQ",
                    modifier = Modifier.testTag("calculator_brand_logo")
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            saveTitle = ""
                            showSaveDialog = true
                        },
                        enabled = canSave,
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("save_calculation_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save Calculation",
                            tint = if (canSave) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.38f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("hamburger_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Open Navigation Menu",
                            tint = colors.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.gridBorder)

            // 2. Mode & Angle Sub-bar (DEG/RAD • Standard/Scientific ▾  |  2nd in Scientific)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CalqSpacing.pageMargin, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Angle Unit Toggle (DEG / RAD)
                    val angleDuration = if (reducedMotion) 0 else CalqMotion.exitDurationMs
                    val angleBg by animateColorAsState(
                        targetValue = if (uiState.angleUnit == AngleUnit.RAD && isScientific) {
                            colors.primaryContainer
                        } else {
                            colors.surfaceContainerLow
                        },
                        animationSpec = tween(angleDuration),
                        label = "angleBg"
                    )
                    val angleBorder by animateColorAsState(
                        targetValue = if (uiState.angleUnit == AngleUnit.RAD && isScientific) {
                            colors.primary
                        } else {
                            colors.outlineVariant
                        },
                        animationSpec = tween(angleDuration),
                        label = "angleBorder"
                    )
                    val angleTextColor by animateColorAsState(
                        targetValue = when {
                            isScientific && uiState.angleUnit == AngleUnit.RAD -> colors.onPrimaryContainer
                            isScientific -> colors.onSurface
                            uiState.angleUnit == AngleUnit.RAD -> colors.primary
                            else -> colors.onSurfaceVariant
                        },
                        animationSpec = tween(angleDuration),
                        label = "angleTextColor"
                    )
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = CalqSpacing.touchTarget)
                            .clip(CalqShapes.default)
                            .clickable(role = Role.Button) {
                                soundManager.performHaptic(view, HapticType.TOGGLE)
                                viewModel.toggleAngleUnit()
                            }
                            .testTag("toggle_angle_button")
                            .semantics {
                                contentDescription = if (uiState.angleUnit == AngleUnit.DEG) {
                                    "Angle unit Degrees, tap to switch to Radians"
                                } else {
                                    "Angle unit Radians, tap to switch to Degrees"
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val angleLabel = if (uiState.angleUnit == AngleUnit.DEG) "DEG" else "RAD"
                        if (isScientific) {
                            Surface(
                                shape = CalqShapes.default,
                                color = angleBg,
                                border = BorderStroke(CalqSpacing.divider, angleBorder)
                            ) {
                                AnimatedContent(
                                    targetState = angleLabel,
                                    transitionSpec = {
                                        if (reducedMotion) {
                                            EnterTransition.None togetherWith ExitTransition.None
                                        } else {
                                            fadeIn(tween(110)) togetherWith fadeOut(tween(90))
                                        }
                                    },
                                    label = "angleLabelSci"
                                ) { label ->
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = angleTextColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        } else {
                            AnimatedContent(
                                targetState = angleLabel,
                                transitionSpec = {
                                    if (reducedMotion) {
                                        EnterTransition.None togetherWith ExitTransition.None
                                    } else {
                                        fadeIn(tween(110)) togetherWith fadeOut(tween(90))
                                    }
                                },
                                label = "angleLabelStd"
                            ) { label ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = angleTextColor,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceVariant
                    )

                    // Mode Selector Dropdown (Standard / Scientific / Graphing / Matrix)
                    Box {
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                                .clip(CalqShapes.default)
                                .clickable(role = Role.DropdownList) { modeDropdownExpanded = true }
                                .padding(horizontal = 8.dp)
                                .testTag("toggle_mode_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isScientific) "Scientific" else "Standard",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = colors.onSurface
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Switch Calculator Mode",
                                tint = colors.onSurface,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = modeChevronRotation }
                            )
                        }

                        DropdownMenu(
                            expanded = modeDropdownExpanded,
                            onDismissRequest = { modeDropdownExpanded = false },
                            modifier = Modifier
                                .background(if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest)
                                .border(CalqSpacing.divider, colors.outlineVariant, CalqShapes.default)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Standard",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (!isScientific) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (!isScientific) colors.primary else colors.onSurface
                                    )
                                },
                                onClick = {
                                    modeDropdownExpanded = false
                                    viewModel.setMode(CalculatorMode.STANDARD)
                                },
                                modifier = Modifier.testTag("mode_menu_standard")
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Scientific",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isScientific) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isScientific) colors.primary else colors.onSurface
                                    )
                                },
                                onClick = {
                                    modeDropdownExpanded = false
                                    viewModel.setMode(CalculatorMode.SCIENTIFIC)
                                },
                                modifier = Modifier.testTag("mode_menu_scientific")
                            )
                            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Graphing",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurface
                                    )
                                },
                                onClick = {
                                    modeDropdownExpanded = false
                                    onNavigateToGraphing()
                                },
                                modifier = Modifier.testTag("mode_menu_graphing")
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Matrix",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurface
                                    )
                                },
                                onClick = {
                                    modeDropdownExpanded = false
                                    onNavigateToMatrix()
                                },
                                modifier = Modifier.testTag("mode_menu_matrix")
                            )
                        }
                    }
                }

                // Right side: 2nd inverse modifier in Scientific mode
                if (isScientific) {
                    val invDuration = if (reducedMotion) 0 else CalqMotion.exitDurationMs
                    val invBg by animateColorAsState(
                        targetValue = if (uiState.isInverse) colors.primary else colors.surfaceContainerLow,
                        animationSpec = tween(invDuration),
                        label = "invBg"
                    )
                    val invBorder by animateColorAsState(
                        targetValue = if (uiState.isInverse) colors.primary else colors.outlineVariant,
                        animationSpec = tween(invDuration),
                        label = "invBorder"
                    )
                    val invFg by animateColorAsState(
                        targetValue = if (uiState.isInverse) colors.onPrimary else colors.onSurface,
                        animationSpec = tween(invDuration),
                        label = "invFg"
                    )
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = CalqSpacing.touchTarget)
                            .clip(CalqShapes.default)
                            .clickable(role = Role.Button) {
                                soundManager.performHaptic(view, HapticType.TOGGLE)
                                viewModel.toggleInverse()
                            }
                            .testTag("key_inverse")
                            .semantics {
                                contentDescription = if (uiState.isInverse) "Inverse functions active" else "Enable inverse functions"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CalqShapes.default,
                            color = invBg,
                            border = BorderStroke(CalqSpacing.divider, invBorder)
                        ) {
                            Text(
                                text = "2nd",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = invFg,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 3. Stitch Minimal 2-Row Display Area (Expression + Live/Committed Result)
            StitchCalculatorDisplay(
                expression = uiState.expression,
                primaryResult = uiState.primaryResultText,
                isErrorState = uiState.isResultErrorState,
                supportingErrorText = uiState.primaryResultSupportingText,
                evaluationEventId = uiState.evaluationEventId,
                errorEventId = uiState.errorEventId,
                clearEventId = uiState.clearEventId,
                lastClearHadContent = uiState.lastClearHadContent,
                compact = isScientific,
                reducedMotion = reducedMotion,
                soundManager = soundManager,
                onBackspace = {
                    val before = viewModel.uiState.value
                    viewModel.onBackspace()
                    val after = viewModel.uiState.value
                    after.expression != before.expression ||
                        after.displayValue != before.displayValue ||
                        after.hasError != before.hasError
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            // 4. Scientific 3x5 Function Strip (Animated unfold)
            AnimatedVisibility(
                visible = isScientific,
                enter = if (reducedMotion) {
                    EnterTransition.None
                } else {
                    expandVertically(tween(CalqMotion.enterDurationMs)) + fadeIn(tween(CalqMotion.enterDurationMs))
                },
                exit = if (reducedMotion) {
                    ExitTransition.None
                } else {
                    shrinkVertically(tween(CalqMotion.exitDurationMs)) + fadeOut(tween(CalqMotion.exitDurationMs))
                }
            ) {
                ScientificKeypad(
                    uiState = uiState,
                    soundManager = soundManager,
                    viewModel = viewModel
                )
            }

            // 5. Stitch 4x5 Edge-to-Edge Architectural Keypad
            StandardKeypad(
                uiState = uiState,
                soundManager = soundManager,
                viewModel = viewModel,
                rowHeight = keypadRowHeight
            )
        }
        }
    }

    if (showSaveDialog) {
        val validation = uiState.saveValidation
        val validPayload = validation as? SaveValidationResult.Valid
        CalqDialog(
            title = "Save Calculation",
            onDismissRequest = { showSaveDialog = false },
            dismissAction = {
                CalqOutlinedButton(
                    text = "Cancel",
                    onClick = { showSaveDialog = false },
                    borderColor = colors.outlineVariant
                )
            },
            confirmAction = {
                CalqPrimaryButton(
                    text = "Save",
                    enabled = validPayload != null,
                    onClick = {
                        if (validPayload != null) {
                            onSaveCalculation(validPayload.expression, validPayload.canonicalResult, saveTitle)
                            showSaveDialog = false
                        }
                    },
                    testTag = "confirm_save_calculation_button"
                )
            }
        ) {
            if (validPayload != null) {
                Surface(
                    shape = CalqShapes.default,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${validPayload.expression} = ${validPayload.canonicalResult}",
                        style = CalqMonoTypography.monoMedium,
                        color = colors.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else if (validation is SaveValidationResult.Invalid) {
                Surface(
                    shape = CalqShapes.default,
                    color = colors.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = validation.reason,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = saveTitle,
                onValueChange = { saveTitle = it },
                label = { Text("Title (optional)") },
                placeholder = { Text("e.g., Monthly Budget") },
                singleLine = true,
                shape = CalqShapes.default,
                colors = calqChassisTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_calculation_title_input")
            )
        }
    }
}

private val NumeralVanishMotionEasing: Easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val NumeralVanishAlphaEasing: Easing = CubicBezierEasing(0.32f, 0f, 0.72f, 1f)
private val NumeralZeroSettleEasing: Easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

private data class DisplayVanishSnapshot(
    val expression: String,
    val primaryResult: String,
    val resultFontSize: TextUnit,
    val primaryResultColor: Color,
    val isErrorState: Boolean,
    val supportingErrorText: String?,
    val expressionFontSize: TextUnit,
    val lineSpacing: Dp
)

private class SnapshotHolder<T>(var value: T)

@Composable
private fun StitchCalculatorDisplay(
    expression: String,
    primaryResult: String,
    isErrorState: Boolean,
    supportingErrorText: String?,
    evaluationEventId: Long,
    errorEventId: Long,
    clearEventId: Long = 0L,
    lastClearHadContent: Boolean = false,
    compact: Boolean,
    isLandscape: Boolean = false,
    reducedMotion: Boolean,
    soundManager: TactileFeedbackManager,
    onBackspace: () -> Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val exprScrollState = rememberScrollState()
    val resultScrollState = rememberScrollState()

    val shakeOffsetDp = remember { Animatable(0f) }
    val resultScale = remember { Animatable(1f) }
    val doubleTapFlashAlpha = remember { Animatable(0f) }

    val vanishExprProgress = remember { Animatable(0f) }
    val vanishMainProgress = remember { Animatable(0f) }
    val incomingZeroAlpha = remember { Animatable(1f) }
    val incomingZeroScale = remember { Animatable(1f) }
    val incomingZeroOffsetDp = remember { Animatable(0f) }
    val acPulseProgress = remember { Animatable(0f) }

    var lastHandledEvalEventId by rememberSaveable { mutableLongStateOf(evaluationEventId) }
    var lastHandledErrorEventId by rememberSaveable { mutableLongStateOf(errorEventId) }
    var lastHandledClearEventId by rememberSaveable { mutableLongStateOf(clearEventId) }

    var vanishingSnapshot by remember { mutableStateOf<DisplayVanishSnapshot?>(null) }

    val resultFontSize = when {
        isLandscape && isErrorState -> 24.sp
        isLandscape && primaryResult.length > 14 -> 22.sp
        isLandscape && primaryResult.length > 10 -> 28.sp
        isLandscape -> 34.sp
        isErrorState -> if (compact) 30.sp else 34.sp
        primaryResult.length > 16 -> 26.sp
        primaryResult.length > 12 -> 34.sp
        primaryResult.length > 9 -> 40.sp
        compact -> 44.sp
        else -> 48.sp
    }

    val expressionFontSize = when {
        isLandscape -> 16.sp
        compact -> 20.sp
        else -> 22.sp
    }

    val lineSpacing = if (isLandscape) 2.dp else if (compact) 4.dp else 8.dp

    // Light mode emphasizes the primary result with the active CALQ accent;
    // Dark mode preserves crisp high-contrast onSurface output.
    val primaryResultColor = when {
        isErrorState -> colors.error
        !colors.isDark -> colors.accent
        else -> colors.onSurface
    }

    val lastVisibleSnapshotRef = remember { SnapshotHolder<DisplayVanishSnapshot?>(null) }
    if (clearEventId == lastHandledClearEventId) {
        lastVisibleSnapshotRef.value = DisplayVanishSnapshot(
            expression = expression,
            primaryResult = primaryResult,
            resultFontSize = resultFontSize,
            primaryResultColor = primaryResultColor,
            isErrorState = isErrorState,
            supportingErrorText = supportingErrorText,
            expressionFontSize = expressionFontSize,
            lineSpacing = lineSpacing
        )
    }

    val hasNonZeroContent = expression.isNotEmpty() || primaryResult != "0" || isErrorState
    val isPendingClearLaunch = clearEventId > lastHandledClearEventId

    LaunchedEffect(expression) {
        exprScrollState.scrollTo(exprScrollState.maxValue)
    }
    LaunchedEffect(primaryResult) {
        resultScrollState.scrollTo(resultScrollState.maxValue)
    }

    // Cancel any active error micro-shake immediately when user begins new input
    LaunchedEffect(isErrorState) {
        if (!isErrorState && shakeOffsetDp.value != 0f) {
            shakeOffsetDp.snapTo(0f)
        }
    }

    // Interrupt any active vanish/settle/pulse immediately when user types a new digit or operator
    LaunchedEffect(hasNonZeroContent, reducedMotion) {
        if (hasNonZeroContent || reducedMotion) {
            if (vanishingSnapshot != null) {
                vanishingSnapshot = null
            }
            if (vanishExprProgress.value != 0f) vanishExprProgress.snapTo(0f)
            if (vanishMainProgress.value != 0f) vanishMainProgress.snapTo(0f)
            if (incomingZeroAlpha.value != 1f) incomingZeroAlpha.snapTo(1f)
            if (incomingZeroScale.value != 1f) incomingZeroScale.snapTo(1f)
            if (incomingZeroOffsetDp.value != 0f) incomingZeroOffsetDp.snapTo(0f)
            if (acPulseProgress.value != 0f) acPulseProgress.snapTo(0f)
        }
    }

    // Event-gated valid evaluation feedback (CONFIRM haptic + subtle right-anchored scale-down settle)
    LaunchedEffect(evaluationEventId) {
        if (evaluationEventId > lastHandledEvalEventId) {
            lastHandledEvalEventId = evaluationEventId
            soundManager.performHaptic(view, HapticType.CONFIRM)
            if (!reducedMotion) {
                resultScale.snapTo(1.015f)
                resultScale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 180, easing = LinearOutSlowInEasing)
                )
            }
        }
    }

    // Event-gated error feedback (REJECT haptic + restrained horizontal micro-shake)
    LaunchedEffect(errorEventId) {
        if (errorEventId > lastHandledErrorEventId) {
            lastHandledErrorEventId = errorEventId
            soundManager.performHaptic(view, HapticType.REJECT)
            if (!reducedMotion) {
                shakeOffsetDp.snapTo(0f)
                shakeOffsetDp.animateTo(-5f, tween(35))
                shakeOffsetDp.animateTo(5f, tween(40))
                shakeOffsetDp.animateTo(-3f, tween(40))
                shakeOffsetDp.animateTo(1.5f, tween(30))
                shakeOffsetDp.animateTo(0f, tween(30))
            }
        }
    }

    // Event-gated C / AC numeral vanish and resting zero settle choreography
    LaunchedEffect(clearEventId) {
        if (clearEventId > lastHandledClearEventId) {
            lastHandledClearEventId = clearEventId
            if (reducedMotion) {
                vanishingSnapshot = null
                vanishExprProgress.snapTo(0f)
                vanishMainProgress.snapTo(0f)
                incomingZeroAlpha.snapTo(1f)
                incomingZeroScale.snapTo(1f)
                incomingZeroOffsetDp.snapTo(0f)
                acPulseProgress.snapTo(0f)
                return@LaunchedEffect
            }

            if (lastClearHadContent) {
                val snapshot = lastVisibleSnapshotRef.value
                if (snapshot == null) {
                    vanishingSnapshot = null
                    incomingZeroAlpha.snapTo(1f)
                    incomingZeroScale.snapTo(1f)
                    incomingZeroOffsetDp.snapTo(0f)
                    return@LaunchedEffect
                }
                vanishingSnapshot = snapshot
                resultScale.snapTo(1f)
                acPulseProgress.snapTo(0f)
                vanishExprProgress.snapTo(0f)
                vanishMainProgress.snapTo(0f)
                incomingZeroAlpha.snapTo(0f)
                incomingZeroScale.snapTo(0.985f)
                incomingZeroOffsetDp.snapTo(4f)

                coroutineScope {
                    launch {
                        vanishExprProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = CalqMotion.microDurationMs,
                                easing = LinearEasing
                            )
                        )
                    }
                    launch {
                        vanishMainProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = CalqMotion.clearVanishDurationMs,
                                easing = LinearEasing
                            )
                        )
                    }
                    launch {
                        delay(CalqMotion.clearZeroSettleDelayMs.toLong())
                        coroutineScope {
                            launch {
                                incomingZeroAlpha.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(
                                        durationMillis = CalqMotion.clearZeroSettleDurationMs,
                                        easing = NumeralZeroSettleEasing
                                    )
                                )
                            }
                            launch {
                                incomingZeroScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(
                                        durationMillis = CalqMotion.clearZeroSettleDurationMs,
                                        easing = NumeralZeroSettleEasing
                                    )
                                )
                            }
                            launch {
                                incomingZeroOffsetDp.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(
                                        durationMillis = CalqMotion.clearZeroSettleDurationMs,
                                        easing = NumeralZeroSettleEasing
                                    )
                                )
                            }
                        }
                    }
                }

                vanishingSnapshot = null
                vanishExprProgress.snapTo(0f)
                vanishMainProgress.snapTo(0f)
                incomingZeroAlpha.snapTo(1f)
                incomingZeroScale.snapTo(1f)
                incomingZeroOffsetDp.snapTo(0f)
            } else {
                // AC tapped while already resting at "0": subtle single-breath acknowledgment
                vanishingSnapshot = null
                vanishExprProgress.snapTo(0f)
                vanishMainProgress.snapTo(0f)
                incomingZeroAlpha.snapTo(1f)
                incomingZeroScale.snapTo(1f)
                incomingZeroOffsetDp.snapTo(0f)
                acPulseProgress.snapTo(0f)
                acPulseProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = CalqMotion.allClearPulseDurationMs,
                        easing = LinearEasing
                    )
                )
                acPulseProgress.snapTo(0f)
            }
        }
    }

    val activeGhost = when {
        hasNonZeroContent || reducedMotion -> null
        isPendingClearLaunch && !lastClearHadContent -> null
        vanishingSnapshot != null -> vanishingSnapshot
        isPendingClearLaunch && lastClearHadContent -> lastVisibleSnapshotRef.value
        else -> null
    }

    val acDipT = if (!hasNonZeroContent && !reducedMotion && acPulseProgress.value > 0f) {
        sin(PI * FastOutSlowInEasing.transform(acPulseProgress.value)).toFloat()
    } else {
        0f
    }

    val liveMainAlpha = when {
        hasNonZeroContent -> 1f
        isPendingClearLaunch && lastClearHadContent && !reducedMotion -> 0f
        else -> (incomingZeroAlpha.value * (1f - 0.62f * acDipT)).coerceIn(0f, 1f)
    }
    val liveMainScale = when {
        hasNonZeroContent -> resultScale.value
        isPendingClearLaunch && lastClearHadContent && !reducedMotion -> 0.985f
        else -> resultScale.value * incomingZeroScale.value * (1f - 0.024f * acDipT)
    }
    val liveMainTranslationY = when {
        hasNonZeroContent -> 0f
        isPendingClearLaunch && lastClearHadContent && !reducedMotion -> with(density) { 4.dp.toPx() }
        else -> with(density) { (incomingZeroOffsetDp.value - 2f * acDipT).dp.toPx() }
    }

    Column(
        modifier = modifier
            .background(colors.surfaceContainerHigh.copy(alpha = doubleTapFlashAlpha.value))
            .pointerInput(reducedMotion) {
                detectTapGestures(
                    onDoubleTap = {
                        val didDelete = onBackspace()
                        if (didDelete) {
                            soundManager.playClickSound(SoundKeyType.UTILITY)
                            soundManager.performHaptic(view, HapticType.KEY_PRESS)
                            if (!reducedMotion) {
                                scope.launch {
                                    doubleTapFlashAlpha.snapTo(0.45f)
                                    doubleTapFlashAlpha.animateTo(0f, tween(120))
                                }
                            }
                        }
                    }
                )
            }
            .padding(
                start = if (isLandscape) 14.dp else CalqSpacing.lg20,
                end = if (isLandscape) 16.dp else CalqSpacing.lg20,
                top = if (isLandscape) 4.dp else 8.dp,
                bottom = when {
                    isLandscape -> 6.dp
                    compact -> 10.dp
                    else -> 18.dp
                }
            )
            .testTag("calculator_display"),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.BottomEnd
        ) {
            // Live authoritative display column
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                // Row 1: Complete Expression (smaller secondary typography, right-aligned, horizontally scrollable)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(exprScrollState),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = expression.ifEmpty { " " },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = expressionFontSize,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier.testTag("display_expression_text")
                    )
                }

                Spacer(modifier = Modifier.height(lineSpacing))

                // Row 2: Live / Committed Result (primary visual focus, tabular Mulish, right-aligned)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(resultScrollState),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    val errorLiveRegionModifier = if (isErrorState) {
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    } else {
                        Modifier
                    }
                    Text(
                        text = primaryResult.ifEmpty { " " },
                        fontFamily = MulishFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = resultFontSize,
                        lineHeight = (resultFontSize.value + 6f).sp,
                        letterSpacing = (-0.75).sp,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = resultFontSize,
                            lineHeight = (resultFontSize.value + 6f).sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = primaryResultColor,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier
                            .graphicsLayer {
                                translationX = with(density) { shakeOffsetDp.value.dp.toPx() }
                                translationY = liveMainTranslationY
                                scaleX = liveMainScale
                                scaleY = liveMainScale
                                alpha = liveMainAlpha
                                transformOrigin = TransformOrigin(1f, 0.5f)
                            }
                            .then(errorLiveRegionModifier)
                            .testTag("display_main_text")
                    )
                }

                // Optional supporting clarification for error / Undefined states only
                if (isErrorState && supportingErrorText != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = supportingErrorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error.copy(alpha = 0.85f),
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("display_error_detail_text")
                    )
                }
            }

            // Ephemeral GPU-composited vanish ghost when clearing an active calculation
            if (activeGhost != null) {
                val tExpr = vanishExprProgress.value.coerceIn(0f, 1f)
                val exprMotionT = NumeralVanishMotionEasing.transform(tExpr)
                val exprAlphaT = NumeralVanishAlphaEasing.transform(tExpr)
                val exprAlpha = (1f - exprAlphaT).coerceIn(0f, 1f)
                val exprScale = 1f - (1f - CalqMotion.clearExpressionVanishScale) * exprMotionT
                val exprLiftPx = with(density) { (CalqMotion.clearExpressionLiftDp * exprMotionT).dp.toPx() }

                val tMain = vanishMainProgress.value.coerceIn(0f, 1f)
                val mainMotionT = NumeralVanishMotionEasing.transform(tMain)
                val mainAlphaT = NumeralVanishAlphaEasing.transform(tMain)
                val mainAlpha = (1f - mainAlphaT).coerceIn(0f, 1f)
                val mainScale = 1f - (1f - CalqMotion.clearVanishScale) * mainMotionT
                val mainLiftPx = with(density) { (CalqMotion.clearVanishLiftDp * mainMotionT).dp.toPx() }
                val mainBlurPx = with(density) { (CalqMotion.clearVanishBlurDp * mainAlphaT).dp.toPx() }

                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .wrapContentHeight(align = Alignment.Bottom, unbounded = true)
                        .clearAndSetSemantics {},
                    horizontalAlignment = Alignment.End
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                translationY = -exprLiftPx
                                scaleX = exprScale
                                scaleY = exprScale
                                alpha = exprAlpha
                                transformOrigin = TransformOrigin(1f, 0.5f)
                            }
                            .clipToBounds(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = activeGhost.expression.ifEmpty { " " },
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = activeGhost.expressionFontSize,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.wrapContentWidth(align = Alignment.End, unbounded = true)
                        )
                    }

                    Spacer(modifier = Modifier.height(activeGhost.lineSpacing))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                translationY = -mainLiftPx
                                scaleX = mainScale
                                scaleY = mainScale
                                alpha = mainAlpha
                                transformOrigin = TransformOrigin(1f, 0.5f)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && mainBlurPx >= 0.5f) {
                                    renderEffect = BlurEffect(mainBlurPx, mainBlurPx, TileMode.Decal)
                                }
                            }
                            .clipToBounds(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = activeGhost.primaryResult.ifEmpty { " " },
                            fontFamily = MulishFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = activeGhost.resultFontSize,
                            lineHeight = (activeGhost.resultFontSize.value + 6f).sp,
                            letterSpacing = (-0.75).sp,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = activeGhost.resultFontSize,
                                lineHeight = (activeGhost.resultFontSize.value + 6f).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = activeGhost.primaryResultColor,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.wrapContentWidth(align = Alignment.End, unbounded = true)
                        )
                    }

                    if (activeGhost.isErrorState && activeGhost.supportingErrorText != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeGhost.supportingErrorText,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error.copy(alpha = 0.85f),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer {
                                translationY = -exprLiftPx
                                scaleX = exprScale
                                scaleY = exprScale
                                alpha = exprAlpha
                                transformOrigin = TransformOrigin(1f, 0.5f)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Stitch 4x5 Edge-to-Edge Architectural Keypad Grid:
 * Row 1: AC/C, +/−, %, ÷
 * Row 2: 7, 8, 9, ×
 * Row 3: 4, 5, 6, −
 * Row 4: 1, 2, 3, +
 * Row 5: 0, ., ⌫, =
 */
@Composable
fun StandardKeypad(
    uiState: CalculatorUiState,
    soundManager: TactileFeedbackManager,
    viewModel: CalculatorViewModel,
    rowHeight: Dp = 68.dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val clearLabel = if (uiState.expression.isEmpty() && uiState.displayValue == "0") "AC" else "C"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.gridBorder)
            .padding(top = CalqSpacing.divider),
        verticalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
    ) {
        // Row 1: AC/C, +/−, %, ÷
        KeypadRow(height = rowHeight) {
            CalqKeypadCell(
                label = clearLabel,
                backgroundColor = colors.keypadCellBg,
                pressedBackgroundColor = colors.keypadCellPressedBg,
                contentColor = colors.primary,
                textStyle = CalqMonoTypography.keypadUtility,
                contentDescriptionText = if (clearLabel == "AC") "All Clear" else "Clear",
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_clear",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onClear() }
            )
            CalqKeypadCell(
                label = "+/−",
                backgroundColor = colors.keypadCellBg,
                pressedBackgroundColor = colors.keypadCellPressedBg,
                contentColor = colors.onSurface,
                textStyle = CalqMonoTypography.keypadUtility,
                contentDescriptionText = "Toggle Sign",
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_negate",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onNegate() }
            )
            CalqKeypadCell(
                label = "%",
                backgroundColor = colors.keypadCellBg,
                pressedBackgroundColor = colors.keypadCellPressedBg,
                contentColor = colors.onSurface,
                textStyle = CalqMonoTypography.keypadUtility,
                contentDescriptionText = "Percent",
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_percent",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onPercentage() }
            )
            CalqKeypadCell(
                label = "÷",
                backgroundColor = colors.keypadOperatorBg,
                pressedBackgroundColor = colors.keypadOperatorPressedBg,
                contentColor = colors.keypadOperatorContent,
                textStyle = CalqMonoTypography.keypadOperator,
                contentDescriptionText = "Divide",
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                testTag = "key_divide",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onOperator("÷") }
            )
        }

        // Row 2: 7, 8, 9, ×
        KeypadRow(height = rowHeight) {
            listOf("7", "8", "9").forEach { digit ->
                CalqKeypadCell(
                    label = digit,
                    backgroundColor = colors.keypadCellBg,
                    pressedBackgroundColor = colors.keypadCellPressedBg,
                    contentColor = colors.onSurface,
                    textStyle = CalqMonoTypography.keypadDigit,
                    keyType = SoundKeyType.NUMBER,
                    soundManager = soundManager,
                    testTag = "key_$digit",
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.onDigit(digit) }
                )
            }
            CalqKeypadCell(
                label = "×",
                backgroundColor = colors.keypadOperatorBg,
                pressedBackgroundColor = colors.keypadOperatorPressedBg,
                contentColor = colors.keypadOperatorContent,
                textStyle = CalqMonoTypography.keypadOperator,
                contentDescriptionText = "Multiply",
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                testTag = "key_multiply",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onOperator("×") }
            )
        }

        // Row 3: 4, 5, 6, −
        KeypadRow(height = rowHeight) {
            listOf("4", "5", "6").forEach { digit ->
                CalqKeypadCell(
                    label = digit,
                    backgroundColor = colors.keypadCellBg,
                    pressedBackgroundColor = colors.keypadCellPressedBg,
                    contentColor = colors.onSurface,
                    textStyle = CalqMonoTypography.keypadDigit,
                    keyType = SoundKeyType.NUMBER,
                    soundManager = soundManager,
                    testTag = "key_$digit",
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.onDigit(digit) }
                )
            }
            CalqKeypadCell(
                label = "−",
                backgroundColor = colors.keypadOperatorBg,
                pressedBackgroundColor = colors.keypadOperatorPressedBg,
                contentColor = colors.keypadOperatorContent,
                textStyle = CalqMonoTypography.keypadOperator,
                contentDescriptionText = "Subtract",
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                testTag = "key_subtract",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onOperator("-") }
            )
        }

        // Row 4: 1, 2, 3, +
        KeypadRow(height = rowHeight) {
            listOf("1", "2", "3").forEach { digit ->
                CalqKeypadCell(
                    label = digit,
                    backgroundColor = colors.keypadCellBg,
                    pressedBackgroundColor = colors.keypadCellPressedBg,
                    contentColor = colors.onSurface,
                    textStyle = CalqMonoTypography.keypadDigit,
                    keyType = SoundKeyType.NUMBER,
                    soundManager = soundManager,
                    testTag = "key_$digit",
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.onDigit(digit) }
                )
            }
            CalqKeypadCell(
                label = "+",
                backgroundColor = colors.keypadOperatorBg,
                pressedBackgroundColor = colors.keypadOperatorPressedBg,
                contentColor = colors.keypadOperatorContent,
                textStyle = CalqMonoTypography.keypadOperator,
                contentDescriptionText = "Add",
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                testTag = "key_add",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onOperator("+") }
            )
        }

        // Row 5: 0, ., Backspace, =
        KeypadRow(height = rowHeight) {
            CalqKeypadCell(
                label = "0",
                backgroundColor = colors.keypadCellBg,
                pressedBackgroundColor = colors.keypadCellPressedBg,
                contentColor = colors.onSurface,
                textStyle = CalqMonoTypography.keypadDigit,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_0",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onDigit("0") }
            )
            CalqKeypadCell(
                label = ".",
                backgroundColor = colors.keypadCellBg,
                pressedBackgroundColor = colors.keypadCellPressedBg,
                contentColor = colors.onSurface,
                textStyle = CalqMonoTypography.keypadDigit,
                contentDescriptionText = "Decimal Point",
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_decimal",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onDecimal() }
            )
            CalqKeypadCell(
                label = "⌫",
                icon = Icons.AutoMirrored.Outlined.Backspace,
                backgroundColor = colors.keypadCellBg,
                pressedBackgroundColor = colors.keypadCellPressedBg,
                contentColor = colors.onSurface,
                contentDescriptionText = "Backspace",
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_backspace",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onBackspace() }
            )
            CalqKeypadCell(
                label = "=",
                backgroundColor = colors.keypadOperatorBg,
                pressedBackgroundColor = colors.keypadOperatorPressedBg,
                contentColor = colors.keypadOperatorContent,
                textStyle = CalqMonoTypography.keypadOperator,
                contentDescriptionText = "Equals",
                keyType = SoundKeyType.EQUALS,
                hapticType = null,
                soundManager = soundManager,
                testTag = "key_equals",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onEquals() }
            )
        }
    }
}

@Composable
private fun KeypadRow(
    height: Dp,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider),
        content = content
    )
}

/**
 * Stitch 3x5 Scientific Function Strip above the 4x5 Standard Keypad.
 * Row 1: sin/sin⁻¹, cos/cos⁻¹, tan/tan⁻¹, log/10ˣ, ln/eˣ
 * Row 2: x², xʸ, √x, ∛x, n!
 * Row 3: π, e, (, ), 1/x
 */
@Composable
fun ScientificKeypad(
    uiState: CalculatorUiState,
    soundManager: TactileFeedbackManager,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CalqSpacing.pageMargin, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(CalqSpacing.xs)
    ) {
        // Row 1: sin, cos, tan, log, ln
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CalqSpacing.xs)
        ) {
            CalqScientificKey(
                label = if (uiState.isInverse) "sin⁻¹" else "sin",
                contentDescriptionText = if (uiState.isInverse) "Inverse Sine" else "Sine",
                soundManager = soundManager,
                testTag = "key_sin",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("sin") }
            )
            CalqScientificKey(
                label = if (uiState.isInverse) "cos⁻¹" else "cos",
                contentDescriptionText = if (uiState.isInverse) "Inverse Cosine" else "Cosine",
                soundManager = soundManager,
                testTag = "key_cos",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("cos") }
            )
            CalqScientificKey(
                label = if (uiState.isInverse) "tan⁻¹" else "tan",
                contentDescriptionText = if (uiState.isInverse) "Inverse Tangent" else "Tangent",
                soundManager = soundManager,
                testTag = "key_tan",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("tan") }
            )
            CalqScientificKey(
                label = if (uiState.isInverse) "10ˣ" else "log",
                contentDescriptionText = if (uiState.isInverse) "Ten to the power of x" else "Base 10 Logarithm",
                soundManager = soundManager,
                testTag = "key_log",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("log") }
            )
            CalqScientificKey(
                label = if (uiState.isInverse) "eˣ" else "ln",
                contentDescriptionText = if (uiState.isInverse) "Euler number to the power of x" else "Natural Logarithm",
                soundManager = soundManager,
                testTag = "key_ln",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("ln") }
            )
        }

        // Row 2: x², xʸ, √x, ∛x, n!
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CalqSpacing.xs)
        ) {
            CalqScientificKey(
                label = "x²",
                contentDescriptionText = "Square",
                soundManager = soundManager,
                testTag = "key_square",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("sqr") }
            )
            CalqScientificKey(
                label = "xʸ",
                contentDescriptionText = "Power",
                soundManager = soundManager,
                testTag = "key_power",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("pow") }
            )
            CalqScientificKey(
                label = "√x",
                contentDescriptionText = "Square Root",
                soundManager = soundManager,
                testTag = "key_sqrt",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("sqrt") }
            )
            CalqScientificKey(
                label = "∛x",
                contentDescriptionText = "Cube Root",
                soundManager = soundManager,
                testTag = "key_cbrt",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("cbrt") }
            )
            CalqScientificKey(
                label = "n!",
                contentDescriptionText = "Factorial",
                soundManager = soundManager,
                testTag = "key_factorial",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("fact") }
            )
        }

        // Row 3: π, e, (, ), 1/x
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CalqSpacing.xs)
        ) {
            CalqScientificKey(
                label = "π",
                contentDescriptionText = "Pi",
                soundManager = soundManager,
                testTag = "key_pi",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onConstant("π") }
            )
            CalqScientificKey(
                label = "e",
                contentDescriptionText = "Euler Constant e",
                soundManager = soundManager,
                testTag = "key_e",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onConstant("e") }
            )
            CalqScientificKey(
                label = "(",
                contentDescriptionText = "Open Parenthesis",
                soundManager = soundManager,
                testTag = "key_paren_open",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onParenthesis(true) }
            )
            CalqScientificKey(
                label = ")",
                contentDescriptionText = "Close Parenthesis",
                soundManager = soundManager,
                testTag = "key_paren_close",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onParenthesis(false) }
            )
            CalqScientificKey(
                label = "1/x",
                contentDescriptionText = "Reciprocal",
                soundManager = soundManager,
                testTag = "key_reciprocal",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("reciprocal") }
            )
        }
    }
}

/**
 * Responsive landscape threshold using viewport aspect ratio and width
 * rather than hardcoded device dimensions.
 */
internal fun isCalculatorLandscapeViewport(maxWidth: Dp, maxHeight: Dp): Boolean {
    return maxWidth > maxHeight && maxWidth >= 520.dp
}

/**
 * Dedicated Landscape-Responsive Calculator Layout:
 * - Streamlined top header band containing ONLY the official CALQ logo + Save/Bookmark button
 *   grouped compactly on the left alongside a spacious 2-row expression/result display
 * - Full-width 7x5 keypad combining the 3x5 Scientific cluster and 4x5 Standard grid
 * - Preserves all ViewModel state and never mutates the user's persisted portrait mode
 */
@Composable
private fun LandscapeCalculatorLayout(
    uiState: CalculatorUiState,
    viewModel: CalculatorViewModel,
    soundManager: TactileFeedbackManager,
    canSave: Boolean,
    reducedMotion: Boolean,
    onOpenSaveDialog: () -> Unit,
    availableHeight: Dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val clearLabel = if (uiState.expression.isEmpty() && uiState.displayValue == "0") "AC" else "C"
    val topBandHeight = when {
        availableHeight < 380.dp -> 80.dp
        availableHeight < 460.dp -> 90.dp
        else -> 104.dp
    }
    val logoSize = if (availableHeight < 380.dp) 32.dp else 36.dp
    val keyDigitStyle = if (availableHeight < 420.dp) {
        CalqMonoTypography.keypadDigit.copy(fontSize = 20.sp, lineHeight = 24.sp)
    } else {
        CalqMonoTypography.keypadDigit
    }
    val keyOpStyle = if (availableHeight < 420.dp) {
        CalqMonoTypography.keypadOperator.copy(fontSize = 22.sp, lineHeight = 26.sp)
    } else {
        CalqMonoTypography.keypadOperator
    }
    val keyUtilStyle = if (availableHeight < 420.dp) {
        CalqMonoTypography.keypadUtility.copy(fontSize = 15.sp, lineHeight = 18.sp)
    } else {
        CalqMonoTypography.keypadUtility
    }
    val keySciStyle = if (availableHeight < 420.dp) {
        CalqMonoTypography.monoSmall.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium)
    } else {
        CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.Medium)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("calculator_landscape_layout")
    ) {
        // 1. Streamlined Landscape Top Band: Compact Brand + Save Group (Left) + Full-Width Display (Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(topBandHeight)
                .testTag("calculator_landscape_header"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalqLogo(
                    size = logoSize,
                    contentDescription = "CALQ",
                    modifier = Modifier.testTag("calculator_brand_logo")
                )
                IconButton(
                    onClick = onOpenSaveDialog,
                    enabled = canSave,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("save_calculation_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save Calculation",
                        tint = if (canSave) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.38f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            VerticalDivider(thickness = CalqSpacing.divider, color = colors.gridBorder)

            // Spacious 2-Row Display on Right
            StitchCalculatorDisplay(
                expression = uiState.expression,
                primaryResult = uiState.primaryResultText,
                isErrorState = uiState.isResultErrorState,
                supportingErrorText = uiState.primaryResultSupportingText,
                evaluationEventId = uiState.evaluationEventId,
                errorEventId = uiState.errorEventId,
                clearEventId = uiState.clearEventId,
                lastClearHadContent = uiState.lastClearHadContent,
                compact = true,
                isLandscape = true,
                reducedMotion = reducedMotion,
                soundManager = soundManager,
                onBackspace = {
                    val before = viewModel.uiState.value
                    viewModel.onBackspace()
                    val after = viewModel.uiState.value
                    after.expression != before.expression ||
                        after.displayValue != before.displayValue ||
                        after.hasError != before.hasError
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // 2. Unified 5-Row Architectural Keypad (Left 3x5 Scientific + Right 4x5 Standard)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(colors.gridBorder)
                .padding(top = CalqSpacing.divider),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Left 3x5 Scientific Panel
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
            ) {
                // Sci Row 1: sin, cos, tan
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    LandscapeSciCell(
                        label = if (uiState.isInverse) "sin⁻¹" else "sin",
                        contentDescriptionText = if (uiState.isInverse) "Inverse Sine" else "Sine",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_sin",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("sin") }
                    )
                    LandscapeSciCell(
                        label = if (uiState.isInverse) "cos⁻¹" else "cos",
                        contentDescriptionText = if (uiState.isInverse) "Inverse Cosine" else "Cosine",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_cos",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("cos") }
                    )
                    LandscapeSciCell(
                        label = if (uiState.isInverse) "tan⁻¹" else "tan",
                        contentDescriptionText = if (uiState.isInverse) "Inverse Tangent" else "Tangent",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_tan",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("tan") }
                    )
                }

                // Sci Row 2: log, ln, 1/x
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    LandscapeSciCell(
                        label = if (uiState.isInverse) "10ˣ" else "log",
                        contentDescriptionText = if (uiState.isInverse) "Ten to the power of x" else "Base 10 Logarithm",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_log",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("log") }
                    )
                    LandscapeSciCell(
                        label = if (uiState.isInverse) "eˣ" else "ln",
                        contentDescriptionText = if (uiState.isInverse) "Euler number to the power of x" else "Natural Logarithm",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_ln",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("ln") }
                    )
                    LandscapeSciCell(
                        label = "1/x",
                        contentDescriptionText = "Reciprocal",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_reciprocal",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("reciprocal") }
                    )
                }

                // Sci Row 3: x², xʸ, n!
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    LandscapeSciCell(
                        label = "x²",
                        contentDescriptionText = "Square",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_square",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("sqr") }
                    )
                    LandscapeSciCell(
                        label = "xʸ",
                        contentDescriptionText = "Power",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_power",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("pow") }
                    )
                    LandscapeSciCell(
                        label = "n!",
                        contentDescriptionText = "Factorial",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_factorial",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("fact") }
                    )
                }

                // Sci Row 4: √x, ∛x, π
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    LandscapeSciCell(
                        label = "√x",
                        contentDescriptionText = "Square Root",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_sqrt",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("sqrt") }
                    )
                    LandscapeSciCell(
                        label = "∛x",
                        contentDescriptionText = "Cube Root",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_cbrt",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("cbrt") }
                    )
                    LandscapeSciCell(
                        label = "π",
                        contentDescriptionText = "Pi",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_pi",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onConstant("π") }
                    )
                }

                // Sci Row 5: (, ), e
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    LandscapeSciCell(
                        label = "(",
                        contentDescriptionText = "Open Parenthesis",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_paren_open",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onParenthesis(true) }
                    )
                    LandscapeSciCell(
                        label = ")",
                        contentDescriptionText = "Close Parenthesis",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_paren_close",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onParenthesis(false) }
                    )
                    LandscapeSciCell(
                        label = "e",
                        contentDescriptionText = "Euler Constant e",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        testTag = "key_e",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onConstant("e") }
                    )
                }
            }

            // Right 4x5 Standard Keypad (fluid row weights filling available height)
            Column(
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
            ) {
                // Row 1: AC/C, +/−, %, ÷
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    CalqKeypadCell(
                        label = clearLabel,
                        backgroundColor = colors.keypadCellBg,
                        pressedBackgroundColor = colors.keypadCellPressedBg,
                        contentColor = colors.primary,
                        textStyle = keyUtilStyle,
                        contentDescriptionText = if (clearLabel == "AC") "All Clear" else "Clear",
                        keyType = SoundKeyType.UTILITY,
                        soundManager = soundManager,
                        testTag = "key_clear",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onClear() }
                    )
                    CalqKeypadCell(
                        label = "+/−",
                        backgroundColor = colors.keypadCellBg,
                        pressedBackgroundColor = colors.keypadCellPressedBg,
                        contentColor = colors.onSurface,
                        textStyle = keyUtilStyle,
                        contentDescriptionText = "Toggle Sign",
                        keyType = SoundKeyType.UTILITY,
                        soundManager = soundManager,
                        testTag = "key_negate",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onNegate() }
                    )
                    CalqKeypadCell(
                        label = "%",
                        backgroundColor = colors.keypadCellBg,
                        pressedBackgroundColor = colors.keypadCellPressedBg,
                        contentColor = colors.onSurface,
                        textStyle = keyUtilStyle,
                        contentDescriptionText = "Percent",
                        keyType = SoundKeyType.UTILITY,
                        soundManager = soundManager,
                        testTag = "key_percent",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onPercentage() }
                    )
                    CalqKeypadCell(
                        label = "÷",
                        backgroundColor = colors.keypadOperatorBg,
                        pressedBackgroundColor = colors.keypadOperatorPressedBg,
                        contentColor = colors.keypadOperatorContent,
                        textStyle = keyOpStyle,
                        contentDescriptionText = "Divide",
                        keyType = SoundKeyType.OPERATOR,
                        soundManager = soundManager,
                        testTag = "key_divide",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onOperator("÷") }
                    )
                }

                // Row 2: 7, 8, 9, ×
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    listOf("7", "8", "9").forEach { digit ->
                        CalqKeypadCell(
                            label = digit,
                            backgroundColor = colors.keypadCellBg,
                            pressedBackgroundColor = colors.keypadCellPressedBg,
                            contentColor = colors.onSurface,
                            textStyle = keyDigitStyle,
                            keyType = SoundKeyType.NUMBER,
                            soundManager = soundManager,
                            testTag = "key_$digit",
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { viewModel.onDigit(digit) }
                        )
                    }
                    CalqKeypadCell(
                        label = "×",
                        backgroundColor = colors.keypadOperatorBg,
                        pressedBackgroundColor = colors.keypadOperatorPressedBg,
                        contentColor = colors.keypadOperatorContent,
                        textStyle = keyOpStyle,
                        contentDescriptionText = "Multiply",
                        keyType = SoundKeyType.OPERATOR,
                        soundManager = soundManager,
                        testTag = "key_multiply",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onOperator("×") }
                    )
                }

                // Row 3: 4, 5, 6, −
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    listOf("4", "5", "6").forEach { digit ->
                        CalqKeypadCell(
                            label = digit,
                            backgroundColor = colors.keypadCellBg,
                            pressedBackgroundColor = colors.keypadCellPressedBg,
                            contentColor = colors.onSurface,
                            textStyle = keyDigitStyle,
                            keyType = SoundKeyType.NUMBER,
                            soundManager = soundManager,
                            testTag = "key_$digit",
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { viewModel.onDigit(digit) }
                        )
                    }
                    CalqKeypadCell(
                        label = "−",
                        backgroundColor = colors.keypadOperatorBg,
                        pressedBackgroundColor = colors.keypadOperatorPressedBg,
                        contentColor = colors.keypadOperatorContent,
                        textStyle = keyOpStyle,
                        contentDescriptionText = "Subtract",
                        keyType = SoundKeyType.OPERATOR,
                        soundManager = soundManager,
                        testTag = "key_subtract",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onOperator("-") }
                    )
                }

                // Row 4: 1, 2, 3, +
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    listOf("1", "2", "3").forEach { digit ->
                        CalqKeypadCell(
                            label = digit,
                            backgroundColor = colors.keypadCellBg,
                            pressedBackgroundColor = colors.keypadCellPressedBg,
                            contentColor = colors.onSurface,
                            textStyle = keyDigitStyle,
                            keyType = SoundKeyType.NUMBER,
                            soundManager = soundManager,
                            testTag = "key_$digit",
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { viewModel.onDigit(digit) }
                        )
                    }
                    CalqKeypadCell(
                        label = "+",
                        backgroundColor = colors.keypadOperatorBg,
                        pressedBackgroundColor = colors.keypadOperatorPressedBg,
                        contentColor = colors.keypadOperatorContent,
                        textStyle = keyOpStyle,
                        contentDescriptionText = "Add",
                        keyType = SoundKeyType.OPERATOR,
                        soundManager = soundManager,
                        testTag = "key_add",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onOperator("+") }
                    )
                }

                // Row 5: 0, ., ⌫, =
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    CalqKeypadCell(
                        label = "0",
                        backgroundColor = colors.keypadCellBg,
                        pressedBackgroundColor = colors.keypadCellPressedBg,
                        contentColor = colors.onSurface,
                        textStyle = keyDigitStyle,
                        keyType = SoundKeyType.NUMBER,
                        soundManager = soundManager,
                        testTag = "key_0",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onDigit("0") }
                    )
                    CalqKeypadCell(
                        label = ".",
                        backgroundColor = colors.keypadCellBg,
                        pressedBackgroundColor = colors.keypadCellPressedBg,
                        contentColor = colors.onSurface,
                        textStyle = keyDigitStyle,
                        contentDescriptionText = "Decimal Point",
                        keyType = SoundKeyType.NUMBER,
                        soundManager = soundManager,
                        testTag = "key_decimal",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onDecimal() }
                    )
                    CalqKeypadCell(
                        label = "⌫",
                        icon = Icons.AutoMirrored.Outlined.Backspace,
                        backgroundColor = colors.keypadCellBg,
                        pressedBackgroundColor = colors.keypadCellPressedBg,
                        contentColor = colors.onSurface,
                        contentDescriptionText = "Backspace",
                        keyType = SoundKeyType.UTILITY,
                        soundManager = soundManager,
                        testTag = "key_backspace",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onBackspace() }
                    )
                    CalqKeypadCell(
                        label = "=",
                        backgroundColor = colors.keypadOperatorBg,
                        pressedBackgroundColor = colors.keypadOperatorPressedBg,
                        contentColor = colors.keypadOperatorContent,
                        textStyle = keyOpStyle,
                        contentDescriptionText = "Equals",
                        keyType = SoundKeyType.EQUALS,
                        hapticType = null,
                        soundManager = soundManager,
                        testTag = "key_equals",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onEquals() }
                    )
                }
            }
        }
    }
}

@Composable
private fun LandscapeSciCell(
    label: String,
    contentDescriptionText: String,
    textStyle: androidx.compose.ui.text.TextStyle,
    soundManager: TactileFeedbackManager,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalCalqColors.current
    CalqKeypadCell(
        label = label,
        backgroundColor = colors.surfaceContainerLow,
        pressedBackgroundColor = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
        textStyle = textStyle,
        contentDescriptionText = contentDescriptionText,
        keyType = SoundKeyType.UTILITY,
        soundManager = soundManager,
        testTag = testTag,
        modifier = modifier,
        onClick = onClick
    )
}
