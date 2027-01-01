package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.audio.HapticType
import com.example.audio.SoundKeyType
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationEntity
import com.example.math.AngleUnit
import com.example.math.MathEngine
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.math.SaveValidationResult
import com.example.ui.components.CalqDialog
import com.example.ui.components.CalqHamburgerCloseIcon
import com.example.ui.components.CalqKeypadCell
import com.example.ui.components.CalqOutlinedButton
import com.example.ui.components.CalqPrimaryButton
import com.example.ui.calculator.CalculationExportPalette
import com.example.ui.calculator.CalculationPngExporter
import com.example.ui.components.CalqScientificKey
import com.example.ui.components.CalqScientificModeIcon
import com.example.ui.components.LocalIsDrawerOpen
import com.example.ui.components.TypesetMathText
import com.example.ui.components.buildInteractiveTypesetMath
import com.example.ui.components.calqDottedSurface
import com.example.ui.components.elasticOverscroll
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.MulishFontFamily
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorSessionState
import com.example.viewmodel.CalculatorUiState
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

internal fun buildShareCalculationText(
    expression: String,
    primaryResult: String,
    isResultErrorState: Boolean
): String {
    if (isResultErrorState) return ""
    val expr = expression.trim()
    val result = primaryResult.trim()
    return when {
        expr.isNotEmpty() && result.isNotEmpty() && expr != result -> "$expr = $result"
        result.isNotEmpty() && result != "0" -> result
        expr.isNotEmpty() -> expr
        else -> ""
    }
}

internal fun buildShareCalculationText(uiState: CalculatorUiState): String {
    return buildShareCalculationText(
        expression = uiState.expression,
        primaryResult = uiState.primaryResultText,
        isResultErrorState = uiState.isResultErrorState
    )
}

