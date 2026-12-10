package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.math.MatrixData
import com.example.math.MatrixEngine
import com.example.math.MatrixOperation
import com.example.math.MatrixResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MatrixEditorState(
    val rows: Int = 2,
    val cols: Int = 2,
    val cells: List<List<String>> = listOf(
        listOf("2", "1"),
        listOf("5", "3")
    )
) {
    fun resized(newRows: Int, newCols: Int): MatrixEditorState {
        val clampedRows = newRows.coerceIn(MatrixData.MIN_SIZE, MatrixData.MAX_SIZE)
        val clampedCols = newCols.coerceIn(MatrixData.MIN_SIZE, MatrixData.MAX_SIZE)
        val nextCells = List(clampedRows) { r ->
            List(clampedCols) { c ->
                cells.getOrNull(r)?.getOrNull(c) ?: "0"
            }
        }
        return MatrixEditorState(clampedRows, clampedCols, nextCells)
    }

    fun updateCell(row: Int, col: Int, value: String): MatrixEditorState {
        if (row !in 0 until rows || col !in 0 until cols) return this
        val updated = cells.mapIndexed { r, rowList ->
            if (r == row) {
                rowList.mapIndexed { c, cell -> if (c == col) value else cell }
            } else {
                rowList
            }
        }
        return copy(cells = updated)
    }

    fun cleared(): MatrixEditorState = copy(
        cells = List(rows) { List(cols) { "0" } }
    )

    fun asIdentity(): MatrixEditorState {
        val size = rows.coerceIn(MatrixData.MIN_SIZE, MatrixData.MAX_SIZE)
        return MatrixEditorState(
            rows = size,
            cols = size,
            cells = List(size) { r -> List(size) { c -> if (r == c) "1" else "0" } }
        )
    }
}

data class MatrixUiState(
    val matrixA: MatrixEditorState = MatrixEditorState(
        rows = 2,
        cols = 2,
        cells = listOf(listOf("2", "1"), listOf("5", "3"))
    ),
    val matrixB: MatrixEditorState = MatrixEditorState(
        rows = 2,
        cols = 2,
        cells = listOf(listOf("1", "0"), listOf("0", "1"))
    ),
    val scalarText: String = "2",
    val selectedOperation: MatrixOperation = MatrixOperation.ADD,
    val result: MatrixResult? = null,
    val computeEventId: Long = 0L
)

class MatrixViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MatrixUiState())
    val uiState: StateFlow<MatrixUiState> = _uiState.asStateFlow()

    fun selectOperation(operation: MatrixOperation) {
        _uiState.update { it.copy(selectedOperation = operation, result = null) }
    }

    fun setDimensions(isMatrixA: Boolean, rows: Int, cols: Int) {
        _uiState.update { state ->
            if (isMatrixA) {
                state.copy(matrixA = state.matrixA.resized(rows, cols), result = null)
            } else {
                state.copy(matrixB = state.matrixB.resized(rows, cols), result = null)
            }
        }
    }

    fun updateCell(isMatrixA: Boolean, row: Int, col: Int, value: String) {
        _uiState.update { state ->
            if (isMatrixA) {
                state.copy(matrixA = state.matrixA.updateCell(row, col, value), result = null)
            } else {
                state.copy(matrixB = state.matrixB.updateCell(row, col, value), result = null)
            }
        }
    }

    fun onScalarChanged(text: String) {
        _uiState.update { it.copy(scalarText = text, result = null) }
    }

    fun clearMatrix(isMatrixA: Boolean) {
        _uiState.update { state ->
            if (isMatrixA) {
                state.copy(matrixA = state.matrixA.cleared(), result = null)
            } else {
                state.copy(matrixB = state.matrixB.cleared(), result = null)
            }
        }
    }

    fun setIdentity(isMatrixA: Boolean) {
        _uiState.update { state ->
            if (isMatrixA) {
                state.copy(matrixA = state.matrixA.asIdentity(), result = null)
            } else {
                state.copy(matrixB = state.matrixB.asIdentity(), result = null)
            }
        }
    }

    fun swapMatrices() {
        _uiState.update { state ->
            state.copy(
                matrixA = state.matrixB,
                matrixB = state.matrixA,
                result = null
            )
        }
    }

    fun compute() {
        val state = _uiState.value
        val op = state.selectedOperation

        val parsedA = parseMatrix(state.matrixA, "A")
        if (parsedA.second != null) {
            _uiState.update {
                it.copy(
                    result = MatrixResult.Error(parsedA.second!!),
                    computeEventId = it.computeEventId + 1L
                )
            }
            return
        }

        val parsedB = if (op.requiresMatrixB) {
            val res = parseMatrix(state.matrixB, "B")
            if (res.second != null) {
                _uiState.update {
                    it.copy(
                        result = MatrixResult.Error(res.second!!),
                        computeEventId = it.computeEventId + 1L
                    )
                }
                return
            }
            res.first
        } else {
            null
        }

        val parsedScalar = if (op.requiresScalar) {
            val k = state.scalarText.trim().replace('−', '-').toDoubleOrNull()
            if (k == null || !k.isFinite()) {
                _uiState.update {
                    it.copy(
                        result = MatrixResult.Error("Enter a valid numeric scalar value for k."),
                        computeEventId = it.computeEventId + 1L
                    )
                }
                return
            }
            k
        } else {
            null
        }

        val output = MatrixEngine.execute(
            operation = op,
            matrixA = parsedA.first!!,
            matrixB = parsedB,
            scalar = parsedScalar
        )
        _uiState.update {
            it.copy(
                result = output,
                computeEventId = it.computeEventId + 1L
            )
        }
    }

    private fun parseMatrix(editor: MatrixEditorState, label: String): Pair<MatrixData?, String?> {
        val rows = mutableListOf<List<Double>>()
        for (r in 0 until editor.rows) {
            val rowVals = mutableListOf<Double>()
            for (c in 0 until editor.cols) {
                val raw = editor.cells[r][c].trim().replace('−', '-')
                val value = if (raw.isEmpty()) 0.0 else raw.toDoubleOrNull()
                if (value == null || !value.isFinite()) {
                    return null to "Invalid number in Matrix $label at row ${r + 1}, col ${c + 1}."
                }
                rowVals.add(value)
            }
            rows.add(rowVals)
        }
        return MatrixData(editor.rows, editor.cols, rows) to null
    }
}
