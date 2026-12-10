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

data class GraphingUiState(
    val functions: List<PlottedFunction> = emptyList(),
    val inputExpression: String = "",
    val inputError: String? = null,
    val viewport: GraphViewport = GraphViewport(),
    val angleUnit: AngleUnit = AngleUnit.RAD,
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
                    _uiState.update { it.copy(angleUnit = prefs.angleUnit) }
                }
            }
        }
    }

    fun onInputChanged(text: String) {
        _uiState.update { it.copy(inputExpression = text, inputError = null) }
    }

    fun appendSnippet(snippet: String) {
        _uiState.update { it.copy(inputExpression = it.inputExpression + snippet, inputError = null) }
    }

    fun addFunction() {
        val raw = _uiState.value.inputExpression.trim()
        when (val result = GraphEvaluator.compile(raw)) {
            is GraphCompileResult.Success -> {
                val fn = PlottedFunction(
                    expression = result.compiled.sourceExpression,
                    colorArgb = nextColor(),
                    isEnabled = true,
                    compiled = result.compiled,
                    error = null
                )
                _uiState.update {
                    it.copy(
                        functions = it.functions + fn,
                        inputExpression = "",
                        inputError = null,
                        addSuccessEventId = it.addSuccessEventId + 1L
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
            state.copy(
                functions = state.functions.map { fn ->
                    if (fn.id == id) fn.copy(isEnabled = !fn.isEnabled) else fn
                }
            )
        }
    }

    fun removeFunction(id: String) {
        _uiState.update { state ->
            state.copy(functions = state.functions.filterNot { it.id == id })
        }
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
        _uiState.update { it.copy(viewport = GraphViewport()) }
    }

    fun toggleAngleUnit() {
        val nextUnit = if (_uiState.value.angleUnit == AngleUnit.RAD) AngleUnit.DEG else AngleUnit.RAD
        _uiState.update { it.copy(angleUnit = nextUnit) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch {
                repo.setAngleUnit(nextUnit)
            }
        }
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
