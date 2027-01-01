package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.math.MatrixData
import com.example.math.MatrixOperation
import com.example.math.MatrixResult
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.ui.components.CalqChip
import com.example.ui.components.CalqPrimaryButton
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.components.MatrixBracketContainer
import com.example.ui.components.calqDottedSurface
import com.example.ui.components.elasticOverscroll
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqScreenTextFieldColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.MatrixEditorState
import com.example.viewmodel.MatrixViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.roundToInt

private sealed interface FocusedMatrixField {
    data class Cell(val isMatrixA: Boolean, val row: Int, val col: Int) : FocusedMatrixField
    data object Scalar : FocusedMatrixField
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun MatrixScreen(
    viewModel: MatrixViewModel,
    numberFormat: NumberFormatStyle,
    onOpenMenu: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    onSendToCalculator: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val reducedMotion = rememberReducedMotion()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val op = uiState.selectedOperation

    var focusedField by remember { mutableStateOf<FocusedMatrixField?>(null) }
    var bringIntoViewJob by remember { mutableStateOf<Job?>(null) }
    var viewportHeightPx by remember { mutableIntStateOf(0) }
    var resultTopPx by remember { mutableFloatStateOf(0f) }
    var resultBottomPx by remember { mutableFloatStateOf(0f) }
    val currentImeBottomPx by rememberUpdatedState(WindowInsets.ime.getBottom(density))

    val matrixAFocusRequesters = remember {
        List(MatrixData.MAX_SIZE) { List(MatrixData.MAX_SIZE) { FocusRequester() } }
    }
    val matrixBFocusRequesters = remember {
        List(MatrixData.MAX_SIZE) { List(MatrixData.MAX_SIZE) { FocusRequester() } }
    }
    val scalarFocusRequester = remember { FocusRequester() }

    val triggerCompute: () -> Unit = {
        bringIntoViewJob?.cancel()
        bringIntoViewJob = null
        focusManager.clearFocus()
        focusedField = null
        viewModel.compute()
    }

    var swapCount by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else swapCount * 180f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "matrixSwapRotation"
    )

    // Clear stale measured result bounds whenever the result is cleared
    LaunchedEffect(uiState.result == null) {
        if (uiState.result == null) {
            resultTopPx = 0f
            resultBottomPx = 0f
        }
    }

    fun requestFieldBringIntoView(requester: BringIntoViewRequester) {
        bringIntoViewJob?.cancel()
        bringIntoViewJob = coroutineScope.launch {
            delay(120)
            requester.bringIntoView()
        }
    }

    fun nextTargetAfterCell(isMatrixA: Boolean, row: Int, col: Int): FocusRequester? {
        val state = if (isMatrixA) uiState.matrixA else uiState.matrixB
        val grid = if (isMatrixA) matrixAFocusRequesters else matrixBFocusRequesters
        if (col + 1 < state.cols) {
            return grid[row][col + 1]
        }
        if (row + 1 < state.rows) {
            return grid[row + 1][0]
        }
        return if (isMatrixA) {
            when {
                op.requiresScalar -> scalarFocusRequester
                op.requiresMatrixB -> matrixBFocusRequesters[0][0]
                else -> null
            }
        } else {
            null
        }
    }

