package com.example.viewmodel

import androidx.lifecycle.SavedStateHandle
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

class MatrixViewModel(
    private val savedStateHandle: SavedStateHandle? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreInitialState())
    val uiState: StateFlow<MatrixUiState> = _uiState.asStateFlow()

    fun selectOperation(operation: MatrixOperation) {
        updateAndPersist { it.copy(selectedOperation = operation, result = null) }
    }

    fun setDimensions(isMatrixA: Boolean, rows: Int, cols: Int) {
        updateAndPersist { state ->
            if (isMatrixA) {
                state.copy(matrixA = state.matrixA.resized(rows, cols), result = null)
            } else {
                state.copy(matrixB = state.matrixB.resized(rows, cols), result = null)
            }
        }
    }

    fun updateCell(isMatrixA: Boolean, row: Int, col: Int, value: String) {
        updateAndPersist { state ->
            if (isMatrixA) {
                state.copy(matrixA = state.matrixA.updateCell(row, col, value), result = null)
            } else {
                state.copy(matrixB = state.matrixB.updateCell(row, col, value), result = null)
            }
        }
    }

    fun onScalarChanged(text: String) {
        updateAndPersist { it.copy(scalarText = text, result = null) }
    }

    fun clearMatrix(isMatrixA: Boolean) {
        updateAndPersist { state ->
            if (isMatrixA) {
                state.copy(matrixA = state.matrixA.cleared(), result = null)
            } else {
                state.copy(matrixB = state.matrixB.cleared(), result = null)
            }
        }
    }

    fun setIdentity(isMatrixA: Boolean) {
        updateAndPersist { state ->
            if (isMatrixA) {
                state.copy(matrixA = state.matrixA.asIdentity(), result = null)
            } else {
                state.copy(matrixB = state.matrixB.asIdentity(), result = null)
            }
        }
    }

    fun swapMatrices() {
        updateAndPersist { state ->
            state.copy(
                matrixA = state.matrixB,
                matrixB = state.matrixA,
                result = null
            )
        }
    }

    fun compute() {
        val state = _uiState.value
        val output = evaluateState(state)
        updateAndPersist {
            it.copy(
                result = output,
                computeEventId = it.computeEventId + 1L
            )
        }
    }

    private fun evaluateState(state: MatrixUiState): MatrixResult {
        val op = state.selectedOperation

        val parsedA = parseMatrix(state.matrixA, "A")
        if (parsedA.second != null) {
            return MatrixResult.Error(parsedA.second!!)
        }

        val parsedB = if (op.requiresMatrixB) {
            val res = parseMatrix(state.matrixB, "B")
            if (res.second != null) {
                return MatrixResult.Error(res.second!!)
            }
            res.first
        } else {
            null
        }

        val parsedScalar = if (op.requiresScalar) {
            val k = state.scalarText.trim().replace('−', '-').toDoubleOrNull()
            if (k == null || !k.isFinite()) {
                return MatrixResult.Error("Enter a valid numeric scalar value for k.")
            }
            k
        } else {
            null
        }

        return MatrixEngine.execute(
            operation = op,
            matrixA = parsedA.first!!,
            matrixB = parsedB,
            scalar = parsedScalar
        )
    }

    private inline fun updateAndPersist(
        crossinline transform: (MatrixUiState) -> MatrixUiState
    ) {
        var latest: MatrixUiState? = null
        _uiState.update { current ->
            val next = transform(current)
            latest = next
            next
        }
        latest?.let(::persistState)
    }

    private fun restoreInitialState(): MatrixUiState {
        val handle = savedStateHandle ?: return MatrixUiState()
        if (!handle.contains(KEY_OP)) return MatrixUiState()

        val opName = handle.get<String>(KEY_OP)
        val op = MatrixOperation.entries.firstOrNull { it.name == opName } ?: MatrixOperation.ADD
        val scalarText = handle.get<String>(KEY_SCALAR) ?: "2"
        val defaultState = MatrixUiState()
        val matrixA = restoreMatrixEditor(handle, KEY_A_ROWS, KEY_A_COLS, KEY_A_CELLS, defaultState.matrixA)
        val matrixB = restoreMatrixEditor(handle, KEY_B_ROWS, KEY_B_COLS, KEY_B_CELLS, defaultState.matrixB)
        val base = MatrixUiState(
            matrixA = matrixA,
            matrixB = matrixB,
            scalarText = scalarText,
            selectedOperation = op
        )
        val hadResult = handle.get<Boolean>(KEY_HAS_RESULT) == true
        return if (hadResult) base.copy(result = evaluateState(base)) else base
    }

    private fun restoreMatrixEditor(
        handle: SavedStateHandle,
        rowsKey: String,
        colsKey: String,
        cellsKey: String,
        fallback: MatrixEditorState
    ): MatrixEditorState {
        val rows = (handle.get<Int>(rowsKey) ?: return fallback)
            .coerceIn(MatrixData.MIN_SIZE, MatrixData.MAX_SIZE)
        val cols = (handle.get<Int>(colsKey) ?: return fallback)
            .coerceIn(MatrixData.MIN_SIZE, MatrixData.MAX_SIZE)
        val flat = handle.get<ArrayList<String>>(cellsKey) ?: return fallback
        val cells = List(rows) { r ->
            List(cols) { c ->
                flat.getOrNull(r * cols + c) ?: "0"
            }
        }
        return MatrixEditorState(rows = rows, cols = cols, cells = cells)
    }

    private fun persistState(state: MatrixUiState) {
        val handle = savedStateHandle ?: return
        handle[KEY_OP] = state.selectedOperation.name
        handle[KEY_SCALAR] = state.scalarText
        handle[KEY_A_ROWS] = state.matrixA.rows
        handle[KEY_A_COLS] = state.matrixA.cols
        handle[KEY_A_CELLS] = ArrayList(state.matrixA.cells.flatten())
        handle[KEY_B_ROWS] = state.matrixB.rows
        handle[KEY_B_COLS] = state.matrixB.cols
        handle[KEY_B_CELLS] = ArrayList(state.matrixB.cells.flatten())
        handle[KEY_HAS_RESULT] = state.result != null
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

    companion object {
        private const val KEY_OP = "mx_op"
        private const val KEY_SCALAR = "mx_scalar"
        private const val KEY_A_ROWS = "mx_a_rows"
        private const val KEY_A_COLS = "mx_a_cols"
        private const val KEY_A_CELLS = "mx_a_cells"
        private const val KEY_B_ROWS = "mx_b_rows"
        private const val KEY_B_COLS = "mx_b_cols"
        private const val KEY_B_CELLS = "mx_b_cells"
        private const val KEY_HAS_RESULT = "mx_has_result"
    }
}
