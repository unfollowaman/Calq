package com.example.viewmodel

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
    private val preferencesRepository: PreferencesRepository? = null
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

    private val _uiState = MutableStateFlow(
        GraphingUiState(
            functions = listOf(
                createPlottedFunction("sin(x)"),
                createPlottedFunction("0.2x^2 - 2")
            )
        )
    )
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
    }

    fun resetViewport() {
        _uiState.update { it.copy(viewport = GraphViewport(), tracePoint = null) }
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
}
