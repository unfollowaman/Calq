package com.example.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.PreferencesRepository
import com.example.math.AngleUnit
import com.example.math.CompiledGraphFunction
import com.example.math.GraphCompileResult
import com.example.math.GraphEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs

data class PlottedFunction(
    val id: String = UUID.randomUUID().toString(),
    val expression: String,
    val colorArgb: Long,
    val isEnabled: Boolean = true,
    val compiled: CompiledGraphFunction? = null,
    val error: String? = null
)

data class GraphViewport(
    val centerX: Double = 0.0,
    val centerY: Double = 0.0,
    /** Horizontal span from left edge to right edge in mathematical units. */
    val xSpan: Double = 20.0
)

data class GraphTracePoint(
    val functionId: String,
    val expression: String,
    val colorArgb: Long,
    val x: Double,
    val y: Double
)

data class GraphingUiState(
    val functions: List<PlottedFunction> = emptyList(),
    val inputExpression: String = "",
    val inputSelectionStart: Int = 0,
    val inputSelectionEnd: Int = 0,
    val editingFunctionId: String? = null,
    val inputError: String? = null,
    val viewport: GraphViewport = GraphViewport(),
    val angleUnit: AngleUnit = AngleUnit.RAD,
    val tracePoint: GraphTracePoint? = null,
    val addSuccessEventId: Long = 0L,
    val errorEventId: Long = 0L
)

