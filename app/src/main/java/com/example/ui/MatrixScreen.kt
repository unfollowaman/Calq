package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.math.MatrixData
import com.example.math.MatrixOperation
import com.example.math.MatrixResult
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.ui.components.CalqChip
import com.example.ui.components.CalqOutlinedButton
import com.example.ui.components.CalqPrimaryButton
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqScreenTextFieldColors
import com.example.viewmodel.MatrixEditorState
import com.example.viewmodel.MatrixViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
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
    val op = uiState.selectedOperation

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
            .testTag("matrix_screen")
    ) {
        CalqSectionTopBar(
            title = "Matrix",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = CalqSpacing.pageMargin, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Square Preset Row (2x2, 3x3, 4x4) matching Stitch header controls
            item {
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
            item {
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
                                onClick = { viewModel.selectOperation(item) },
                                testTag = "matrix_op_${item.name}"
                            )
                        }
                    }
                }
            }

            item {
                HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
            }

            // Matrix A Editor Card
            item {
                MatrixEditorCard(
                    title = "Matrix A",
                    state = uiState.matrixA,
                    tagPrefix = "matrix_a",
                    onChangeDimensions = { r, c -> viewModel.setDimensions(true, r, c) },
                    onCellChange = { r, c, v -> viewModel.updateCell(true, r, c, v) },
                    onClear = { viewModel.clearMatrix(true) },
                    onIdentity = { viewModel.setIdentity(true) }
                )
            }

            // Scalar k Editor Card
            if (op.requiresScalar) {
                item {
                    Surface(
                        shape = CalqShapes.md,
                        color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
                        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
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
                                    .testTag("matrix_scalar_input")
                            )
                        }
                    }
                }
            }

            // Swap & Matrix B Card
            if (op.requiresMatrixB) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CalqOutlinedButton(
                            text = "Swap A ↔ B",
                            icon = Icons.Default.SwapVert,
                            onClick = { viewModel.swapMatrices() },
                            borderColor = colors.outlineVariant,
                            testTag = "matrix_swap_button"
                        )
                    }
                }

                item {
                    MatrixEditorCard(
                        title = "Matrix B",
                        state = uiState.matrixB,
                        tagPrefix = "matrix_b",
                        onChangeDimensions = { r, c -> viewModel.setDimensions(false, r, c) },
                        onCellChange = { r, c, v -> viewModel.updateCell(false, r, c, v) },
                        onClear = { viewModel.clearMatrix(false) },
                        onIdentity = { viewModel.setIdentity(false) }
                    )
                }
            }

            // Primary Compute Action
            item {
                CalqPrimaryButton(
                    text = "Compute  ${op.symbol}",
                    onClick = { viewModel.compute() },
                    testTag = "matrix_compute_button",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                )
            }

            // Result Section
            uiState.result?.let { result ->
                item {
                    MatrixResultCard(
                        operation = op,
                        result = result,
                        numberFormat = numberFormat
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MatrixEditorCard(
    title: String,
    state: MatrixEditorState,
    tagPrefix: String,
    onChangeDimensions: (Int, Int) -> Unit,
    onCellChange: (Int, Int, String) -> Unit,
    onClear: () -> Unit,
    onIdentity: () -> Unit
) {
    val colors = LocalCalqColors.current

    Surface(
        shape = CalqShapes.md,
        color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
                    onSelect = { onChangeDimensions(it, state.cols) }
                )
                DimensionPicker(
                    label = "Cols",
                    selected = state.cols,
                    tagPrefix = "${tagPrefix}_cols",
                    onSelect = { onChangeDimensions(state.rows, it) }
                )
            }

            // Matrix Input Grid (KeyboardType.Text supports negative signs across keyboards)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0 until state.rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0 until state.cols) {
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
                                    .testTag("${tagPrefix}_cell_${r}_${c}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DimensionPicker(
    label: String,
    selected: Int,
    tagPrefix: String,
    onSelect: (Int) -> Unit
) {
    val colors = LocalCalqColors.current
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
            Box(
                modifier = Modifier
                    .size(CalqSpacing.touchTarget)
                    .clip(CalqShapes.default)
                    .clickable(role = Role.RadioButton) { onSelect(size) }
                    .testTag("${tagPrefix}_$size"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CalqShapes.default,
                    color = if (active) colors.onSurface else colors.surfaceContainerLow,
                    border = BorderStroke(
                        CalqSpacing.divider,
                        if (active) colors.onSurface else colors.outlineVariant
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = size.toString(),
                            style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.Medium),
                            color = if (active) colors.surfaceContainerLowest else colors.onSurface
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
    numberFormat: NumberFormatStyle
) {
    val colors = LocalCalqColors.current
    val clipboard = LocalClipboardManager.current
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
        modifier = Modifier
            .fillMaxWidth()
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
                        copied = true
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                        .testTag("matrix_copy_result_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Copy Result",
                        tint = if (copied) colors.tertiary else colors.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copied) "Copied" else "Copy",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (copied) colors.tertiary else colors.onSurface
                    )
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
