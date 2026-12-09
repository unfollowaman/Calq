package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.math.MatrixData
import com.example.math.MatrixOperation
import com.example.math.MatrixResult
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.viewmodel.MatrixEditorState
import com.example.viewmodel.MatrixViewModel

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.chassisBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("matrix_screen")
    ) {
        CalqSectionTopBar(
            title = "Matrix",
            subtitle = "2×2 to 4×4 Linear Algebra",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack
        )

        HorizontalDivider(color = colors.chassisBorder)

        // Operation selector bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MatrixOperation.entries.forEach { item ->
                val selected = op == item
                Surface(
                    onClick = { viewModel.selectOperation(item) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) colors.keyNumBg else colors.screenBg,
                    border = BorderStroke(
                        1.dp,
                        if (selected) colors.keyNumBg else colors.chassisBorder
                    ),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("matrix_op_${item.name}")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.symbol,
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) colors.keyNumText else colors.screenText
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Matrix A editor
            item {
                MatrixEditorCard(
                    title = "MATRIX A",
                    state = uiState.matrixA,
                    tagPrefix = "matrix_a",
                    onChangeDimensions = { r, c -> viewModel.setDimensions(true, r, c) },
                    onCellChange = { r, c, v -> viewModel.updateCell(true, r, c, v) },
                    onClear = { viewModel.clearMatrix(true) },
                    onIdentity = { viewModel.setIdentity(true) }
                )
            }

            // Scalar k editor when SCALAR_MULTIPLY is selected
            if (op.requiresScalar) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.screenBg,
                        border = BorderStroke(1.dp, colors.chassisBorder),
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
                                text = "SCALAR k",
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = colors.keyOpBg
                            )
                            OutlinedTextField(
                                value = uiState.scalarText,
                                onValueChange = { viewModel.onScalarChanged(it) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                textStyle = LocalTextStyle.current.copy(
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = colors.screenText
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.keyOpBg,
                                    unfocusedBorderColor = colors.screenSubtext.copy(alpha = 0.5f),
                                    cursorColor = colors.keyNumBg
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("matrix_scalar_input")
                            )
                        }
                    }
                }
            }

            // Swap & Matrix B editor when binary operation is selected
            if (op.requiresMatrixB) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.swapMatrices() },
                            border = BorderStroke(1.dp, colors.keyOpBg),
                            modifier = Modifier.testTag("matrix_swap_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = "Swap Matrix A and B",
                                tint = colors.keyOpBg
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SWAP A ↔ B",
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = colors.keyOpBg
                            )
                        }
                    }
                }

                item {
                    MatrixEditorCard(
                        title = "MATRIX B",
                        state = uiState.matrixB,
                        tagPrefix = "matrix_b",
                        onChangeDimensions = { r, c -> viewModel.setDimensions(false, r, c) },
                        onCellChange = { r, c, v -> viewModel.updateCell(false, r, c, v) },
                        onClear = { viewModel.clearMatrix(false) },
                        onIdentity = { viewModel.setIdentity(false) }
                    )
                }
            }

            // Compute button
            item {
                Button(
                    onClick = { viewModel.compute() },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.keyOpBg,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("matrix_compute_button")
                ) {
                    Text(
                        text = "COMPUTE  ${op.symbol}",
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Result card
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
        shape = RoundedCornerShape(18.dp),
        color = colors.screenBg,
        border = BorderStroke(1.dp, colors.chassisBorder),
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
                Text(
                    text = "$title  (${state.rows}×${state.cols})",
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp,
                    color = colors.keyOpBg
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = onIdentity,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("I", fontFamily = ChakraPetchFontFamily, fontWeight = FontWeight.Bold, color = colors.keyOpBg)
                    }
                    TextButton(
                        onClick = onClear,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("CLR", fontFamily = ChakraPetchFontFamily, fontWeight = FontWeight.Bold, color = colors.keyNumBg)
                    }
                }
            }

            // Row / Column dimension pickers (2..4)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DimensionPicker(
                    label = "Rows",
                    selected = state.rows,
                    onSelect = { onChangeDimensions(it, state.cols) },
                    modifier = Modifier.weight(1f)
                )
                DimensionPicker(
                    label = "Cols",
                    selected = state.cols,
                    onSelect = { onChangeDimensions(state.rows, it) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Matrix input grid
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until state.rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0 until state.cols) {
                            OutlinedTextField(
                                value = state.cells[r][c],
                                onValueChange = { onCellChange(r, c, it) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                textStyle = LocalTextStyle.current.copy(
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center,
                                    color = colors.screenText
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.keyNumBg,
                                    unfocusedBorderColor = colors.screenSubtext.copy(alpha = 0.4f),
                                    cursorColor = colors.keyNumBg
                                ),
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
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "$label:",
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            color = colors.screenSubtext
        )
        (MatrixData.MIN_SIZE..MatrixData.MAX_SIZE).forEach { size ->
            val active = selected == size
            Surface(
                onClick = { onSelect(size) },
                shape = RoundedCornerShape(8.dp),
                color = if (active) colors.keyOpBg else Color.Transparent,
                border = BorderStroke(
                    1.dp,
                    if (active) colors.keyOpBg else colors.screenSubtext.copy(alpha = 0.4f)
                ),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = size.toString(),
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (active) Color.White else colors.screenText
                    )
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

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.screenBg,
        border = BorderStroke(
            1.5.dp,
            if (result is MatrixResult.Error) colors.keyNumBg else colors.keyOpBg
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("matrix_result_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "RESULT • ${operation.symbol}",
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                color = if (result is MatrixResult.Error) colors.keyNumBg else colors.keyOpBg
            )

            when (result) {
                is MatrixResult.Error -> {
                    Text(
                        text = result.message,
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = colors.keyNumBg,
                        modifier = Modifier.testTag("matrix_error_text")
                    )
                }

                is MatrixResult.ScalarOutput -> {
                    Text(
                        text = NumberFormatter.formatDouble(result.value, numberFormat),
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = colors.screenText,
                        modifier = Modifier.testTag("matrix_scalar_result")
                    )
                }

                is MatrixResult.MatrixOutput -> {
                    val m = result.matrix
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (r in 0 until m.rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (c in 0 until m.cols) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.chassisBg.copy(alpha = if (colors.isDark) 0.14f else 0.12f),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = NumberFormatter.formatDouble(m[r, c], numberFormat),
                                            fontFamily = ChakraPetchFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = colors.screenText,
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