    // Event-gated single continuous result reveal & haptic feedback.
    // Because MatrixScreen uses a full-measure verticalScroll Column, the exact result card
    // position and height are known immediately on the next layout frame — zero estimation,
    // zero two-stage jumps, and cleanly cancelled by rapid Compute taps or user touch scrolls.
    var lastHandledComputeEventId by rememberSaveable { mutableLongStateOf(uiState.computeEventId) }
    LaunchedEffect(uiState.computeEventId) {
        val currentResult = uiState.result
        if (uiState.computeEventId > lastHandledComputeEventId && currentResult != null) {
            lastHandledComputeEventId = uiState.computeEventId
            val haptic = if (currentResult is MatrixResult.Error) HapticType.REJECT else HapticType.CONFIRM
            tactile?.performHaptic(view, haptic)

            // If the soft keyboard was visible on Compute, allow its collapse animation to finish
            // before starting the single continuous scroll so viewport height does not shift mid-flight.
            if (currentImeBottomPx > 0) {
                withTimeoutOrNull(300L) {
                    snapshotFlow { currentImeBottomPx }.first { it == 0 }
                }
            }

            // Wait one layout frame so the newly composed result card and scrollState.maxValue settle.
            withFrameNanos { }
            if (resultBottomPx <= resultTopPx || viewportHeightPx <= 0) {
                withFrameNanos { }
            }

            val topComfortPx = with(density) { 16.dp.toPx() }
            val bottomComfortPx = with(density) { 24.dp.toPx() }
            val targetScrollPx = computeMatrixResultTargetScrollPx(
                currentScrollPx = scrollState.value,
                maxScrollPx = scrollState.maxValue,
                viewportHeightPx = viewportHeightPx,
                resultTopPx = resultTopPx,
                resultBottomPx = resultBottomPx,
                topComfortPx = topComfortPx,
                bottomComfortPx = bottomComfortPx
            )

            if (targetScrollPx != null) {
                if (reducedMotion) {
                    scrollState.scrollTo(targetScrollPx)
                } else {
                    val distancePx = abs(targetScrollPx - scrollState.value).toFloat()
                    val durationMs = computeResultScrollDurationMs(
                        distancePx = distancePx,
                        viewportHeightPx = viewportHeightPx.toFloat()
                    )
                    scrollState.animateScrollTo(
                        value = targetScrollPx,
                        animationSpec = tween(
                            durationMillis = durationMs,
                            easing = MatrixResultScrollEasing
                        )
                    )
                }
            }
        }
    }

    fun clearFocusIfInvalidForDimensions(isMatrixA: Boolean, newRows: Int, newCols: Int) {
        val current = focusedField
        if (current is FocusedMatrixField.Cell &&
            current.isMatrixA == isMatrixA &&
            (current.row >= newRows || current.col >= newCols)
        ) {
            focusManager.clearFocus()
            focusedField = null
        }
    }

    fun clearFocusIfInvalidForOperation(nextOp: MatrixOperation) {
        val current = focusedField
        val invalidated = when (current) {
            is FocusedMatrixField.Cell -> !current.isMatrixA && !nextOp.requiresMatrixB
            FocusedMatrixField.Scalar -> !nextOp.requiresScalar
            null -> false
        }
        if (invalidated) {
            focusManager.clearFocus()
            focusedField = null
        }
    }

    val quickSquareSize = if (
        uiState.matrixA.rows == uiState.matrixA.cols &&
        (!op.requiresMatrixB || (uiState.matrixB.rows == uiState.matrixA.rows && uiState.matrixB.cols == uiState.matrixA.cols))
    ) {
        uiState.matrixA.rows
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .imePadding()
            .testTag("matrix_screen")
    ) {
        CalqSectionTopBar(
            title = "Matrix",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .onSizeChanged { viewportHeightPx = it.height }
                .elasticOverscroll(Orientation.Vertical)
                .verticalScroll(scrollState)
                .padding(horizontal = CalqSpacing.pageMargin)
                .testTag("matrix_scroll_list"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top breathing room (0.dp + spacedBy 14.dp = 14.dp top margin, keeping y=0 exact)
            Spacer(modifier = Modifier.height(0.dp))

            // Quick Square Preset Row (2x2, 3x3, 4x4) matching Stitch header controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Size",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (MatrixData.MIN_SIZE..MatrixData.MAX_SIZE).forEach { n ->
                        CalqChip(
                            label = "${n}×${n}",
                            selected = quickSquareSize == n,
                            useMonospace = true,
                            onClick = {
                                clearFocusIfInvalidForDimensions(true, n, n)
                                clearFocusIfInvalidForDimensions(false, n, n)
                                viewModel.setDimensions(true, n, n)
                                viewModel.setDimensions(false, n, n)
                            },
                            testTag = "matrix_quick_size_$n"
                        )
                    }
                }
            }

