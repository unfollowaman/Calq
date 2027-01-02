package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.audio.HapticType
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationEntity
import com.example.math.AngleUnit
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.ui.components.CalqDialog
import com.example.ui.components.CalqOutlinedButton
import com.example.ui.components.CalqPrimaryButton
import com.example.ui.components.LocalIsDrawerOpen
import com.example.ui.components.TypesetMathDisplay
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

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
internal fun QuickHistoryDialog(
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

@Composable
internal fun StitchCalculatorDisplay(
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

    LaunchedEffect(isErrorState) {
        if (!isErrorState && shakeOffsetDp.value != 0f) {
            shakeOffsetDp.snapTo(0f)
        }
    }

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
                            DisplayExpressionText(
                                expression = expression,
                                typesetExpr = typesetExpr,
                                isErrorState = isErrorState,
                                showExpressionCursor = showExpressionCursor,
                                hasGhost = activeGhost != null,
                                visualCursor = visualCursor,
                                caretAlpha = caretAlphaAnim.value,
                                caretColor = caretColor,
                                expressionFontSize = expressionFontSize,
                                multiLine = false,
                                textLayout = exprTextLayout,
                                onTextLayout = { exprTextLayout = it },
                                onCursorTap = { rawOffset ->
                                    caretActivityNonce += 1L
                                    onCursorChange(rawOffset)
                                }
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
                                DisplayMainResultText(
                                    primaryResult = primaryResult,
                                    resultFontSize = resultFontSize,
                                    primaryResultColor = primaryResultColor,
                                    isErrorState = isErrorState,
                                    canCopyResult = canCopyResult,
                                    copyResult = copyResult,
                                    shakeOffsetDp = shakeOffsetDp.value,
                                    liveMainTranslationY = liveMainTranslationY,
                                    liveMainScale = liveMainScale,
                                    liveMainAlpha = liveMainAlpha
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
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.End
                ) {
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
                                DisplayExpressionText(
                                    expression = expression,
                                    typesetExpr = typesetExpr,
                                    isErrorState = isErrorState,
                                    showExpressionCursor = showExpressionCursor,
                                    hasGhost = activeGhost != null,
                                    visualCursor = visualCursor,
                                    caretAlpha = caretAlphaAnim.value,
                                    caretColor = caretColor,
                                    expressionFontSize = expressionFontSize,
                                    multiLine = true,
                                    textLayout = exprTextLayout,
                                    onTextLayout = { exprTextLayout = it },
                                    onCursorTap = { rawOffset ->
                                        caretActivityNonce += 1L
                                        onCursorChange(rawOffset)
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(lineSpacing))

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
                                        DisplayMainResultText(
                                            primaryResult = primaryResult,
                                            resultFontSize = resultFontSize,
                                            primaryResultColor = primaryResultColor,
                                            isErrorState = isErrorState,
                                            canCopyResult = canCopyResult,
                                            copyResult = copyResult,
                                            shakeOffsetDp = shakeOffsetDp.value,
                                            liveMainTranslationY = liveMainTranslationY,
                                            liveMainScale = liveMainScale,
                                            liveMainAlpha = liveMainAlpha
                                        )
                                    }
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

                        if (activeGhost != null) {
                            DisplayVanishGhostOverlay(
                                ghost = activeGhost,
                                vanishExprProgress = vanishExprProgress.value,
                                vanishMainProgress = vanishMainProgress.value,
                                isLandscape = false,
                                modifier = Modifier.matchParentSize()
                            )
                        }
                    }
                }
            }

            if (isLandscape && activeGhost != null) {
                DisplayVanishGhostOverlay(
                    ghost = activeGhost,
                    vanishExprProgress = vanishExprProgress.value,
                    vanishMainProgress = vanishMainProgress.value,
                    isLandscape = true,
                    modifier = Modifier
                        .matchParentSize()
                        .wrapContentHeight(align = Alignment.Bottom, unbounded = true)
                )
            }
        }
    }
}

