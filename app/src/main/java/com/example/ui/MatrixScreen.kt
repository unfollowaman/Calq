package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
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
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqScreenTextFieldColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.MatrixEditorState
import com.example.viewmodel.MatrixViewModel
import kotlinx.coroutines.delay

private sealed interface FocusedMatrixField {
    data class Cell(val isMatrixA: Boolean, val row: Int, val col: Int) : FocusedMatrixField
    data object Scalar : FocusedMatrixField
}

private const val KEY_RESULT_CARD = "matrix_result_card"

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun MatrixScreen(
    viewModel: MatrixViewModel,
    numberFormat: NumberFormatStyle,
    onOpenMenu: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val reducedMotion = rememberReducedMotion()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val op = uiState.selectedOperation

    var focusedField by remember { mutableStateOf<FocusedMatrixField?>(null) }
    var swapCount by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else swapCount * 180f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "matrixSwapRotation"
    )

    // Event-gated smooth result reveal & haptic feedback (does not re-fire on rotation or recomposition)
    var lastHandledComputeEventId by rememberSaveable { mutableLongStateOf(uiState.computeEventId) }
    LaunchedEffect(uiState.computeEventId) {
        val currentResult = uiState.result
        if (uiState.computeEventId > lastHandledComputeEventId && currentResult != null) {
            lastHandledComputeEventId = uiState.computeEventId
            val haptic = if (currentResult is MatrixResult.Error) HapticType.REJECT else HapticType.CONFIRM
            tactile?.performHaptic(view, haptic)

            // Wait for the newly emitted result card to be measured in LazyColumn
            withFrameNanos { }
            withFrameNanos { }
            val layoutInfo = listState.layoutInfo
            val bottomComfortPx = with(density) { 20.dp.toPx() }
            val resultIndex = (layoutInfo.totalItemsCount - 2).coerceAtLeast(0)
            val visibleResult = layoutInfo.visibleItemsInfo.firstOrNull { it.key == KEY_RESULT_CARD }
            val isFullyVisible = visibleResult != null &&
                visibleResult.offset >= 0 &&
                (visibleResult.offset + visibleResult.size) <= (layoutInfo.viewportEndOffset - bottomComfortPx / 2f)

            if (!isFullyVisible && layoutInfo.totalItemsCount >= 2) {
                if (reducedMotion) {
                    listState.scrollToItem(resultIndex)
                } else {
                    val viewportHeightPx = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset)
                        .coerceAtLeast(1)
                        .toFloat()
                    if (visibleResult != null) {
                        val deltaPx = (visibleResult.offset + visibleResult.size + bottomComfortPx) -
                            layoutInfo.viewportEndOffset
                        if (deltaPx > 1f) {
                            val durationMs = computeResultScrollDurationMs(deltaPx, viewportHeightPx)
                            listState.animateScrollBy(
                                value = deltaPx,
                                animationSpec = tween(
                                    durationMillis = durationMs,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        }
                    } else {
                        // Result card is below the current viewport: glide smoothly down then align cleanly
                        val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                        val remainingItems = (resultIndex - lastVisibleIndex).coerceAtLeast(1)
                        val avgItemSizePx = layoutInfo.visibleItemsInfo
                            .map { it.size }
                            .average()
                            .takeIf { !it.isNaN() && it > 0.0 }
                            ?.toFloat()
                            ?: (viewportHeightPx * 0.45f)
                        val estimatedDeltaPx = (remainingItems * avgItemSizePx + viewportHeightPx * 0.35f)
                            .coerceAtLeast(viewportHeightPx * 0.4f)
                        val durationMs = computeResultScrollDurationMs(estimatedDeltaPx, viewportHeightPx)

                        listState.animateScrollBy(
                            value = estimatedDeltaPx,
                            animationSpec = tween(
                                durationMillis = durationMs,
                                easing = FastOutSlowInEasing
                            )
                        )

                        // Final precision alignment if the tall result card's bottom still sits below viewport
                        withFrameNanos { }
                        val updatedLayout = listState.layoutInfo
                        val updatedResult = updatedLayout.visibleItemsInfo.firstOrNull { it.key == KEY_RESULT_CARD }
                        if (updatedResult != null) {
                            val residualPx = (updatedResult.offset + updatedResult.size + bottomComfortPx) -
                                updatedLayout.viewportEndOffset
                            if (residualPx > 2f) {
                                listState.animateScrollBy(
                                    value = residualPx,
                                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                                )
                            }
                        } else {
                            listState.scrollToItem(resultIndex)
                        }
                    }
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
            .imePadding()
            .testTag("matrix_screen")
    ) {
        CalqSectionTopBar(
            title = "Matrix",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .testTag("matrix_scroll_list"),
            contentPadding = PaddingValues(
                start = CalqSpacing.pageMargin,
                end = CalqSpacing.pageMargin,
                top = 14.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Square Preset Row (2x2, 3x3, 4x4) matching Stitch header controls
            item(key = "quick_size") {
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
            }

            // Stitch Operation Chips (FlowRow)
            item(key = "operation_selector") {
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
            }

            item(key = "top_divider") {
                HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
            }

            // Matrix A Editor Card
            item(key = "matrix_a") {
                MatrixEditorCard(
                    title = "Matrix A",
                    state = uiState.matrixA,
                    tagPrefix = "matrix_a",
                    reducedMotion = reducedMotion,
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
                    onClear = {
                        tactile?.performHaptic(view, HapticType.TICK)
                        viewModel.clearMatrix(true)
                    },
                    onIdentity = {
                        clearFocusIfInvalidForDimensions(true, uiState.matrixA.rows, uiState.matrixA.rows)
                        tactile?.performHaptic(view, HapticType.TICK)
                        viewModel.setIdentity(true)
                    },
                    modifier = Modifier.animateItem()
                )
            }

            // Scalar k Editor Card
            if (op.requiresScalar) {
                item(key = "scalar_card") {
                    Surface(
                        shape = CalqShapes.md,
                        color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
                        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                    ) {
                        val scalarBringIntoView = remember { BringIntoViewRequester() }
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
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                textStyle = CalqMonoTypography.monoLarge.copy(
                                    color = colors.onSurface,
                                    textAlign = TextAlign.Center
                                ),
                                shape = CalqShapes.default,
                                colors = calqScreenTextFieldColors(),
                                modifier = Modifier
                                    .weight(1f)
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
                                            focusedField = FocusedMatrixField.Scalar
                                            coroutineScope.launch {
                                                delay(120)
                                                scalarBringIntoView.bringIntoView()
                                            }
                                        } else if (focusedField == FocusedMatrixField.Scalar) {
                                            focusedField = null
                                        }
                                    }
                                    .testTag("matrix_scalar_input")
                            )
                        }
                    }
                }
            }

            // Swap & Matrix B Card
            if (op.requiresMatrixB) {
                item(key = "swap_btn") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(),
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
                }

                item(key = "matrix_b") {
                    MatrixEditorCard(
                        title = "Matrix B",
                        state = uiState.matrixB,
                        tagPrefix = "matrix_b",
                        reducedMotion = reducedMotion,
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
                        onClear = {
                            tactile?.performHaptic(view, HapticType.TICK)
                            viewModel.clearMatrix(false)
                        },
                        onIdentity = {
                            clearFocusIfInvalidForDimensions(false, uiState.matrixB.rows, uiState.matrixB.rows)
                            tactile?.performHaptic(view, HapticType.TICK)
                            viewModel.setIdentity(false)
                        },
                        modifier = Modifier.animateItem()
                    )
                }
            }

            // Primary Compute Action
            item(key = "compute_btn") {
                CalqPrimaryButton(
                    text = "Compute  ${op.symbol}",
                    onClick = {
                        focusManager.clearFocus()
                        focusedField = null
                        viewModel.compute()
                    },
                    testTag = "matrix_compute_button",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .animateItem()
                )
            }

            // Result Section
            uiState.result?.let { result ->
                item(key = KEY_RESULT_CARD) {
                    MatrixResultCard(
                        operation = op,
                        result = result,
                        numberFormat = numberFormat,
                        reducedMotion = reducedMotion,
                        modifier = Modifier.animateItem()
                    )
                }
            }

            item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(12.dp)) }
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
    onChangeDimensions: (Int, Int) -> Unit,
    onCellChange: (Int, Int, String) -> Unit,
    onCellFocusChanged: (Int, Int, Boolean) -> Unit,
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

            // Matrix Input Grid (KeyboardType.Text supports negative signs across keyboards)
            val cellScope = rememberCoroutineScope()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0 until state.rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0 until state.cols) {
                            val cellBringIntoView = remember(tagPrefix, r, c) { BringIntoViewRequester() }
                            OutlinedTextField(
                                value = state.cells[r][c],
                                onValueChange = { onCellChange(r, c, it) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                textStyle = CalqMonoTypography.monoLarge.copy(
                                    textAlign = TextAlign.Center,
                                    color = colors.onSurface
                                ),
                                shape = CalqShapes.default,
                                colors = calqScreenTextFieldColors(),
                                modifier = Modifier
                                    .weight(1f)
                                    .bringIntoViewRequester(cellBringIntoView)
                                    .onFocusChanged { focusState ->
                                        onCellFocusChanged(r, c, focusState.isFocused)
                                        if (focusState.isFocused) {
                                            cellScope.launch {
                                                delay(120)
                                                cellBringIntoView.bringIntoView()
                                            }
                                        }
                                    }
                                    .testTag("${tagPrefix}_cell_${r}_${c}")
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Computes a calm, distance-adaptive auto-scroll duration in the 450–600ms range
 * so revealing the Matrix Result Card feels deliberate and readable without jumping or lagging.
 */
internal fun computeResultScrollDurationMs(distancePx: Float, viewportHeightPx: Float): Int {
    val safeViewport = viewportHeightPx.coerceAtLeast(1f)
    val normalized = (distancePx / safeViewport).coerceIn(0f, 1.5f) / 1.5f
    return (450 + (normalized * 150f).toInt()).coerceIn(450, 600)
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

        Surface(
            shape = CalqShapes.md,
            color = if (result is MatrixResult.Error) colors.errorContainer else colors.surfaceContainerLow,
            border = BorderStroke(
                CalqSpacing.divider,
                if (result is MatrixResult.Error) colors.error else colors.gridBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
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