            // Stitch Operation Chips (FlowRow)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Operation",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MatrixOperation.entries.forEach { item ->
                        CalqChip(
                            label = item.symbol,
                            selected = op == item,
                            useMonospace = true,
                            onClick = {
                                clearFocusIfInvalidForOperation(item)
                                viewModel.selectOperation(item)
                            },
                            testTag = "matrix_op_${item.name}"
                        )
                    }
                }
            }

            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)

            // Matrix A Editor Card
            MatrixEditorCard(
                title = "Matrix A",
                state = uiState.matrixA,
                tagPrefix = "matrix_a",
                reducedMotion = reducedMotion,
                cellFocusRequesters = matrixAFocusRequesters,
                hasFollowingSection = op.requiresScalar || op.requiresMatrixB,
                onAdvancePastLastCell = {
                    val target = nextTargetAfterCell(true, uiState.matrixA.rows - 1, uiState.matrixA.cols - 1)
                    if (target != null) {
                        runCatching { target.requestFocus() }
                    } else {
                        triggerCompute()
                    }
                },
                onChangeDimensions = { r, c ->
                    clearFocusIfInvalidForDimensions(true, r, c)
                    viewModel.setDimensions(true, r, c)
                },
                onCellChange = { r, c, v -> viewModel.updateCell(true, r, c, v) },
                onCellFocusChanged = { r, c, focused ->
                    if (focused) {
                        focusedField = FocusedMatrixField.Cell(true, r, c)
                    } else if (focusedField == FocusedMatrixField.Cell(true, r, c)) {
                        focusedField = null
                    }
                },
                onRequestBringIntoView = ::requestFieldBringIntoView,
                onClear = {
                    tactile?.performHaptic(view, HapticType.TICK)
                    viewModel.clearMatrix(true)
                },
                onIdentity = {
                    clearFocusIfInvalidForDimensions(true, uiState.matrixA.rows, uiState.matrixA.rows)
                    tactile?.performHaptic(view, HapticType.TICK)
                    viewModel.setIdentity(true)
                }
            )

            // Scalar k Editor Card
            if (op.requiresScalar) {
                Surface(
                    shape = CalqShapes.md,
                    color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
                    border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val scalarBringIntoView = remember { BringIntoViewRequester() }
                    val scalarImeAction = if (op.requiresMatrixB) ImeAction.Next else ImeAction.Done
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(scalarBringIntoView)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Scalar (k)",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )
                        OutlinedTextField(
                            value = uiState.scalarText,
                            onValueChange = { viewModel.onScalarChanged(it) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = scalarImeAction
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { runCatching { matrixBFocusRequesters[0][0].requestFocus() } },
                                onDone = { triggerCompute() }
                            ),
                            textStyle = CalqMonoTypography.monoLarge.copy(
                                color = colors.onSurface,
                                textAlign = TextAlign.Center
                            ),
                            shape = CalqShapes.default,
                            colors = calqScreenTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(scalarFocusRequester)
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) {
                                        focusedField = FocusedMatrixField.Scalar
                                        requestFieldBringIntoView(scalarBringIntoView)
                                    } else if (focusedField == FocusedMatrixField.Scalar) {
                                        focusedField = null
                                    }
                                }
                                .testTag("matrix_scalar_input")
                        )
                    }
                }
            }

            // Swap & Matrix B Card
            if (op.requiresMatrixB) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    OutlinedButton(
                        onClick = {
                            swapCount += 1
                            tactile?.performHaptic(view, HapticType.TOGGLE)
                            viewModel.swapMatrices()
                        },
                        shape = CalqShapes.default,
                        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surfaceContainerLowest,
                            contentColor = colors.onSurface
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                            .testTag("matrix_swap_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = null,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer { rotationZ = swapRotation }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Swap A ↔ B",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }

                MatrixEditorCard(
                    title = "Matrix B",
                    state = uiState.matrixB,
                    tagPrefix = "matrix_b",
                    reducedMotion = reducedMotion,
                    cellFocusRequesters = matrixBFocusRequesters,
                    hasFollowingSection = false,
                    onAdvancePastLastCell = triggerCompute,
                    onChangeDimensions = { r, c ->
                        clearFocusIfInvalidForDimensions(false, r, c)
                        viewModel.setDimensions(false, r, c)
                    },
                    onCellChange = { r, c, v -> viewModel.updateCell(false, r, c, v) },
                    onCellFocusChanged = { r, c, focused ->
                        if (focused) {
                            focusedField = FocusedMatrixField.Cell(false, r, c)
                        } else if (focusedField == FocusedMatrixField.Cell(false, r, c)) {
                            focusedField = null
                        }
                    },
                    onRequestBringIntoView = ::requestFieldBringIntoView,
                    onClear = {
                        tactile?.performHaptic(view, HapticType.TICK)
                        viewModel.clearMatrix(false)
                    },
                    onIdentity = {
                        clearFocusIfInvalidForDimensions(false, uiState.matrixB.rows, uiState.matrixB.rows)
                        tactile?.performHaptic(view, HapticType.TICK)
                        viewModel.setIdentity(false)
                    }
                )
            }

            // Primary Compute Action
            CalqPrimaryButton(
                text = "Compute  ${op.symbol}",
                onClick = triggerCompute,
                testTag = "matrix_compute_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            )

            // Result Section (exact coordinates measured synchronously in the same Column pass)
            uiState.result?.let { result ->
                MatrixResultCard(
                    operation = op,
                    result = result,
                    numberFormat = numberFormat,
                    reducedMotion = reducedMotion,
                    onSendToCalculator = onSendToCalculator,
                    modifier = Modifier.onGloballyPositioned { coords ->
                        val top = coords.positionInParent().y
                        resultTopPx = top
                        resultBottomPx = top + coords.size.height
                    }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MatrixEditorCard(
    title: String,
    state: MatrixEditorState,
    tagPrefix: String,
    reducedMotion: Boolean,
    cellFocusRequesters: List<List<FocusRequester>>,
    hasFollowingSection: Boolean,
    onAdvancePastLastCell: () -> Unit,
    onChangeDimensions: (Int, Int) -> Unit,
    onCellChange: (Int, Int, String) -> Unit,
    onCellFocusChanged: (Int, Int, Boolean) -> Unit,
    onRequestBringIntoView: (BringIntoViewRequester) -> Unit,
    onClear: () -> Unit,
    onIdentity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val resizeDuration = if (reducedMotion) 0 else CalqMotion.enterDurationMs

    Surface(
        shape = CalqShapes.md,
        color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(durationMillis = resizeDuration))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                    Text(
                        text = "${state.rows}×${state.cols}",
                        style = CalqMonoTypography.monoSmall,
                        color = colors.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextButton(
                        onClick = onIdentity,
                        modifier = Modifier.defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = CalqSpacing.touchTarget)
                    ) {
                        Text(
                            text = "I",
                            style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.secondary
                        )
                    }
                    TextButton(
                        onClick = onClear,
                        modifier = Modifier.defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = CalqSpacing.touchTarget)
                    ) {
                        Text(
                            text = "CLR",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary
                        )
                    }
                }
            }

            // Rows & Cols Pickers (supports rectangular 2..4 x 2..4 matrices)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                DimensionPicker(
                    label = "Rows",
                    selected = state.rows,
                    tagPrefix = "${tagPrefix}_rows",
                    reducedMotion = reducedMotion,
                    onSelect = { onChangeDimensions(it, state.cols) }
                )
                DimensionPicker(
                    label = "Cols",
                    selected = state.cols,
                    tagPrefix = "${tagPrefix}_cols",
                    reducedMotion = reducedMotion,
                    onSelect = { onChangeDimensions(state.rows, it) }
                )
            }

            // Matrix Input Grid framed in architectural square brackets [  ]
            MatrixBracketContainer(
                bracketColor = colors.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${tagPrefix}_bracket_grid")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (r in 0 until state.rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 0 until state.cols) {
                                val cellBringIntoView = remember(tagPrefix, r, c) { BringIntoViewRequester() }
                                val isLastCellInMatrix = r == state.rows - 1 && c == state.cols - 1
                                val imeAction = if (!isLastCellInMatrix || hasFollowingSection) {
                                    ImeAction.Next
                                } else {
                                    ImeAction.Done
                                }
                                val nextCellRequester = when {
                                    c + 1 < state.cols -> cellFocusRequesters[r][c + 1]
                                    r + 1 < state.rows -> cellFocusRequesters[r + 1][0]
                                    else -> null
                                }

                                MatrixCellField(
                                    value = state.cells[r][c],
                                    imeAction = imeAction,
                                    focusRequester = cellFocusRequesters[r][c],
                                    bringIntoViewRequester = cellBringIntoView,
                                    onValueChange = { onCellChange(r, c, it) },
                                    onFocusChanged = { focused ->
                                        onCellFocusChanged(r, c, focused)
                                        if (focused) {
                                            onRequestBringIntoView(cellBringIntoView)
                                        }
                                    },
                                    onNextOrDone = {
                                        if (nextCellRequester != null) {
                                            runCatching { nextCellRequester.requestFocus() }
                                        } else {
                                            onAdvancePastLastCell()
                                        }
                                    },
                                    testTag = "${tagPrefix}_cell_${r}_${c}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MatrixCellField(
    value: String,
    imeAction: ImeAction,
    focusRequester: FocusRequester,
    bringIntoViewRequester: BringIntoViewRequester,
    onValueChange: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    onNextOrDone: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    var wasFocused by remember { mutableStateOf(false) }
    var selection by remember { mutableStateOf(TextRange(value.length)) }
    var composition by remember { mutableStateOf<TextRange?>(null) }

    val clampedSelection = TextRange(
        selection.start.coerceIn(0, value.length),
        selection.end.coerceIn(0, value.length)
    )
    val activeComposition = composition?.takeIf { it.start >= 0 && it.end <= value.length }
    val tfv = TextFieldValue(
        text = value,
        selection = clampedSelection,
        composition = activeComposition
    )

    OutlinedTextField(
        value = tfv,
        onValueChange = { next ->
            composition = next.composition
            selection = next.selection
            if (next.text != value) {
                onValueChange(next.text)
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = { onNextOrDone() },
            onDone = { onNextOrDone() }
        ),
        textStyle = CalqMonoTypography.monoLarge.copy(
            textAlign = TextAlign.Center,
            color = colors.onSurface
        ),
        shape = CalqShapes.default,
        colors = calqScreenTextFieldColors(),
        modifier = modifier
            .focusRequester(focusRequester)
            .bringIntoViewRequester(bringIntoViewRequester)
            .onFocusChanged { focusState ->
                if (focusState.isFocused && !wasFocused && value == "0") {
                    selection = TextRange(0, value.length)
                }
                wasFocused = focusState.isFocused
                onFocusChanged(focusState.isFocused)
            }
            .testTag(testTag)
    )
}

/**
 * Natural continuous easing curve for Matrix result auto-scroll:
 * gentle acceleration from rest (no abrupt initial jump) followed by a long, smooth deceleration
 * into the final resting position with zero overshoot or bounce.
 */
internal val MatrixResultScrollEasing: Easing = CubicBezierEasing(0.32f, 0.0f, 0.16f, 1.0f)

/**
 * Computes a calm, distance-adaptive auto-scroll duration for the single continuous Matrix result scroll:
 * - Short shifts (~0.1x–0.3x viewport): ~490–620ms (responsive, not artificially sluggish)
 * - Substantial scrolls (~0.75x–1.6x viewport): ~700–960ms (continuous, calm, natural motion)
 */
internal fun computeResultScrollDurationMs(distancePx: Float, viewportHeightPx: Float): Int {
    val safeViewport = viewportHeightPx.coerceAtLeast(1f)
    val ratio = (abs(distancePx) / safeViewport).coerceIn(0f, 1.6f)
    val normalized = ratio / 1.6f
    return (460 + (normalized * 500f).roundToInt()).coerceIn(460, 960)
}

/**
 * Computes the exact target vertical scroll position (px) to reveal the Matrix Result Card
 * cleanly in one continuous scroll, or returns null when the result card is already fully visible.
 */
internal fun computeMatrixResultTargetScrollPx(
    currentScrollPx: Int,
    maxScrollPx: Int,
    viewportHeightPx: Int,
    resultTopPx: Float,
    resultBottomPx: Float,
    topComfortPx: Float,
    bottomComfortPx: Float
): Int? {
    if (viewportHeightPx <= 0 || maxScrollPx <= 0 || resultBottomPx <= resultTopPx) return null

    val visibleTop = currentScrollPx.toFloat()
    val visibleBottom = (currentScrollPx + viewportHeightPx).toFloat()

    val isFullyVisible = resultTopPx >= visibleTop &&
        resultBottomPx <= (visibleBottom - bottomComfortPx * 0.5f)
    if (isFullyVisible) return null

    val cardHeightPx = resultBottomPx - resultTopPx
    val desiredScroll = if (cardHeightPx + topComfortPx + bottomComfortPx <= viewportHeightPx) {
        val bottomAligned = resultBottomPx + bottomComfortPx - viewportHeightPx
        val topAligned = resultTopPx - topComfortPx
        if (resultBottomPx > visibleBottom - bottomComfortPx * 0.5f) {
            bottomAligned.coerceAtMost(topAligned)
        } else {
            topAligned
        }
    } else {
        resultTopPx - topComfortPx
    }

    val clampedTarget = desiredScroll.roundToInt().coerceIn(0, maxScrollPx)
    return if (abs(clampedTarget - currentScrollPx) <= 2) null else clampedTarget
}

@Composable
private fun DimensionPicker(
    label: String,
    selected: Int,
    tagPrefix: String,
    reducedMotion: Boolean,
    onSelect: (Int) -> Unit
) {
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val duration = if (reducedMotion) 0 else CalqMotion.exitDurationMs

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.width(42.dp)
        )
        (MatrixData.MIN_SIZE..MatrixData.MAX_SIZE).forEach { size ->
            val active = selected == size
            val chipBg by animateColorAsState(
                targetValue = if (active) colors.onSurface else colors.surfaceContainerLow,
                animationSpec = tween(duration),
                label = "dimBg"
            )
            val chipBorder by animateColorAsState(
                targetValue = if (active) colors.onSurface else colors.outlineVariant,
                animationSpec = tween(duration),
                label = "dimBorder"
            )
            val chipFg by animateColorAsState(
                targetValue = if (active) colors.surfaceContainerLowest else colors.onSurface,
                animationSpec = tween(duration),
                label = "dimFg"
            )

            Box(
                modifier = Modifier
                    .size(CalqSpacing.touchTarget)
                    .clip(CalqShapes.default)
                    .clickable(role = Role.RadioButton) {
                        if (!active) {
                            tactile?.performHaptic(view, HapticType.TICK)
                        }
                        onSelect(size)
                    }
                    .testTag("${tagPrefix}_$size"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CalqShapes.default,
                    color = chipBg,
                    border = BorderStroke(CalqSpacing.divider, chipBorder),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = size.toString(),
                            style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.Medium),
                            color = chipFg
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatrixResultCard(
    operation: MatrixOperation,
    result: MatrixResult,
    numberFormat: NumberFormatStyle,
    reducedMotion: Boolean,
    onSendToCalculator: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val clipboard = LocalClipboardManager.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    var copied by remember(result) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500)
            copied = false
        }
    }

    val copyableText: String? = when (result) {
        is MatrixResult.Error -> null
        is MatrixResult.ScalarOutput -> NumberFormatter.formatDouble(result.value, numberFormat)
        is MatrixResult.MatrixOutput -> {
            val m = result.matrix
            (0 until m.rows).joinToString("\n") { r ->
                (0 until m.cols).joinToString("\t") { c ->
                    NumberFormatter.formatDouble(m[r, c], numberFormat)
                }
            }
        }
    }
    val scalarRaw = (result as? MatrixResult.ScalarOutput)
        ?.takeIf { it.value.isFinite() }
        ?.let { com.example.math.MathEngine.formatDisplayNumber(com.example.math.MathEngine.cleanupDouble(it.value)) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
            .testTag("matrix_result_card"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Result · ${operation.symbol}",
                style = MaterialTheme.typography.titleMedium,
                color = if (result is MatrixResult.Error) colors.error else colors.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (scalarRaw != null && onSendToCalculator != null) {
                    TextButton(
                        onClick = {
                            tactile?.performHaptic(view, HapticType.TICK)
                            onSendToCalculator(scalarRaw)
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                            .testTag("matrix_send_to_calc_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Calculate,
                            contentDescription = "Use result in Calculator",
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Use in Calc",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary
                        )
                    }
                }
                if (copyableText != null) {
                    TextButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(copyableText))
                            tactile?.performHaptic(view, HapticType.CONFIRM)
                            copied = true
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                            .testTag("matrix_copy_result_button")
                    ) {
                        AnimatedContent(
                            targetState = copied,
                            transitionSpec = {
                                if (reducedMotion) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    fadeIn(tween(CalqMotion.microDurationMs)) togetherWith
                                        fadeOut(tween(CalqMotion.microDurationMs))
                                }
                            },
                            label = "matrixCopyState"
                        ) { isCopied ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isCopied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy Result",
                                    tint = if (isCopied) colors.tertiary else colors.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isCopied) "Copied" else "Copy",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isCopied) colors.tertiary else colors.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        val dotColor = if (colors.isDark) {
            colors.onSurfaceVariant.copy(alpha = 0.14f)
        } else {
            colors.outline.copy(alpha = 0.22f)
        }

        Surface(
            shape = CalqShapes.md,
            color = if (result is MatrixResult.Error) colors.errorContainer else colors.surfaceContainerLow,
            border = BorderStroke(
                CalqSpacing.divider,
                if (result is MatrixResult.Error) colors.error else colors.gridBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .then(
                        if (result !is MatrixResult.Error) {
                            Modifier.calqDottedSurface(
                                dotColor = dotColor,
                                dotDiameter = 2.dp,
                                spacing = 26.dp,
                                edgePadding = 12.dp
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(16.dp)
            ) {
                when (result) {
                    is MatrixResult.Error -> {
                        Text(
                            text = result.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onErrorContainer,
                            modifier = Modifier.testTag("matrix_error_text")
                        )
                    }

                    is MatrixResult.ScalarOutput -> {
                        Text(
                            text = NumberFormatter.formatDouble(result.value, numberFormat),
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.onSurface,
                            modifier = Modifier.testTag("matrix_scalar_result")
                        )
                    }

                    is MatrixResult.MatrixOutput -> {
                        val m = result.matrix
                        MatrixBracketContainer(
                            bracketColor = colors.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("matrix_output_brackets")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (r in 0 until m.rows) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        for (c in 0 until m.cols) {
                                            Surface(
                                                shape = CalqShapes.default,
                                                color = if (colors.isDark) colors.surfaceContainer else colors.surfaceContainerLowest,
                                                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = NumberFormatter.formatDouble(m[r, c], numberFormat),
                                                    style = CalqMonoTypography.monoLarge,
                                                    color = colors.onSurface,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

