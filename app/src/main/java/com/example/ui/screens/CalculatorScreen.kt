package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.HapticType
import com.example.audio.TactileFeedbackManager
import com.example.math.MathEngine
import com.example.math.SaveValidationResult
import com.example.ui.calculator.CalculationExportPalette
import com.example.ui.calculator.CalculationPngExporter
import com.example.ui.components.CalqHamburgerCloseIcon
import com.example.ui.components.CalqSaveCalculationDialog
import com.example.ui.components.CalqScientificModeIcon
import com.example.ui.components.LocalIsDrawerOpen
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorSessionState
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

internal fun buildShareCalculationText(sessionState: CalculatorSessionState): String {
    return buildShareCalculationText(
        expression = sessionState.expression,
        primaryResult = sessionState.primaryResultText,
        isResultErrorState = sessionState.isResultErrorState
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
        val submitSave: () -> Unit = {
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
        CalqSaveCalculationDialog(
            dialogTitle = "Save Calculation",
            previewExpression = validPayload?.let { "${it.expression} = ${it.canonicalResult}" },
            titleValue = saveTitle,
            onTitleChange = { saveTitle = it },
            onDismiss = { showSaveDialog = false },
            onConfirm = submitSave,
            confirmEnabled = validPayload != null,
            errorReason = (validation as? SaveValidationResult.Invalid)?.reason,
            titlePlaceholder = "e.g., Monthly Budget",
            titleInputTestTag = "save_calculation_title_input",
            confirmButtonTestTag = "confirm_save_calculation_button"
        )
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

/**
 * Responsive landscape threshold using viewport aspect ratio and width
 * rather than hardcoded device dimensions.
 */
internal fun isCalculatorLandscapeViewport(maxWidth: Dp, maxHeight: Dp): Boolean {
    return maxWidth > maxHeight && maxWidth >= 520.dp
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
            LandscapeScientificKeypad(
                isInverse = sessionState.isInverse,
                keySciStyle = keySciStyle,
                soundManager = soundManager,
                viewModel = viewModel,
                reducedMotion = reducedMotion,
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
            )
            StandardKeypad(
                isClearAll = sessionState.isClearAll,
                soundManager = soundManager,
                viewModel = viewModel,
                rowHeight = null,
                roundedStyle = false,
                equalsUsesOperatorStyle = true,
                digitTextStyle = keyDigitStyle,
                utilityTextStyle = keyUtilStyle,
                operatorTextStyle = keyOpStyle,
                reducedMotion = reducedMotion,
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight()
            )
        }
    }
}