@Composable
private fun DisplayExpressionText(
    expression: String,
    typesetExpr: TypesetMathDisplay,
    isErrorState: Boolean,
    showExpressionCursor: Boolean,
    hasGhost: Boolean,
    visualCursor: Int,
    caretAlpha: Float,
    caretColor: Color,
    expressionFontSize: TextUnit,
    multiLine: Boolean,
    textLayout: TextLayoutResult?,
    onTextLayout: (TextLayoutResult) -> Unit,
    onCursorTap: (Int) -> Unit
) {
    val colors = LocalCalqColors.current
    val baseStyle = MaterialTheme.typography.headlineMedium.copy(
        fontWeight = FontWeight.Normal,
        fontSize = expressionFontSize,
        fontFeatureSettings = "tnum"
    )
    Text(
        text = if (expression.isEmpty()) AnnotatedString(" ") else typesetExpr.annotatedText,
        style = if (multiLine) baseStyle.copy(lineHeight = (expressionFontSize.value + 6f).sp) else baseStyle,
        color = colors.onSurfaceVariant,
        textAlign = TextAlign.End,
        maxLines = if (multiLine) Int.MAX_VALUE else 1,
        onTextLayout = onTextLayout,
        modifier = Modifier
            .padding(vertical = 2.dp)
            .pointerInput(expression, typesetExpr, isErrorState) {
                if (expression.isNotEmpty() && !isErrorState) {
                    detectTapGestures { tapOffset ->
                        textLayout?.let { layout ->
                            val visualOffset = layout.getOffsetForPosition(tapOffset)
                            val rawOffset = typesetExpr.toRawOffset(visualOffset)
                            onCursorTap(rawOffset.coerceIn(0, expression.length))
                        }
                    }
                }
            }
            .drawWithContent {
                drawContent()
                if (showExpressionCursor && !hasGhost && caretAlpha > 0.01f && expression.isNotEmpty()) {
                    val caretRect = textLayout?.let {
                        it.getCursorRect(visualCursor.coerceIn(0, it.layoutInput.text.length))
                    }
                    if (caretRect != null) {
                        val strokeWidthPx = 2.dp.toPx()
                        val x = caretRect.left.coerceIn(strokeWidthPx / 2f, size.width - strokeWidthPx / 2f)
                        drawLine(
                            color = caretColor.copy(alpha = caretAlpha),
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

@Composable
private fun DisplayMainResultText(
    primaryResult: String,
    resultFontSize: TextUnit,
    primaryResultColor: Color,
    isErrorState: Boolean,
    canCopyResult: Boolean,
    copyResult: () -> Unit,
    shakeOffsetDp: Float,
    liveMainTranslationY: Float,
    liveMainScale: Float,
    liveMainAlpha: Float
) {
    val density = LocalDensity.current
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
                translationX = with(density) { shakeOffsetDp.dp.toPx() }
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

@Composable
private fun DisplayVanishGhostOverlay(
    ghost: DisplayVanishSnapshot,
    vanishExprProgress: Float,
    vanishMainProgress: Float,
    isLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val density = LocalDensity.current

    val tExpr = vanishExprProgress.coerceIn(0f, 1f)
    val exprMotionT = NumeralVanishMotionEasing.transform(tExpr)
    val exprAlpha = (1f - NumeralVanishAlphaEasing.transform(tExpr)).coerceIn(0f, 1f)
    val exprScale = 1f - (1f - CalqMotion.clearExpressionVanishScale) * exprMotionT
    val exprLiftPx = with(density) { (CalqMotion.clearExpressionLiftDp * exprMotionT).dp.toPx() }

    val tMain = vanishMainProgress.coerceIn(0f, 1f)
    val mainMotionT = NumeralVanishMotionEasing.transform(tMain)
    val mainAlpha = (1f - NumeralVanishAlphaEasing.transform(tMain)).coerceIn(0f, 1f)
    val mainScale = 1f - (1f - CalqMotion.clearVanishScale) * mainMotionT
    val mainLiftPx = with(density) { (CalqMotion.clearVanishLiftDp * mainMotionT).dp.toPx() }

    Column(
        modifier = modifier.clearAndSetSemantics {},
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .let { if (isLandscape) it else it.weight(1f, fill = false) }
                .graphicsLayer {
                    translationY = -exprLiftPx
                    scaleX = exprScale
                    scaleY = exprScale
                    alpha = exprAlpha
                    transformOrigin = TransformOrigin(1f, 0.5f)
                }
                .clipToBounds(),
            contentAlignment = if (isLandscape) Alignment.CenterEnd else Alignment.BottomEnd
        ) {
            val baseStyle = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Normal,
                fontSize = ghost.expressionFontSize,
                fontFeatureSettings = "tnum"
            )
            TypesetMathText(
                expression = ghost.expression.ifEmpty { " " },
                enableSubscripts = false,
                style = if (isLandscape) baseStyle else baseStyle.copy(lineHeight = (ghost.expressionFontSize.value + 6f).sp),
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = if (isLandscape) 1 else Int.MAX_VALUE,
                softWrap = !isLandscape,
                modifier = if (isLandscape) {
                    Modifier.wrapContentWidth(align = Alignment.End, unbounded = true)
                } else {
                    Modifier.padding(vertical = 2.dp)
                }
            )
        }

        Spacer(modifier = Modifier.height(ghost.lineSpacing))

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
                    text = ghost.primaryResult.ifEmpty { " " },
                    fontFamily = MulishFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = ghost.resultFontSize,
                    lineHeight = (ghost.resultFontSize.value + 6f).sp,
                    letterSpacing = (-0.75).sp,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = ghost.resultFontSize,
                        lineHeight = (ghost.resultFontSize.value + 6f).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = ghost.primaryResultColor,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.wrapContentWidth(align = Alignment.End, unbounded = true)
                )
            }

            if (ghost.isErrorState && ghost.supportingErrorText != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = ghost.supportingErrorText,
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