internal fun createShareCalculationIntent(shareText: String): Intent {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    return Intent.createChooser(sendIntent, "Share calculation")
}

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    soundManager: TactileFeedbackManager,
    onOpenMenu: () -> Unit,
    onSaveCalculation: (expression: String, result: String, title: String) -> Unit,
    onShareCalculation: ((String) -> Unit)? = null,
    onOpenHistory: (() -> Unit)? = null,
    onOpenGraphing: (() -> Unit)? = null,
    onOpenMatrix: (() -> Unit)? = null,
    onOpenConversions: (() -> Unit)? = null,
    onSendToConverter: ((numericValue: String) -> Unit)? = null,
    onSendToGraph: ((expressionOrValue: String) -> Unit)? = null,
    onShowMessage: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val hasHistory by viewModel.hasHistory.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val context = LocalContext.current
    val view = LocalView.current
    val coroutineScope = rememberCoroutineScope()
    val reducedMotion = rememberReducedMotion()

    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitle by remember { mutableStateOf("") }
    var showQuickHistory by remember { mutableStateOf(false) }
    var isExportingShare by remember { mutableStateOf(false) }

    val canSave = sessionState.canSaveCalculation
    val primaryResultText = sessionState.primaryResultText
    val isResultErrorState = sessionState.isResultErrorState
    val shareText = remember(sessionState.expression, primaryResultText, isResultErrorState) {
        buildShareCalculationText(
            expression = sessionState.expression,
            primaryResult = primaryResultText,
            isResultErrorState = isResultErrorState
        )
    }
    val canShare = shareText.isNotEmpty()
    val isScientific = sessionState.mode == CalculatorMode.SCIENTIFIC

    val sciToggleBg by animateColorAsState(
        targetValue = if (isScientific) colors.primaryContainer else Color.Transparent,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.exitDurationMs),
        label = "sciToggleBg"
    )
    val rawNumericForHandoff = remember(sessionState.expression, primaryResultText, isResultErrorState) {
        if (isResultErrorState) return@remember null
        val cleaned = primaryResultText.trim().replace(",", "")
        val num = cleaned.toDoubleOrNull() ?: return@remember null
        if (!num.isFinite()) return@remember null
        if (sessionState.expression.isBlank() && cleaned == "0") return@remember null
        cleaned
    }
    val exprForGraphHandoff = remember(sessionState.expression, rawNumericForHandoff, isResultErrorState) {
        if (isResultErrorState) return@remember null
        sessionState.expression.trim().takeIf { it.isNotEmpty() } ?: rawNumericForHandoff
    }
    val sciToggleTint by animateColorAsState(
        targetValue = if (isScientific) colors.primary else colors.onSurface,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.exitDurationMs),
        label = "sciToggleTint"
    )

    val triggerShare: () -> Unit = {
        if (canShare && !isExportingShare) {
            soundManager.performHaptic(view, HapticType.TICK)
            if (onShareCalculation != null) {
                onShareCalculation(shareText)
            } else {
                isExportingShare = true
                val snapshotExpr = sessionState.expression
                val snapshotResult = primaryResultText
                val snapshotAngle = sessionState.angleUnit
                val exportPalette = CalculationExportPalette.fromCalqColors(colors)
                coroutineScope.launch {
                    val result = withContext(Dispatchers.IO) {
                        CalculationPngExporter.exportToCachePng(
                            context = context,
                            expression = snapshotExpr,
                            primaryResult = snapshotResult,
                            angleUnit = snapshotAngle,
                            palette = exportPalette
                        )
                    }
                    isExportingShare = false
                    result.onSuccess { pngFile ->
                        runCatching {
                            context.startActivity(CalculationPngExporter.createShareIntent(context, pngFile))
                        }.onFailure {
                            onShowMessage?.invoke("Unable to open share sheet")
                        }
                    }.onFailure {
                        soundManager.performHaptic(view, HapticType.REJECT)
                        onShowMessage?.invoke("Unable to export calculation image")
                    }
                }
            }
        }
    }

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
                sessionState = sessionState,
                hasHistory = hasHistory,
                viewModel = viewModel,
                soundManager = soundManager,
                canSave = canSave,
                canShare = canShare && !isExportingShare,
                reducedMotion = reducedMotion,
                onOpenMenu = onOpenMenu,
                onShare = triggerShare,
                onOpenSaveDialog = {
                    saveTitle = ""
                    showSaveDialog = true
                },
                onOpenRecentHistory = {
                    soundManager.performHaptic(view, HapticType.TICK)
                    showQuickHistory = true
                },
                onOpenGraphing = onOpenGraphing,
                onOpenMatrix = onOpenMatrix,
                onOpenConversions = onOpenConversions,
                onSendToConverter = if (onSendToConverter != null) {
                    { rawNumericForHandoff?.let(onSendToConverter) }
                } else {
                    null
                },
                canSendToConverter = rawNumericForHandoff != null,
                onSendToGraph = if (onSendToGraph != null) {
                    { exprForGraphHandoff?.let(onSendToGraph) }
                } else {
                    null
                },
                canSendToGraph = exprForGraphHandoff != null,
                availableHeight = maxHeight,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val isCompactPortrait = maxHeight < 700.dp
            val targetRowHeight = when {
                isScientific && isCompactPortrait -> 48.dp
                isScientific -> 54.dp
                isCompactPortrait -> 60.dp
                maxHeight >= 820.dp -> 74.dp
                else -> 68.dp
            }
            val keypadRowHeight by animateDpAsState(
                targetValue = targetRowHeight,
                animationSpec = tween(
                    durationMillis = if (reducedMotion) 0 else CalqMotion.enterDurationMs,
                    easing = FastOutSlowInEasing
                ),
                label = "keypadRowHeight"
            )
            val keyGap = if (isScientific || isCompactPortrait) 6.dp else 8.dp
            val sectionGap = if (isScientific || isCompactPortrait) 8.dp else 12.dp
            val isDrawerOpen = LocalIsDrawerOpen.current

            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .testTag("calculator_portrait_layout")
            ) {
                // 1. Refined Home Header: Menu (Left) | Share → Save → Scientific (Right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(start = 6.dp, end = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("hamburger_menu_button")
                    ) {
                        CalqHamburgerCloseIcon(
                            isOpen = isDrawerOpen,
                            tint = colors.onSurface,
                            iconSize = 25.dp,
                            contentDescription = if (isDrawerOpen) "Close Navigation Menu" else "Open Navigation Menu"
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        IconButton(
                            onClick = triggerShare,
                            enabled = canShare && !isExportingShare,
                            modifier = Modifier
                                .size(CalqSpacing.touchTarget)
                                .testTag("share_calculation_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share Calculation as PNG",
                                tint = if (canShare && !isExportingShare) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.38f),
                                modifier = Modifier.size(23.dp)
                            )
                        }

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
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                soundManager.performHaptic(view, HapticType.TOGGLE)
                                viewModel.toggleMode()
                            },
                            modifier = Modifier
                                .size(CalqSpacing.touchTarget)
                                .semantics {
                                    contentDescription = if (isScientific) {
                                        "Collapse Scientific Controls"
                                    } else {
                                        "Expand Scientific Controls"
                                    }
                                    stateDescription = if (isScientific) "Expanded" else "Collapsed"
                                }
                                .testTag("toggle_mode_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CalqShapes.default)
                                    .background(sciToggleBg),
                                contentAlignment = Alignment.Center
                            ) {
                                CalqScientificModeIcon(
                                    tint = sciToggleTint,
                                    iconSize = 24.dp
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(thickness = CalqSpacing.divider, color = colors.gridBorder)

                Spacer(modifier = Modifier.height(sectionGap))

                // 2. Dotted Rounded Display Card (Angle + History + Copy on Left, Editable Expression/Result on Right)
                StitchCalculatorDisplay(
                    expression = sessionState.expression,
                    cursorIndex = sessionState.cursorIndex,
                    showExpressionCursor = !sessionState.isNewCalculation && sessionState.expression.isNotEmpty() && !isResultErrorState,
                    primaryResult = primaryResultText,
                    angleUnit = sessionState.angleUnit,
                    isErrorState = isResultErrorState,
                    supportingErrorText = sessionState.primaryResultSupportingText,
                    evaluationEventId = sessionState.evaluationEventId,
                    errorEventId = sessionState.errorEventId,
                    clearEventId = sessionState.clearEventId,
                    lastClearHadContent = sessionState.lastClearHadContent,
                    compact = isScientific || isCompactPortrait,
                    reducedMotion = reducedMotion,
                    hasHistory = hasHistory,
                    soundManager = soundManager,
                    onToggleAngleUnit = {
                        soundManager.performHaptic(view, HapticType.TOGGLE)
                        viewModel.toggleAngleUnit()
                    },
                    onCursorChange = { index ->
                        soundManager.performHaptic(view, HapticType.TICK)
                        viewModel.setCursorIndex(index)
                    },
                    onOpenRecentHistory = {
                        soundManager.performHaptic(view, HapticType.TICK)
                        showQuickHistory = true
                    },
                    onSendToConverter = if (onSendToConverter != null) {
                        {
                            rawNumericForHandoff?.let { value ->
                                soundManager.performHaptic(view, HapticType.TICK)
                                onSendToConverter(value)
                            }
                        }
                    } else {
                        null
                    },
                    canSendToConverter = rawNumericForHandoff != null,
                    onSendToGraph = if (onSendToGraph != null) {
                        {
                            exprForGraphHandoff?.let { expr ->
                                soundManager.performHaptic(view, HapticType.TICK)
                                onSendToGraph(expr)
                            }
                        }
                    } else {
                        null
                    },
                    canSendToGraph = exprForGraphHandoff != null,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(if (isScientific) 6.dp else sectionGap))

                // 3. Expandable Scientific Panel (2nd toggle + 3x5 Function Strip)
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
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val invDuration = if (reducedMotion) 0 else CalqMotion.exitDurationMs
                            val invBg by animateColorAsState(
                                targetValue = if (sessionState.isInverse) colors.primary else colors.surfaceContainerLow,
                                animationSpec = tween(invDuration),
                                label = "invBg"
                            )
                            val invBorder by animateColorAsState(
                                targetValue = if (sessionState.isInverse) colors.primary else colors.outlineVariant,
                                animationSpec = tween(invDuration),
                                label = "invBorder"
                            )
                            val invFg by animateColorAsState(
                                targetValue = if (sessionState.isInverse) colors.onPrimary else colors.onSurface,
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
                                        contentDescription = if (sessionState.isInverse) "Inverse functions active" else "Enable inverse functions"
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
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        ScientificKeypad(
                            isInverse = sessionState.isInverse,
                            soundManager = soundManager,
                            viewModel = viewModel,
                            reducedMotion = reducedMotion
                        )
                    }
                }

                // 4. Rounded 4x5 Standard Keypad (preserving Backspace and all existing operations)
                StandardKeypad(
                    isClearAll = sessionState.isClearAll,
                    soundManager = soundManager,
                    viewModel = viewModel,
                    rowHeight = keypadRowHeight,
                    roundedStyle = true,
                    keySpacing = keyGap,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.padding(
                        start = 12.dp,
                        end = 12.dp,
                        top = if (isScientific) 4.dp else 0.dp,
                        bottom = if (isCompactPortrait) 8.dp else 12.dp
                    )
                )
            }
        }
    }

    if (showSaveDialog) {
        val validation = sessionState.saveValidation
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
                        val finalCheck = if (validPayload != null && !sessionState.hasError) {
                            MathEngine.validateForSaving(validPayload.expression, sessionState.angleUnit) as? SaveValidationResult.Valid
                        } else {
                            null
                        }
                        if (finalCheck != null) {
                            onSaveCalculation(finalCheck.expression, finalCheck.canonicalResult, saveTitle)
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
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        val finalCheck = if (validPayload != null && !sessionState.hasError) {
                            MathEngine.validateForSaving(validPayload.expression, sessionState.angleUnit) as? SaveValidationResult.Valid
                        } else {
                            null
                        }
                        if (finalCheck != null) {
                            onSaveCalculation(finalCheck.expression, finalCheck.canonicalResult, saveTitle)
                            showSaveDialog = false
                        }
                    }
                ),
                shape = CalqShapes.default,
                colors = calqChassisTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_calculation_title_input")
            )
        }
    }

    if (showQuickHistory) {
        val recentHistory by viewModel.historyEntries.collectAsStateWithLifecycle()
        val recentEntries = remember(recentHistory) { recentHistory.take(8) }
        QuickHistoryDialog(
            entries = recentEntries,
            numberFormat = sessionState.numberFormat,
            soundManager = soundManager,
            onRecallEntry = { entry ->
                viewModel.recallCalculation(entry)
                showQuickHistory = false
            },
            onOpenAllHistory = onOpenHistory?.let { openAll ->
                {
                    showQuickHistory = false
                    openAll()
                }
            },
            onDismiss = { showQuickHistory = false }
        )
    }
}