class GraphingViewModel(
    private val preferencesRepository: PreferencesRepository? = null,
    private val savedStateHandle: SavedStateHandle? = null
) : ViewModel() {

    private val palette = listOf(
        0xFFF43F50, // Stitch Signature Red
        0xFF007A63, // Stitch Tertiary Teal
        0xFF2B59C3, // Stitch Secondary Cobalt
        0xFFD95B30, // Terracotta Rust
        0xFF6C5CE7, // Studio Indigo
        0xFF00897B  // Deep Teal
    )
    private var colorCursor = 0

    private val _uiState = MutableStateFlow(restoreInitialState())
    val uiState: StateFlow<GraphingUiState> = _uiState.asStateFlow()

    init {
        preferencesRepository?.let { repo ->
            viewModelScope.launch {
                repo.userPreferences.collect { prefs ->
                    _uiState.update { state ->
                        val refreshedTrace = refreshTraceForAngleUnit(state.tracePoint, state.functions, prefs.angleUnit)
                        state.copy(angleUnit = prefs.angleUnit, tracePoint = refreshedTrace)
                    }
                }
            }
        }
    }

    fun onInputChanged(
        text: String,
        selectionStart: Int = text.length,
        selectionEnd: Int = text.length
    ) {
        val clampedStart = selectionStart.coerceIn(0, text.length)
        val clampedEnd = selectionEnd.coerceIn(clampedStart, text.length)
        _uiState.update {
            it.copy(
                inputExpression = text,
                inputSelectionStart = clampedStart,
                inputSelectionEnd = clampedEnd,
                inputError = null
            )
        }
        persistInputState(_uiState.value)
    }

    fun insertSnippet(snippet: String) {
        _uiState.update { state ->
            val current = state.inputExpression
            val start = state.inputSelectionStart.coerceIn(0, current.length)
            val end = state.inputSelectionEnd.coerceIn(start, current.length)
            val nextText = current.substring(0, start) + snippet + current.substring(end)
            val nextCursor = start + snippet.length
            state.copy(
                inputExpression = nextText,
                inputSelectionStart = nextCursor,
                inputSelectionEnd = nextCursor,
                inputError = null
            )
        }
        persistInputState(_uiState.value)
    }

    fun appendSnippet(snippet: String) {
        insertSnippet(snippet)
    }

    fun startEditingFunction(id: String) {
        _uiState.update { state ->
            val target = state.functions.firstOrNull { it.id == id } ?: return@update state
            val len = target.expression.length
            state.copy(
                inputExpression = target.expression,
                inputSelectionStart = len,
                inputSelectionEnd = len,
                editingFunctionId = target.id,
                inputError = null
            )
        }
        persistInputState(_uiState.value)
    }

    fun cancelEditingOrClearInput() {
        _uiState.update {
            it.copy(
                inputExpression = "",
                inputSelectionStart = 0,
                inputSelectionEnd = 0,
                editingFunctionId = null,
                inputError = null
            )
        }
        persistInputState(_uiState.value)
    }

    fun addFunction() {
        val stateSnapshot = _uiState.value
        val raw = stateSnapshot.inputExpression.trim()
        when (val result = GraphEvaluator.compile(raw)) {
            is GraphCompileResult.Success -> {
                val editId = stateSnapshot.editingFunctionId
                val hasEditTarget = editId != null && stateSnapshot.functions.any { it.id == editId }
                val updatedFunctions = if (hasEditTarget) {
                    stateSnapshot.functions.map { existing ->
                        if (existing.id == editId) {
                            existing.copy(
                                expression = result.compiled.sourceExpression,
                                isEnabled = true,
                                compiled = result.compiled,
                                error = null
                            )
                        } else {
                            existing
                        }
                    }
                } else {
                    val fn = PlottedFunction(
                        expression = result.compiled.sourceExpression,
                        colorArgb = nextColor(),
                        isEnabled = true,
                        compiled = result.compiled,
                        error = null
                    )
                    stateSnapshot.functions + fn
                }

                _uiState.update { state ->
                    val updatedTrace = refreshTraceForAngleUnit(state.tracePoint, updatedFunctions, state.angleUnit)
                    state.copy(
                        functions = updatedFunctions,
                        inputExpression = "",
                        inputSelectionStart = 0,
                        inputSelectionEnd = 0,
                        editingFunctionId = null,
                        inputError = null,
                        tracePoint = updatedTrace,
                        addSuccessEventId = state.addSuccessEventId + 1L
                    )
                }
                val latest = _uiState.value
                persistFunctionsState(latest.functions)
                persistInputState(latest)
            }
            is GraphCompileResult.Error -> {
                _uiState.update {
                    it.copy(
                        inputError = result.message,
                        errorEventId = it.errorEventId + 1L
                    )
                }
            }
        }
    }

    fun prepareExpressionFromCalculator(rawExprOrValue: String) {
        val normalized = rawExprOrValue.trim()
            .replace(",", "")
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace("π", "pi")
            .replace("√(", "sqrt(")
        if (normalized.isEmpty()) return

        when (val result = GraphEvaluator.compile(normalized)) {
            is GraphCompileResult.Success -> {
                val compiledExpr = result.compiled.sourceExpression
                val currentFunctions = _uiState.value.functions
                val existing = currentFunctions.firstOrNull {
                    it.expression.equals(compiledExpr, ignoreCase = true)
                }
                val updatedFunctions = if (existing != null) {
                    currentFunctions.map { fn ->
                        if (fn.id == existing.id) {
                            fn.copy(isEnabled = true, compiled = result.compiled, error = null)
                        } else {
                            fn
                        }
                    }
                } else {
                    currentFunctions + PlottedFunction(
                        expression = compiledExpr,
                        colorArgb = nextColor(),
                        isEnabled = true,
                        compiled = result.compiled,
                        error = null
                    )
                }
                _uiState.update { state ->
                    val updatedTrace = refreshTraceForAngleUnit(state.tracePoint, updatedFunctions, state.angleUnit)
                    state.copy(
                        functions = updatedFunctions,
                        inputExpression = "",
                        inputSelectionStart = 0,
                        inputSelectionEnd = 0,
                        editingFunctionId = null,
                        inputError = null,
                        tracePoint = updatedTrace,
                        addSuccessEventId = state.addSuccessEventId + 1L
                    )
                }
                val latest = _uiState.value
                persistFunctionsState(latest.functions)
                persistInputState(latest)
            }
            is GraphCompileResult.Error -> {
                _uiState.update { state ->
                    state.copy(
                        inputExpression = normalized,
                        inputSelectionStart = normalized.length,
                        inputSelectionEnd = normalized.length,
                        editingFunctionId = null,
                        inputError = null
                    )
                }
                persistInputState(_uiState.value)
            }
        }
    }

    fun toggleFunctionEnabled(id: String) {
        _uiState.update { state ->
            val updated = state.functions.map { fn ->
                if (fn.id == id) fn.copy(isEnabled = !fn.isEnabled) else fn
            }
            val nextTrace = state.tracePoint?.takeIf { trace ->
                updated.any { it.id == trace.functionId && it.isEnabled }
            }
            state.copy(functions = updated, tracePoint = nextTrace)
        }
        persistFunctionsState(_uiState.value.functions)
    }

    fun removeFunction(id: String) {
        _uiState.update { state ->
            val clearedEdit = state.editingFunctionId == id
            state.copy(
                functions = state.functions.filterNot { it.id == id },
                editingFunctionId = if (clearedEdit) null else state.editingFunctionId,
                inputExpression = if (clearedEdit) "" else state.inputExpression,
                inputSelectionStart = if (clearedEdit) 0 else state.inputSelectionStart,
                inputSelectionEnd = if (clearedEdit) 0 else state.inputSelectionEnd,
                tracePoint = state.tracePoint?.takeIf { it.functionId != id }
            )
        }
        val latest = _uiState.value
        persistFunctionsState(latest.functions)
        persistInputState(latest)
    }

    fun traceAt(worldX: Double, worldY: Double, unitsPerPx: Double, maxSnapPx: Float = 96f) {
        if (!worldX.isFinite() || !worldY.isFinite() || !unitsPerPx.isFinite() || unitsPerPx <= 0.0) return
        _uiState.update { state ->
            var bestPoint: GraphTracePoint? = null
            var bestDistPx = Double.POSITIVE_INFINITY

            for (fn in state.functions) {
                if (!fn.isEnabled) continue
                val compiled = fn.compiled ?: continue
                val evaluatedY = compiled.evaluateAt(worldX, state.angleUnit)
                if (!evaluatedY.isFinite()) continue
                val distPx = abs(evaluatedY - worldY) / unitsPerPx
                if (distPx <= maxSnapPx && distPx < bestDistPx) {
                    bestDistPx = distPx
                    bestPoint = GraphTracePoint(
                        functionId = fn.id,
                        expression = fn.expression,
                        colorArgb = fn.colorArgb,
                        x = if (abs(worldX) < 1e-9) 0.0 else worldX,
                        y = if (abs(evaluatedY) < 1e-9) 0.0 else evaluatedY
                    )
                }
            }
            state.copy(tracePoint = bestPoint)
        }
    }

    fun clearTrace() {
        _uiState.update { it.copy(tracePoint = null) }
    }

    fun zoom(factor: Double) {
        _uiState.update { state ->
            val newSpan = (state.viewport.xSpan * factor).coerceIn(0.2, 2000.0)
            state.copy(viewport = state.viewport.copy(xSpan = newSpan))
        }
        persistViewportState(_uiState.value.viewport)
    }

    /**
     * Zooms the viewport by [factor] while keeping the mathematical coordinate
     * ([anchorWorldX], [anchorWorldY]) stationary under the gesture centroid.
     */
    fun zoomAt(factor: Double, anchorWorldX: Double, anchorWorldY: Double) {
        if (!factor.isFinite() || factor <= 0.0) return
        _uiState.update { state ->
            val oldSpan = state.viewport.xSpan
            val newSpan = (oldSpan * factor).coerceIn(0.2, 2000.0)
            val ratio = newSpan / oldSpan
            val newCenterX = (anchorWorldX + (state.viewport.centerX - anchorWorldX) * ratio)
                .coerceIn(-10_000.0, 10_000.0)
            val newCenterY = (anchorWorldY + (state.viewport.centerY - anchorWorldY) * ratio)
                .coerceIn(-10_000.0, 10_000.0)
            state.copy(
                viewport = GraphViewport(
                    centerX = newCenterX,
                    centerY = newCenterY,
                    xSpan = newSpan
                )
            )
        }
        persistViewportState(_uiState.value.viewport)
    }

    fun pan(deltaXUnits: Double, deltaYUnits: Double) {
        _uiState.update { state ->
            state.copy(
                viewport = state.viewport.copy(
                    centerX = (state.viewport.centerX - deltaXUnits).coerceIn(-10_000.0, 10_000.0),
                    centerY = (state.viewport.centerY + deltaYUnits).coerceIn(-10_000.0, 10_000.0)
                )
            )
        }
        persistViewportState(_uiState.value.viewport)
    }

    fun resetViewport() {
        _uiState.update { it.copy(viewport = GraphViewport(), tracePoint = null) }
        persistViewportState(_uiState.value.viewport)
    }

    fun toggleAngleUnit() {
        val nextUnit = if (_uiState.value.angleUnit == AngleUnit.RAD) AngleUnit.DEG else AngleUnit.RAD
        _uiState.update { state ->
            val refreshedTrace = refreshTraceForAngleUnit(state.tracePoint, state.functions, nextUnit)
            state.copy(angleUnit = nextUnit, tracePoint = refreshedTrace)
        }
        preferencesRepository?.let { repo ->
            viewModelScope.launch {
                repo.setAngleUnit(nextUnit)
            }
        }
    }

    private fun restoreInitialState(): GraphingUiState {
        val handle = savedStateHandle
        if (handle == null || !handle.contains(KEY_EXPRS)) {
            return GraphingUiState(
                functions = listOf(
                    createPlottedFunction("sin(x)"),
                    createPlottedFunction("0.2x^2 - 2")
                )
            )
        }

        val exprs = handle.get<ArrayList<String>>(KEY_EXPRS).orEmpty()
        val ids = handle.get<ArrayList<String>>(KEY_IDS).orEmpty()
        val colors = handle.get<LongArray>(KEY_COLORS)
        val enabled = handle.get<BooleanArray>(KEY_ENABLED)
        colorCursor = (handle.get<Int>(KEY_COLOR_CURSOR) ?: exprs.size).coerceAtLeast(0)

        val restoredFunctions = exprs.mapIndexed { idx, expr ->
            val id = ids.getOrNull(idx)?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            val color = colors?.getOrNull(idx) ?: palette[idx % palette.size]
            val isEnabled = enabled?.getOrNull(idx) ?: true
            when (val compileResult = GraphEvaluator.compile(expr)) {
                is GraphCompileResult.Success -> PlottedFunction(
                    id = id,
                    expression = compileResult.compiled.sourceExpression,
                    colorArgb = color,
                    isEnabled = isEnabled,
                    compiled = compileResult.compiled
                )
                is GraphCompileResult.Error -> PlottedFunction(
                    id = id,
                    expression = expr,
                    colorArgb = color,
                    isEnabled = false,
                    error = compileResult.message
                )
            }
        }

        val inputExpression = handle.get<String>(KEY_INPUT_EXPR) ?: ""
        val selStart = (handle.get<Int>(KEY_INPUT_SEL_START) ?: inputExpression.length)
            .coerceIn(0, inputExpression.length)
        val selEnd = (handle.get<Int>(KEY_INPUT_SEL_END) ?: selStart)
            .coerceIn(selStart, inputExpression.length)
        val editingId = handle.get<String>(KEY_EDITING_ID)
        val centerX = (handle.get<Double>(KEY_CENTER_X) ?: 0.0).let { if (it.isFinite()) it else 0.0 }
        val centerY = (handle.get<Double>(KEY_CENTER_Y) ?: 0.0).let { if (it.isFinite()) it else 0.0 }
        val xSpan = (handle.get<Double>(KEY_X_SPAN) ?: 20.0).let {
            if (it.isFinite()) it.coerceIn(0.2, 2000.0) else 20.0
        }

        return GraphingUiState(
            functions = restoredFunctions,
            inputExpression = inputExpression,
            inputSelectionStart = selStart,
            inputSelectionEnd = selEnd,
            editingFunctionId = editingId,
            viewport = GraphViewport(centerX = centerX, centerY = centerY, xSpan = xSpan)
        )
    }

    private fun persistFunctionsState(functions: List<PlottedFunction>) {
        val handle = savedStateHandle ?: return
        handle[KEY_IDS] = ArrayList(functions.map { it.id })
        handle[KEY_EXPRS] = ArrayList(functions.map { it.expression })
        handle[KEY_COLORS] = LongArray(functions.size) { functions[it].colorArgb }
        handle[KEY_ENABLED] = BooleanArray(functions.size) { functions[it].isEnabled }
        handle[KEY_COLOR_CURSOR] = colorCursor
    }

    private fun persistInputState(state: GraphingUiState) {
        val handle = savedStateHandle ?: return
        handle[KEY_INPUT_EXPR] = state.inputExpression
        handle[KEY_INPUT_SEL_START] = state.inputSelectionStart
        handle[KEY_INPUT_SEL_END] = state.inputSelectionEnd
        handle[KEY_EDITING_ID] = state.editingFunctionId
    }

    private fun persistViewportState(viewport: GraphViewport) {
        val handle = savedStateHandle ?: return
        handle[KEY_CENTER_X] = viewport.centerX
        handle[KEY_CENTER_Y] = viewport.centerY
        handle[KEY_X_SPAN] = viewport.xSpan
    }

    private fun refreshTraceForAngleUnit(
        current: GraphTracePoint?,
        functions: List<PlottedFunction>,
        angleUnit: AngleUnit
    ): GraphTracePoint? {
        val trace = current ?: return null
        val fn = functions.firstOrNull { it.id == trace.functionId && it.isEnabled } ?: return null
        val compiled = fn.compiled ?: return null
        val y = compiled.evaluateAt(trace.x, angleUnit)
        if (!y.isFinite()) return null
        return trace.copy(
            expression = fn.expression,
            colorArgb = fn.colorArgb,
            y = if (abs(y) < 1e-9) 0.0 else y
        )
    }

    private fun createPlottedFunction(expr: String): PlottedFunction {
        return when (val result = GraphEvaluator.compile(expr)) {
            is GraphCompileResult.Success -> PlottedFunction(
                expression = result.compiled.sourceExpression,
                colorArgb = nextColor(),
                isEnabled = true,
                compiled = result.compiled
            )
            is GraphCompileResult.Error -> PlottedFunction(
                expression = expr,
                colorArgb = nextColor(),
                isEnabled = false,
                error = result.message
            )
        }
    }

    private fun nextColor(): Long {
        val color = palette[colorCursor % palette.size]
        colorCursor++
        return color
    }

    companion object {
        private const val KEY_IDS = "gr_ids"
        private const val KEY_EXPRS = "gr_exprs"
        private const val KEY_COLORS = "gr_colors"
        private const val KEY_ENABLED = "gr_enabled"
        private const val KEY_COLOR_CURSOR = "gr_color_cursor"
        private const val KEY_INPUT_EXPR = "gr_input_expr"
        private const val KEY_INPUT_SEL_START = "gr_input_sel_start"
        private const val KEY_INPUT_SEL_END = "gr_input_sel_end"
        private const val KEY_EDITING_ID = "gr_editing_id"
        private const val KEY_CENTER_X = "gr_center_x"
        private const val KEY_CENTER_Y = "gr_center_y"
        private const val KEY_X_SPAN = "gr_x_span"
    }
}