@Composable
private fun QuickHistoryDialog(
    entries: List<CalculationEntity>,
    numberFormat: NumberFormatStyle,
    soundManager: TactileFeedbackManager,
    onRecallEntry: (CalculationEntity) -> Unit,
    onOpenAllHistory: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val colors = LocalCalqColors.current
    val view = LocalView.current
    val clipboard = LocalClipboardManager.current

    CalqDialog(
        title = "Recent calculations",
        onDismissRequest = onDismiss,
        dismissAction = {
            CalqOutlinedButton(
                text = "Close",
                onClick = onDismiss,
                borderColor = colors.outlineVariant,
                testTag = "quick_history_close_button"
            )
        },
        confirmAction = {
            if (onOpenAllHistory != null) {
                CalqPrimaryButton(
                    text = "All history",
                    onClick = onOpenAllHistory,
                    testTag = "quick_history_view_all_button"
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quick_history_sheet")
        ) {
            if (entries.isEmpty()) {
                Text(
                    text = "No recent calculations yet. Press = to evaluate and save an entry.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .elasticOverscroll(Orientation.Vertical)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        val formattedResult = remember(entry.result, numberFormat) {
                            NumberFormatter.formatRawString(entry.result, numberFormat)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CalqShapes.default)
                                .clickable(role = Role.Button) {
                                    soundManager.performHaptic(view, HapticType.TICK)
                                    onRecallEntry(entry)
                                }
                                .padding(horizontal = 4.dp, vertical = 8.dp)
                                .testTag("quick_history_item_${entry.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            ) {
                                TypesetMathText(
                                    expression = entry.expression,
                                    enableSubscripts = false,
                                    style = CalqMonoTypography.monoSmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "= $formattedResult",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(formattedResult))
                                    soundManager.performHaptic(view, HapticType.CONFIRM)
                                },
                                modifier = Modifier
                                    .size(CalqSpacing.touchTarget)
                                    .testTag("quick_history_copy_${entry.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy result",
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        HorizontalDivider(thickness = CalqSpacing.divider, color = colors.gridBorder)
                    }
                }
            }
        }
    }
}

private val NumeralVanishMotionEasing: Easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val NumeralVanishAlphaEasing: Easing = CubicBezierEasing(0.32f, 0f, 0.72f, 1f)
private val NumeralZeroSettleEasing: Easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

internal data class DisplayVanishSnapshot(
    val expression: String,
    val primaryResult: String,
    val resultFontSize: TextUnit,
    val primaryResultColor: Color,
    val isErrorState: Boolean,
    val supportingErrorText: String?,
    val expressionFontSize: TextUnit,
    val lineSpacing: Dp
)

internal class DisplayVanishBuffer {
    var hasRecordedContent: Boolean = false
        private set
    var expression: String = ""
        private set
    var primaryResult: String = "0"
        private set
    var resultFontSize: TextUnit = TextUnit.Unspecified
        private set
    var primaryResultColor: Color = Color.Unspecified
        private set
    var isErrorState: Boolean = false
        private set
    var supportingErrorText: String? = null
        private set
    var expressionFontSize: TextUnit = TextUnit.Unspecified
        private set
    var lineSpacing: Dp = Dp.Unspecified
        private set

    private var capturedClearEventId: Long = -1L
    private var capturedSnapshot: DisplayVanishSnapshot? = null
    internal var snapshotAllocationsCount: Int = 0
        private set

    fun recordCurrent(
        expression: String,
        primaryResult: String,
        resultFontSize: TextUnit,
        primaryResultColor: Color,
        isErrorState: Boolean,
        supportingErrorText: String?,
        expressionFontSize: TextUnit,
        lineSpacing: Dp
    ) {
        hasRecordedContent = true
        this.expression = expression
        this.primaryResult = primaryResult
        this.resultFontSize = resultFontSize
        this.primaryResultColor = primaryResultColor
        this.isErrorState = isErrorState
        this.supportingErrorText = supportingErrorText
        this.expressionFontSize = expressionFontSize
        this.lineSpacing = lineSpacing
    }

    fun acquireSnapshotForClear(clearEventId: Long): DisplayVanishSnapshot? {
        if (!hasRecordedContent) return null
        if (capturedClearEventId != clearEventId) {
            capturedClearEventId = clearEventId
            snapshotAllocationsCount++
            capturedSnapshot = DisplayVanishSnapshot(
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
        return capturedSnapshot
    }

    fun releaseCapturedSnapshot() {
        capturedSnapshot = null
        capturedClearEventId = -1L
    }
}

@Composable
private fun StitchCalculatorDisplay(
    expression: String,
    cursorIndex: Int = expression.length,
    showExpressionCursor: Boolean = false,
    primaryResult: String,
    angleUnit: AngleUnit,
    isErrorState: Boolean,
    supportingErrorText: String?,
    evaluationEventId: Long,
    errorEventId: Long,
    clearEventId: Long = 0L,
    lastClearHadContent: Boolean = false,
    compact: Boolean,
    isLandscape: Boolean = false,
    reducedMotion: Boolean,
    hasHistory: Boolean = false,
    soundManager: TactileFeedbackManager,
    onToggleAngleUnit: () -> Unit,
    onCursorChange: (Int) -> Unit = {},
    onOpenRecentHistory: (() -> Unit)? = null,
    onSendToConverter: (() -> Unit)? = null,
    canSendToConverter: Boolean = false,
    onSendToGraph: (() -> Unit)? = null,
    canSendToGraph: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val view = LocalView.current
    val density = LocalDensity.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val exprScrollState = rememberScrollState()
    val resultScrollState = rememberScrollState()
    val isDrawerOpen = LocalIsDrawerOpen.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var exprTextLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val clampedCursor = cursorIndex.coerceIn(0, expression.length)
    val typesetExpr = remember(expression, colors.primary) {
        buildInteractiveTypesetMath(
            rawExpression = expression,
            caretHintColor = colors.primary.copy(alpha = 0.7f),
            operatorTint = null
        )
    }
    val visualCursor = remember(typesetExpr, clampedCursor) {
        typesetExpr.toVisualOffset(clampedCursor)
            .coerceIn(0, typesetExpr.annotatedText.length)
    }
    val caretAlphaAnim = remember { Animatable(if (showExpressionCursor) 1f else 0f) }
    var caretActivityNonce by remember { mutableLongStateOf(0L) }
    LaunchedEffect(
        showExpressionCursor,
        reducedMotion,
        isDrawerOpen,
        expression,
        clampedCursor,
        angleUnit,
        caretActivityNonce
    ) {
        if (!showExpressionCursor) {
            caretAlphaAnim.snapTo(0f)
            return@LaunchedEffect
        }
        if (reducedMotion || isDrawerOpen) {
            caretAlphaAnim.snapTo(1f)
            return@LaunchedEffect
        }
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            caretAlphaAnim.snapTo(1f)
            repeat(CalqMotion.caretBlinkCycleCount) {
                caretAlphaAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = CalqMotion.caretBlinkPeriodMs, easing = LinearEasing)
                )
                caretAlphaAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = CalqMotion.caretBlinkPeriodMs, easing = LinearEasing)
                )
            }
            caretAlphaAnim.snapTo(1f)
        }
    }
    val caretColor = colors.primary

    val shakeOffsetDp = remember { Animatable(0f) }
    val resultScale = remember { Animatable(1f) }
    val copyFlashAlpha = remember { Animatable(0f) }
    var recentlyCopied by remember { mutableStateOf(false) }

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

    LaunchedEffect(recentlyCopied) {
        if (recentlyCopied) {
            delay(1400L)
            recentlyCopied = false
        }
    }

    val canCopyResult = primaryResult.isNotBlank() && !isErrorState
    val copyResult: () -> Unit = {
        if (canCopyResult) {
            clipboardManager.setText(AnnotatedString(primaryResult))
            soundManager.performHaptic(view, HapticType.CONFIRM)
            recentlyCopied = true
            if (!reducedMotion) {
                scope.launch {
                    copyFlashAlpha.snapTo(0.28f)
                    copyFlashAlpha.animateTo(0f, tween(160))
                }
            }
        }
    }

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

    // Light mode uses WCAG-AA high-contrast primary ink;
    // Dark mode preserves crisp high-contrast onSurface output.
    val primaryResultColor = when {
        isErrorState -> colors.error
        !colors.isDark -> colors.primary
        else -> colors.onSurface
    }

    val displayVanishBuffer = remember { DisplayVanishBuffer() }
    if (clearEventId == lastHandledClearEventId) {
        displayVanishBuffer.recordCurrent(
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

    LaunchedEffect(expression, visualCursor, exprTextLayout, exprScrollState.maxValue, isLandscape) {
        if (expression.isEmpty() || clampedCursor >= expression.length) {
            exprScrollState.scrollTo(exprScrollState.maxValue)
        } else {
            val layout = exprTextLayout
            if (layout != null && exprScrollState.viewportSize > 0) {
                val safeVisualCursor = visualCursor.coerceIn(0, layout.layoutInput.text.length)
                val caretRect = layout.getCursorRect(safeVisualCursor)
                val viewport = exprScrollState.viewportSize
                val margin = with(density) { 24.dp.roundToPx() }
                if (isLandscape) {
                    val caretLeft = caretRect.left.toInt()
                    if (caretLeft < exprScrollState.value + margin) {
                        exprScrollState.animateScrollTo((caretLeft - margin).coerceAtLeast(0))
                    } else if (caretLeft > exprScrollState.value + viewport - margin) {
                        exprScrollState.animateScrollTo(
                            (caretLeft - viewport + margin).coerceIn(0, exprScrollState.maxValue)
                        )
                    }
                } else {
                    val caretTop = caretRect.top.toInt()
                    val caretBottom = caretRect.bottom.toInt()
                    if (caretTop < exprScrollState.value + margin) {
                        exprScrollState.animateScrollTo((caretTop - margin).coerceAtLeast(0))
                    } else if (caretBottom > exprScrollState.value + viewport - margin) {
                        exprScrollState.animateScrollTo(
                            (caretBottom - viewport + margin).coerceIn(0, exprScrollState.maxValue)
                        )
                    }
                }
            }
        }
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
            displayVanishBuffer.releaseCapturedSnapshot()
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
            if (reducedMotion || hasNonZeroContent) {
                displayVanishBuffer.releaseCapturedSnapshot()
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
                val snapshot = displayVanishBuffer.acquireSnapshotForClear(clearEventId)
                displayVanishBuffer.releaseCapturedSnapshot()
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
                displayVanishBuffer.releaseCapturedSnapshot()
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
        isPendingClearLaunch && lastClearHadContent -> displayVanishBuffer.acquireSnapshotForClear(clearEventId)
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

    val dotColor = if (colors.isDark) {
        colors.onSurfaceVariant.copy(alpha = 0.14f)
    } else {
        colors.outline.copy(alpha = 0.22f)
    }
    val displaySurfaceColor = if (isLandscape) {
        colors.surfaceContainerHigh.copy(alpha = copyFlashAlpha.value)
    } else {
        if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest
    }
    val displayShapeModifier = if (isLandscape) {
        Modifier
            .background(displaySurfaceColor)
            .calqDottedSurface(
                dotColor = dotColor,
                dotDiameter = 2.dp,
                spacing = 24.dp,
                edgePadding = 10.dp
            )
    } else {
        Modifier
            .clip(CalqShapes.lg)
            .background(displaySurfaceColor)
            .background(colors.surfaceContainerHigh.copy(alpha = copyFlashAlpha.value))
            .calqDottedSurface(
                dotColor = dotColor,
                dotDiameter = 2.dp,
                spacing = 28.dp,
                edgePadding = 16.dp
            )
            .border(CalqSpacing.divider, colors.outlineVariant, CalqShapes.lg)
    }

    Column(
        modifier = modifier
            .then(displayShapeModifier)
            .pointerInput(canCopyResult, primaryResult, reducedMotion) {
                detectTapGestures(
                    onLongPress = {
                        copyResult()
                    }
                )
            }
            .padding(
                start = if (isLandscape) 8.dp else 14.dp,
                end = if (isLandscape) 16.dp else 18.dp,
                top = if (isLandscape) 4.dp else if (compact) 8.dp else 14.dp,
                bottom = when {
                    isLandscape -> 6.dp
                    compact -> 8.dp
                    else -> 16.dp
                }
            )
            .testTag("calculator_display"),
        verticalArrangement = if (isLandscape) Arrangement.Bottom else Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
    ) {
        Box(
            modifier = if (isLandscape) Modifier.fillMaxWidth() else Modifier.fillMaxSize(),
            contentAlignment = if (isLandscape) Alignment.BottomEnd else Alignment.Center
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        AngleUnitBadgePill(
                            angleUnit = angleUnit,
                            onClick = onToggleAngleUnit
                        )
                        if (onOpenRecentHistory != null) {
                            IconButton(
                                onClick = onOpenRecentHistory,
                                modifier = Modifier
                                    .size(CalqSpacing.touchTarget)
                                    .testTag("calculator_history_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = "Quick History",
                                    tint = if (hasHistory) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = copyResult,
                            enabled = canCopyResult,
                            modifier = Modifier
                                .size(CalqSpacing.touchTarget)
                                .testTag("copy_result_button")
                        ) {
                            Icon(
                                imageVector = if (recentlyCopied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                contentDescription = if (recentlyCopied) "Result copied" else "Copy Result",
                                tint = if (recentlyCopied) colors.primary else if (canCopyResult) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (onSendToConverter != null) {
                            IconButton(
                                onClick = onSendToConverter,
                                enabled = canSendToConverter,
                                modifier = Modifier
                                    .size(CalqSpacing.touchTarget)
                                    .testTag("calc_send_to_converter_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SwapHoriz,
                                    contentDescription = "Send to Unit Converter",
                                    tint = if (canSendToConverter) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.35f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (onSendToGraph != null) {
                            IconButton(
                                onClick = onSendToGraph,
                                enabled = canSendToGraph,
                                modifier = Modifier
                                    .size(CalqSpacing.touchTarget)
                                    .testTag("calc_send_to_graph_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ShowChart,
                                    contentDescription = "Plot in Graphing",
                                    tint = if (canSendToGraph) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.35f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = recentlyCopied,
                            enter = if (reducedMotion) EnterTransition.None else fadeIn(tween(120)),
                            exit = if (reducedMotion) ExitTransition.None else fadeOut(tween(180))
                        ) {
                            Text(
                                text = "Copied",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.primary,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .testTag("calculator_copied_feedback")
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.End
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .elasticOverscroll(
                                    orientation = Orientation.Horizontal,
                                    enabled = exprScrollState.maxValue > 0,
                                    maxStretch = 28.dp
                                )
                                .horizontalScroll(exprScrollState),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = if (expression.isEmpty()) AnnotatedString(" ") else typesetExpr.annotatedText,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = expressionFontSize,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                onTextLayout = { exprTextLayout = it },
                                modifier = Modifier
                                    .padding(vertical = 2.dp)
                                    .pointerInput(expression, typesetExpr, isErrorState) {
                                        if (expression.isNotEmpty() && !isErrorState) {
                                            detectTapGestures { tapOffset ->
                                                val layout = exprTextLayout
                                                if (layout != null) {
                                                    val visualOffset = layout.getOffsetForPosition(tapOffset)
                                                    val rawOffset = typesetExpr.toRawOffset(visualOffset)
                                                    caretActivityNonce += 1L
                                                    onCursorChange(rawOffset.coerceIn(0, expression.length))
                                                }
                                            }
                                        }
                                    }
                                    .drawWithContent {
                                        drawContent()
                                        val currentCaretAlpha = caretAlphaAnim.value
                                        if (showExpressionCursor && activeGhost == null && currentCaretAlpha > 0.01f && expression.isNotEmpty()) {
                                            val layout = exprTextLayout
                                            val caretRect = layout?.let {
                                                it.getCursorRect(visualCursor.coerceIn(0, it.layoutInput.text.length))
                                            }
                                            if (caretRect != null) {
                                                val strokeWidthPx = 2.dp.toPx()
                                                val x = caretRect.left.coerceIn(strokeWidthPx / 2f, size.width - strokeWidthPx / 2f)
                                                drawLine(
                                                    color = caretColor.copy(alpha = currentCaretAlpha),
                                                    start = Offset(x, caretRect.top),
                                                    end = Offset(x, caretRect.bottom),
                                                    strokeWidth = strokeWidthPx
                                                )
                                            }
                                        }
                                    }
                                    .testTag("display_expression_text")
                            )
                        }

                        Spacer(modifier = Modifier.height(lineSpacing))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .elasticOverscroll(
                                        orientation = Orientation.Horizontal,
                                        enabled = resultScrollState.maxValue > 0,
                                        maxStretch = 28.dp
                                    )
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
                                        .clickable(
                                            enabled = canCopyResult,
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            role = Role.Button,
                                            onClickLabel = "Copy Result",
                                            onClick = copyResult
                                        )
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
                    }
                }
            } else {
                // Live authoritative Portrait display column:
                // Top-left utility row (DEG/RAD + Quick History) stays anchored at the top,
                // while calculation steps and the answer anchor at the bottom right above the keypad
                // and grow upward as the expression expands.
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.End
                ) {
                    // Top Row: Interactive DEG/RAD Pill + Quick History (Top-Left) & Cross-Tool Actions (Top-Right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            AngleUnitBadgePill(
                                angleUnit = angleUnit,
                                onClick = onToggleAngleUnit
                            )
                            if (onOpenRecentHistory != null) {
                                IconButton(
                                    onClick = onOpenRecentHistory,
                                    modifier = Modifier
                                        .size(CalqSpacing.touchTarget)
                                        .testTag("calculator_history_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.History,
                                        contentDescription = "Quick History",
                                        tint = if (hasHistory) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                        if (onSendToConverter != null || onSendToGraph != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (onSendToConverter != null) {
                                    IconButton(
                                        onClick = onSendToConverter,
                                        enabled = canSendToConverter,
                                        modifier = Modifier
                                            .size(CalqSpacing.touchTarget)
                                            .testTag("calc_send_to_converter_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.SwapHoriz,
                                            contentDescription = "Send to Unit Converter",
                                            tint = if (canSendToConverter) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.35f),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                if (onSendToGraph != null) {
                                    IconButton(
                                        onClick = onSendToGraph,
                                        enabled = canSendToGraph,
                                        modifier = Modifier
                                            .size(CalqSpacing.touchTarget)
                                            .testTag("calc_send_to_graph_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.ShowChart,
                                            contentDescription = "Plot in Graphing",
                                            tint = if (canSendToGraph) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.35f),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Bottom,
                            horizontalAlignment = Alignment.End
                        ) {
                            // Calculation Steps: starts right above answer/keypad and expands upward
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                                    .elasticOverscroll(
                                        orientation = Orientation.Vertical,
                                        enabled = exprScrollState.maxValue > 0,
                                        maxStretch = 28.dp
                                    )
                                    .verticalScroll(exprScrollState),
                                contentAlignment = Alignment.BottomEnd
                            ) {
                                Text(
                                    text = if (expression.isEmpty()) AnnotatedString(" ") else typesetExpr.annotatedText,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = expressionFontSize,
                                        lineHeight = (expressionFontSize.value + 6f).sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.onSurfaceVariant,
                                    textAlign = TextAlign.End,
                                    onTextLayout = { exprTextLayout = it },
                                    modifier = Modifier
                                        .padding(vertical = 2.dp)
                                        .pointerInput(expression, typesetExpr, isErrorState) {
                                            if (expression.isNotEmpty() && !isErrorState) {
                                                detectTapGestures { tapOffset ->
                                                    val layout = exprTextLayout
                                                    if (layout != null) {
                                                        val visualOffset = layout.getOffsetForPosition(tapOffset)
                                                        val rawOffset = typesetExpr.toRawOffset(visualOffset)
                                                        caretActivityNonce += 1L
                                                        onCursorChange(rawOffset.coerceIn(0, expression.length))
                                                    }
                                                }
                                            }
                                        }
                                        .drawWithContent {
                                            drawContent()
                                            val currentCaretAlpha = caretAlphaAnim.value
                                            if (showExpressionCursor && activeGhost == null && currentCaretAlpha > 0.01f && expression.isNotEmpty()) {
                                                val layout = exprTextLayout
                                                val caretRect = layout?.let {
                                                    it.getCursorRect(visualCursor.coerceIn(0, it.layoutInput.text.length))
                                                }
                                                if (caretRect != null) {
                                                    val strokeWidthPx = 2.dp.toPx()
                                                    val x = caretRect.left.coerceIn(strokeWidthPx / 2f, size.width - strokeWidthPx / 2f)
                                                    drawLine(
                                                        color = caretColor.copy(alpha = currentCaretAlpha),
                                                        start = Offset(x, caretRect.top),
                                                        end = Offset(x, caretRect.bottom),
                                                        strokeWidth = strokeWidthPx
                                                    )
                                                }
                                            }
                                        }
                                        .testTag("display_expression_text")
                                )
                            }

                            Spacer(modifier = Modifier.height(lineSpacing))

                            // Answer Row: Copy Action (Bottom-Left) + Result (Bottom-Right)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.End
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        IconButton(
                                            onClick = copyResult,
                                            enabled = canCopyResult,
                                            modifier = Modifier
                                                .size(CalqSpacing.touchTarget)
                                                .testTag("copy_result_button")
                                        ) {
                                            Icon(
                                                imageVector = if (recentlyCopied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                                contentDescription = if (recentlyCopied) "Result copied" else "Copy Result",
                                                tint = if (recentlyCopied) colors.primary else if (canCopyResult) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.35f),
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        AnimatedVisibility(
                                            visible = recentlyCopied,
                                            enter = if (reducedMotion) EnterTransition.None else fadeIn(tween(120)),
                                            exit = if (reducedMotion) ExitTransition.None else fadeOut(tween(180))
                                        ) {
                                            Surface(
                                                shape = CalqShapes.sm,
                                                color = colors.primaryContainer.copy(alpha = 0.72f),
                                                modifier = Modifier.testTag("calculator_copied_feedback")
                                            ) {
                                                Text(
                                                    text = "Copied",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = colors.primary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .elasticOverscroll(
                                                orientation = Orientation.Horizontal,
                                                enabled = resultScrollState.maxValue > 0,
                                                maxStretch = 28.dp
                                            )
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
                                                .clickable(
                                                    enabled = canCopyResult,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null,
                                                    role = Role.Button,
                                                    onClickLabel = "Copy Result",
                                                    onClick = copyResult
                                                )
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
                        }

                        // Ephemeral GPU-composited vanish ghost when clearing an active portrait calculation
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

                            Column(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clearAndSetSemantics {},
                                verticalArrangement = Arrangement.Bottom,
                                horizontalAlignment = Alignment.End
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f, fill = false)
                                        .graphicsLayer {
                                            translationY = -exprLiftPx
                                            scaleX = exprScale
                                            scaleY = exprScale
                                            alpha = exprAlpha
                                            transformOrigin = TransformOrigin(1f, 0.5f)
                                        }
                                        .clipToBounds(),
                                    contentAlignment = Alignment.BottomEnd
                                ) {
                                    TypesetMathText(
                                        expression = activeGhost.expression.ifEmpty { " " },
                                        enableSubscripts = false,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Normal,
                                            fontSize = activeGhost.expressionFontSize,
                                            lineHeight = (activeGhost.expressionFontSize.value + 6f).sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = colors.onSurfaceVariant,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(activeGhost.lineSpacing))

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .graphicsLayer {
                                                translationY = -mainLiftPx
                                                scaleX = mainScale
                                                scaleY = mainScale
                                                alpha = mainAlpha
                                                transformOrigin = TransformOrigin(1f, 0.5f)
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
            }

            // Ephemeral GPU-composited vanish ghost when clearing an active landscape calculation
            if (isLandscape && activeGhost != null) {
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

                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .wrapContentHeight(align = Alignment.Bottom, unbounded = true)
                        .clearAndSetSemantics {},
                    verticalArrangement = Arrangement.Bottom,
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
                        TypesetMathText(
                            expression = activeGhost.expression.ifEmpty { " " },
                            enableSubscripts = false,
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

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    translationY = -mainLiftPx
                                    scaleX = mainScale
                                    scaleY = mainScale
                                    alpha = mainAlpha
                                    transformOrigin = TransformOrigin(1f, 0.5f)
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
    roundedStyle: Boolean = true,
    keySpacing: Dp = 8.dp,
    reducedMotion: Boolean = rememberReducedMotion(),
    modifier: Modifier = Modifier
) {
    StandardKeypad(
        isClearAll = uiState.expression.isEmpty() && uiState.displayValue == "0",
        soundManager = soundManager,
        viewModel = viewModel,
        rowHeight = rowHeight,
        roundedStyle = roundedStyle,
        keySpacing = keySpacing,
        reducedMotion = reducedMotion,
        modifier = modifier
    )
}

@Composable
internal fun StandardKeypad(
    isClearAll: Boolean,
    soundManager: TactileFeedbackManager,
    viewModel: CalculatorViewModel,
    rowHeight: Dp = 68.dp,
    roundedStyle: Boolean = true,
    keySpacing: Dp = 8.dp,
    reducedMotion: Boolean = rememberReducedMotion(),
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val clearLabel = if (isClearAll) "AC" else "C"

    val cellShape = if (roundedStyle) CalqShapes.md else CalqShapes.none
    val spacing = if (roundedStyle) keySpacing else CalqSpacing.divider

    val numBg = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest
    val numPressedBg = if (colors.isDark) colors.surfaceContainerHigh else colors.surfaceContainerLow
    val numBorder = if (roundedStyle) BorderStroke(CalqSpacing.divider, colors.outlineVariant) else null

    val opBg = if (roundedStyle) colors.primaryContainer else colors.keypadOperatorBg
    val opPressedBg = if (roundedStyle) lerp(colors.primaryContainer, colors.primary, 0.22f) else colors.keypadOperatorPressedBg
    val opContent = if (roundedStyle) colors.primary else colors.keypadOperatorContent
    val opBorder = if (roundedStyle) BorderStroke(CalqSpacing.divider, colors.primaryContainer) else null

    val eqBg = colors.primary
    val eqPressedBg = colors.primary.copy(alpha = 0.85f)
    val eqContent = colors.onPrimary

    val containerModifier = if (roundedStyle) {
        modifier.fillMaxWidth()
    } else {
        modifier
            .fillMaxWidth()
            .background(colors.gridBorder)
            .padding(top = CalqSpacing.divider)
    }

    Column(
        modifier = containerModifier,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        // Row 1: AC/C, +/−, %, ÷
        KeypadRow(height = rowHeight, spacing = spacing) {
            CalqKeypadCell(
                label = clearLabel,
                backgroundColor = numBg,
                pressedBackgroundColor = numPressedBg,
                contentColor = colors.primary,
                textStyle = CalqMonoTypography.keypadUtility,
                contentDescriptionText = if (clearLabel == "AC") "All Clear" else "Clear",
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_clear",
                shape = cellShape,
                border = numBorder,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onClear() }
            )
            CalqKeypadCell(
                label = "+/−",
                backgroundColor = numBg,
                pressedBackgroundColor = numPressedBg,
                contentColor = colors.onSurface,
                textStyle = CalqMonoTypography.keypadUtility,
                contentDescriptionText = "Toggle Sign",
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_negate",
                shape = cellShape,
                border = numBorder,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onNegate() }
            )
            CalqKeypadCell(
                label = "%",
                backgroundColor = numBg,
                pressedBackgroundColor = numPressedBg,
                contentColor = colors.onSurface,
                textStyle = CalqMonoTypography.keypadUtility,
                contentDescriptionText = "Percent",
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_percent",
                shape = cellShape,
                border = numBorder,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onPercentage() }
            )
            CalqKeypadCell(
                label = "÷",
                backgroundColor = opBg,
                pressedBackgroundColor = opPressedBg,
                contentColor = opContent,
                textStyle = CalqMonoTypography.keypadOperator,
                contentDescriptionText = "Divide",
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_divide",
                shape = cellShape,
                border = opBorder,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onOperator("÷") }
            )
        }

        // Row 2: 7, 8, 9, ×
        KeypadRow(height = rowHeight, spacing = spacing) {
            listOf("7", "8", "9").forEach { digit ->
                CalqKeypadCell(
                    label = digit,
                    backgroundColor = numBg,
                    pressedBackgroundColor = numPressedBg,
                    contentColor = colors.onSurface,
                    textStyle = CalqMonoTypography.keypadDigit,
                    keyType = SoundKeyType.NUMBER,
                    soundManager = soundManager,
                    reducedMotion = reducedMotion,
                    testTag = "key_$digit",
                    shape = cellShape,
                    border = numBorder,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.onDigit(digit) }
                )
            }
            CalqKeypadCell(
                label = "×",
                backgroundColor = opBg,
                pressedBackgroundColor = opPressedBg,
                contentColor = opContent,
                textStyle = CalqMonoTypography.keypadOperator,
                contentDescriptionText = "Multiply",
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_multiply",
                shape = cellShape,
                border = opBorder,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onOperator("×") }
            )
        }

        // Row 3: 4, 5, 6, −
        KeypadRow(height = rowHeight, spacing = spacing) {
            listOf("4", "5", "6").forEach { digit ->
                CalqKeypadCell(
                    label = digit,
                    backgroundColor = numBg,
                    pressedBackgroundColor = numPressedBg,
                    contentColor = colors.onSurface,
                    textStyle = CalqMonoTypography.keypadDigit,
                    keyType = SoundKeyType.NUMBER,
                    soundManager = soundManager,
                    reducedMotion = reducedMotion,
                    testTag = "key_$digit",
                    shape = cellShape,
                    border = numBorder,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.onDigit(digit) }
                )
            }
            CalqKeypadCell(
                label = "−",
                backgroundColor = opBg,
                pressedBackgroundColor = opPressedBg,
                contentColor = opContent,
                textStyle = CalqMonoTypography.keypadOperator,
                contentDescriptionText = "Subtract",
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_subtract",
                shape = cellShape,
                border = opBorder,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onOperator("-") }
            )
        }

        // Row 4: 1, 2, 3, +
        KeypadRow(height = rowHeight, spacing = spacing) {
            listOf("1", "2", "3").forEach { digit ->
                CalqKeypadCell(
                    label = digit,
                    backgroundColor = numBg,
                    pressedBackgroundColor = numPressedBg,
                    contentColor = colors.onSurface,
                    textStyle = CalqMonoTypography.keypadDigit,
                    keyType = SoundKeyType.NUMBER,
                    soundManager = soundManager,
                    reducedMotion = reducedMotion,
                    testTag = "key_$digit",
                    shape = cellShape,
                    border = numBorder,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.onDigit(digit) }
                )
            }
            CalqKeypadCell(
                label = "+",
                backgroundColor = opBg,
                pressedBackgroundColor = opPressedBg,
                contentColor = opContent,
                textStyle = CalqMonoTypography.keypadOperator,
                contentDescriptionText = "Add",
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_add",
                shape = cellShape,
                border = opBorder,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onOperator("+") }
            )
        }

        // Row 5: 0, ., Backspace, =
        KeypadRow(height = rowHeight, spacing = spacing) {
            CalqKeypadCell(
                label = "0",
                backgroundColor = numBg,
                pressedBackgroundColor = numPressedBg,
                contentColor = colors.onSurface,
                textStyle = CalqMonoTypography.keypadDigit,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_0",
                shape = cellShape,
                border = numBorder,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onDigit("0") }
            )
            CalqKeypadCell(
                label = ".",
                backgroundColor = numBg,
                pressedBackgroundColor = numPressedBg,
                contentColor = colors.onSurface,
                textStyle = CalqMonoTypography.keypadDigit,
                contentDescriptionText = "Decimal Point",
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_decimal",
                shape = cellShape,
                border = numBorder,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onDecimal() }
            )
            CalqKeypadCell(
                label = "⌫",
                icon = Icons.AutoMirrored.Outlined.Backspace,
                backgroundColor = numBg,
                pressedBackgroundColor = numPressedBg,
                contentColor = colors.onSurface,
                contentDescriptionText = "Backspace",
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_backspace",
                shape = cellShape,
                border = numBorder,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onBackspace() }
            )
            CalqKeypadCell(
                label = "=",
                backgroundColor = eqBg,
                pressedBackgroundColor = eqPressedBg,
                contentColor = eqContent,
                textStyle = CalqMonoTypography.keypadOperator,
                contentDescriptionText = "Equals",
                keyType = SoundKeyType.EQUALS,
                hapticType = null,
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_equals",
                shape = cellShape,
                border = null,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { viewModel.onEquals() }
            )
        }
    }
}

@Composable
private fun KeypadRow(
    height: Dp,
    spacing: Dp = CalqSpacing.divider,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        horizontalArrangement = Arrangement.spacedBy(spacing),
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
    reducedMotion: Boolean = rememberReducedMotion(),
    modifier: Modifier = Modifier
) {
    ScientificKeypad(
        isInverse = uiState.isInverse,
        soundManager = soundManager,
        viewModel = viewModel,
        reducedMotion = reducedMotion,
        modifier = modifier
    )
}

@Composable
internal fun ScientificKeypad(
    isInverse: Boolean,
    soundManager: TactileFeedbackManager,
    viewModel: CalculatorViewModel,
    reducedMotion: Boolean = rememberReducedMotion(),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(CalqSpacing.xs)
    ) {
        // Row 1: sin, cos, tan, log, ln (dynamic INV labels only)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CalqSpacing.xs)
        ) {
            CalqScientificKey(
                label = if (isInverse) "sin⁻¹" else "sin",
                animateLabelChanges = true,
                contentDescriptionText = if (isInverse) "Inverse Sine" else "Sine",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_sin",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("sin") }
            )
            CalqScientificKey(
                label = if (isInverse) "cos⁻¹" else "cos",
                animateLabelChanges = true,
                contentDescriptionText = if (isInverse) "Inverse Cosine" else "Cosine",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_cos",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("cos") }
            )
            CalqScientificKey(
                label = if (isInverse) "tan⁻¹" else "tan",
                animateLabelChanges = true,
                contentDescriptionText = if (isInverse) "Inverse Tangent" else "Tangent",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_tan",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("tan") }
            )
            CalqScientificKey(
                label = if (isInverse) "10ˣ" else "log",
                animateLabelChanges = true,
                contentDescriptionText = if (isInverse) "Ten to the power of x" else "Base 10 Logarithm",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_log",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("log") }
            )
            CalqScientificKey(
                label = if (isInverse) "eˣ" else "ln",
                animateLabelChanges = true,
                contentDescriptionText = if (isInverse) "Euler number to the power of x" else "Natural Logarithm",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_ln",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("ln") }
            )
        }

        // Row 2: x², xʸ, √x, ∛x, n! (static labels)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CalqSpacing.xs)
        ) {
            CalqScientificKey(
                label = "x²",
                contentDescriptionText = "Square",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_square",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("sqr") }
            )
            CalqScientificKey(
                label = "xʸ",
                contentDescriptionText = "Power",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_power",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("pow") }
            )
            CalqScientificKey(
                label = "√x",
                contentDescriptionText = "Square Root",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_sqrt",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("sqrt") }
            )
            CalqScientificKey(
                label = "∛x",
                contentDescriptionText = "Cube Root",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_cbrt",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("cbrt") }
            )
            CalqScientificKey(
                label = "n!",
                contentDescriptionText = "Factorial",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_factorial",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onScientificFunction("fact") }
            )
        }

        // Row 3: π, e, (, ), 1/x (static labels)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CalqSpacing.xs)
        ) {
            CalqScientificKey(
                label = "π",
                contentDescriptionText = "Pi",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_pi",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onConstant("π") }
            )
            CalqScientificKey(
                label = "e",
                contentDescriptionText = "Euler Constant e",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_e",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onConstant("e") }
            )
            CalqScientificKey(
                label = "(",
                contentDescriptionText = "Open Parenthesis",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_paren_open",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onParenthesis(true) }
            )
            CalqScientificKey(
                label = ")",
                contentDescriptionText = "Close Parenthesis",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
                testTag = "key_paren_close",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.onParenthesis(false) }
            )
            CalqScientificKey(
                label = "1/x",
                contentDescriptionText = "Reciprocal",
                soundManager = soundManager,
                reducedMotion = reducedMotion,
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

@Composable
private fun AngleUnitBadgePill(
    angleUnit: AngleUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val nextLabel = if (angleUnit == AngleUnit.DEG) "Radians" else "Degrees"
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = CalqSpacing.touchTarget)
            .clip(CalqShapes.default)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = "Angle unit ${angleUnit.name}, tap to switch to $nextLabel"
                stateDescription = angleUnit.name
            }
            .testTag("toggle_angle_button"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CalqShapes.default,
            color = colors.surfaceContainer,
            border = BorderStroke(CalqSpacing.divider, colors.outlineVariant)
        ) {
            Text(
                text = angleUnit.name,
                style = CalqMonoTypography.monoSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.primary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

/**
 * Dedicated Landscape-Responsive Calculator Layout:
 * - Streamlined top header band containing CALQ logo + Share + Bookmark + Menu
 *   alongside a spacious 2-row expression/result display (with DEG/RAD toggle + Copy)
 * - Full-width Scientific (with 2nd inverse key) + Standard grid
 */
@Composable
private fun LandscapeCalculatorLayout(
    sessionState: CalculatorSessionState,
    hasHistory: Boolean,
    viewModel: CalculatorViewModel,
    soundManager: TactileFeedbackManager,
    canSave: Boolean,
    canShare: Boolean,
    reducedMotion: Boolean,
    onOpenMenu: () -> Unit,
    onShare: () -> Unit,
    onOpenSaveDialog: () -> Unit,
    onOpenRecentHistory: () -> Unit,
    onOpenGraphing: (() -> Unit)?,
    onOpenMatrix: (() -> Unit)?,
    onOpenConversions: (() -> Unit)?,
    onSendToConverter: (() -> Unit)? = null,
    canSendToConverter: Boolean = false,
    onSendToGraph: (() -> Unit)? = null,
    canSendToGraph: Boolean = false,
    availableHeight: Dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val view = LocalView.current
    val isDrawerOpen = LocalIsDrawerOpen.current
    val clearLabel = if (sessionState.isClearAll) "AC" else "C"
    val topBandHeight = when {
        availableHeight < 380.dp -> 80.dp
        availableHeight < 460.dp -> 90.dp
        else -> 104.dp
    }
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
        // 1. Landscape Top Band: Menu + Save/Share/Mode (Left) + Display (Right)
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
                    .padding(start = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("hamburger_menu_button")
                ) {
                    CalqHamburgerCloseIcon(
                        isOpen = isDrawerOpen,
                        tint = colors.onSurface,
                        iconSize = 23.dp,
                        contentDescription = if (isDrawerOpen) "Close Navigation Menu" else "Open Navigation Menu"
                    )
                }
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
                        modifier = Modifier.size(21.dp)
                    )
                }
                IconButton(
                    onClick = onShare,
                    enabled = canShare,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("share_calculation_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share Calculation",
                        tint = if (canShare) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.38f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            VerticalDivider(thickness = CalqSpacing.divider, color = colors.gridBorder)

            // Spacious 2-Row Display on Right (with inline DEG/RAD, History & Copy)
            StitchCalculatorDisplay(
                expression = sessionState.expression,
                cursorIndex = sessionState.cursorIndex,
                showExpressionCursor = !sessionState.isNewCalculation && sessionState.expression.isNotEmpty() && !sessionState.isResultErrorState,
                primaryResult = sessionState.primaryResultText,
                angleUnit = sessionState.angleUnit,
                isErrorState = sessionState.isResultErrorState,
                supportingErrorText = sessionState.primaryResultSupportingText,
                evaluationEventId = sessionState.evaluationEventId,
                errorEventId = sessionState.errorEventId,
                clearEventId = sessionState.clearEventId,
                lastClearHadContent = sessionState.lastClearHadContent,
                compact = true,
                isLandscape = true,
                reducedMotion = reducedMotion,
                hasHistory = hasHistory,
                soundManager = soundManager,
                onToggleAngleUnit = {
                    soundManager.performHaptic(view, HapticType.TOGGLE)
                    viewModel.toggleAngleUnit()
                },
                onCursorChange = { index ->
                    soundManager.performHaptic(view, HapticType.TICK)
                    viewModel.setCursorIndex(index)
                },
                onOpenRecentHistory = onOpenRecentHistory,
                onSendToConverter = onSendToConverter,
                canSendToConverter = canSendToConverter,
                onSendToGraph = onSendToGraph,
                canSendToGraph = canSendToGraph,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // 2. Unified 5-Row Architectural Keypad (Left Scientific with 2nd + Right 4x5 Standard)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(colors.gridBorder)
                .padding(top = CalqSpacing.divider),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Left Scientific Panel
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
            ) {
                // Sci Row 1: 2nd, sin, cos, tan
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(CalqSpacing.divider)
                ) {
                    CalqKeypadCell(
                        label = "2nd",
                        backgroundColor = if (sessionState.isInverse) colors.primary else colors.surfaceContainerLow,
                        pressedBackgroundColor = if (sessionState.isInverse) colors.primary.copy(alpha = 0.85f) else colors.surfaceContainerHigh,
                        contentColor = if (sessionState.isInverse) colors.onPrimary else colors.primary,
                        textStyle = keySciStyle.copy(fontWeight = FontWeight.SemiBold),
                        contentDescriptionText = if (sessionState.isInverse) "Inverse functions active" else "Enable inverse functions",
                        keyType = SoundKeyType.UTILITY,
                        hapticType = HapticType.TOGGLE,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
                        testTag = "key_inverse",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.toggleInverse() }
                    )
                    LandscapeSciCell(
                        label = if (sessionState.isInverse) "sin⁻¹" else "sin",
                        contentDescriptionText = if (sessionState.isInverse) "Inverse Sine" else "Sine",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
                        testTag = "key_sin",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("sin") }
                    )
                    LandscapeSciCell(
                        label = if (sessionState.isInverse) "cos⁻¹" else "cos",
                        contentDescriptionText = if (sessionState.isInverse) "Inverse Cosine" else "Cosine",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
                        testTag = "key_cos",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("cos") }
                    )
                    LandscapeSciCell(
                        label = if (sessionState.isInverse) "tan⁻¹" else "tan",
                        contentDescriptionText = if (sessionState.isInverse) "Inverse Tangent" else "Tangent",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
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
                        label = if (sessionState.isInverse) "10ˣ" else "log",
                        contentDescriptionText = if (sessionState.isInverse) "Ten to the power of x" else "Base 10 Logarithm",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
                        testTag = "key_log",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("log") }
                    )
                    LandscapeSciCell(
                        label = if (sessionState.isInverse) "eˣ" else "ln",
                        contentDescriptionText = if (sessionState.isInverse) "Euler number to the power of x" else "Natural Logarithm",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
                        testTag = "key_ln",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("ln") }
                    )
                    LandscapeSciCell(
                        label = "1/x",
                        contentDescriptionText = "Reciprocal",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
                        testTag = "key_square",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("sqr") }
                    )
                    LandscapeSciCell(
                        label = "xʸ",
                        contentDescriptionText = "Power",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
                        testTag = "key_power",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("pow") }
                    )
                    LandscapeSciCell(
                        label = "n!",
                        contentDescriptionText = "Factorial",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
                        testTag = "key_sqrt",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("sqrt") }
                    )
                    LandscapeSciCell(
                        label = "∛x",
                        contentDescriptionText = "Cube Root",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
                        testTag = "key_cbrt",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onScientificFunction("cbrt") }
                    )
                    LandscapeSciCell(
                        label = "π",
                        contentDescriptionText = "Pi",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
                        testTag = "key_paren_open",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onParenthesis(true) }
                    )
                    LandscapeSciCell(
                        label = ")",
                        contentDescriptionText = "Close Parenthesis",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
                        testTag = "key_paren_close",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { viewModel.onParenthesis(false) }
                    )
                    LandscapeSciCell(
                        label = "e",
                        contentDescriptionText = "Euler Constant e",
                        textStyle = keySciStyle,
                        soundManager = soundManager,
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
                            reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
                            reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
                            reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
                        reducedMotion = reducedMotion,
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
    reducedMotion: Boolean = rememberReducedMotion(),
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
        reducedMotion = reducedMotion,
        testTag = testTag,
        modifier = modifier,
        onClick = onClick
    )
}

