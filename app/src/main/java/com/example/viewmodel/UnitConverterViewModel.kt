package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.math.ConversionCategory
import com.example.math.ConversionResult
import com.example.math.ConversionUnit
import com.example.math.UnitConverterEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class UnitConverterUiState(
    val selectedCategory: ConversionCategory = ConversionCategory.LENGTH,
    val availableUnits: List<ConversionUnit> = UnitConverterEngine.unitsForCategory(ConversionCategory.LENGTH),
    val sourceUnit: ConversionUnit = UnitConverterEngine.defaultPair(ConversionCategory.LENGTH).first,
    val targetUnit: ConversionUnit = UnitConverterEngine.defaultPair(ConversionCategory.LENGTH).second,
    val inputText: String = "1",
    val outputRaw: String = "",
    val errorMessage: String? = null,
    val errorEventId: Long = 0L
)

class UnitConverterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(recompute(UnitConverterUiState()))
    val uiState: StateFlow<UnitConverterUiState> = _uiState.asStateFlow()

    fun selectCategory(category: ConversionCategory) {
        _uiState.update { state ->
            if (state.selectedCategory == category) return@update state
            val units = UnitConverterEngine.unitsForCategory(category)
            val (defaultFrom, defaultTo) = UnitConverterEngine.defaultPair(category)
            recompute(
                state.copy(
                    selectedCategory = category,
                    availableUnits = units,
                    sourceUnit = defaultFrom,
                    targetUnit = defaultTo
                )
            )
        }
    }

    fun selectSourceUnit(unit: ConversionUnit) {
        _uiState.update { state ->
            recompute(state.copy(sourceUnit = unit))
        }
    }

    fun selectTargetUnit(unit: ConversionUnit) {
        _uiState.update { state ->
            recompute(state.copy(targetUnit = unit))
        }
    }

    fun swapUnits() {
        _uiState.update { state ->
            recompute(
                state.copy(
                    sourceUnit = state.targetUnit,
                    targetUnit = state.sourceUnit
                )
            )
        }
    }

    fun onInputChanged(newText: String) {
        val cleaned = newText.trim().replace('−', '-')
        if (cleaned.isEmpty()) {
            _uiState.update {
                it.copy(
                    inputText = "",
                    outputRaw = "",
                    errorMessage = null
                )
            }
            return
        }
        if (cleaned == "-" || cleaned == "." || cleaned == "-.") {
            _uiState.update { state ->
                val negErr = if (cleaned.startsWith("-") && state.selectedCategory != ConversionCategory.TEMPERATURE) {
                    "${state.selectedCategory.displayName} cannot be negative"
                } else {
                    null
                }
                val nextErrorEventId = if (negErr != null && negErr != state.errorMessage) {
                    state.errorEventId + 1L
                } else {
                    state.errorEventId
                }
                state.copy(
                    inputText = cleaned,
                    outputRaw = "",
                    errorMessage = negErr,
                    errorEventId = nextErrorEventId
                )
            }
            return
        }
        _uiState.update { state ->
            recompute(state.copy(inputText = cleaned))
        }
    }

    fun toggleSign() {
        _uiState.update { state ->
            val current = state.inputText
            val next = when {
                current.isEmpty() -> "-"
                current.startsWith("-") -> current.removePrefix("-")
                else -> "-$current"
            }
            if (next.isEmpty() || next == "-" || next == "." || next == "-.") {
                val negErr = if (next.startsWith("-") && state.selectedCategory != ConversionCategory.TEMPERATURE) {
                    "${state.selectedCategory.displayName} cannot be negative"
                } else {
                    null
                }
                val nextErrorEventId = if (negErr != null && negErr != state.errorMessage) {
                    state.errorEventId + 1L
                } else {
                    state.errorEventId
                }
                state.copy(
                    inputText = next,
                    outputRaw = "",
                    errorMessage = negErr,
                    errorEventId = nextErrorEventId
                )
            } else {
                recompute(state.copy(inputText = next))
            }
        }
    }

    fun clearInput() {
        _uiState.update { state ->
            recompute(state.copy(inputText = ""))
        }
    }

    private fun recompute(state: UnitConverterUiState): UnitConverterUiState {
        return when (val result = UnitConverterEngine.convertInput(state.inputText, state.sourceUnit, state.targetUnit)) {
            is ConversionResult.Empty -> state.copy(
                outputRaw = "",
                errorMessage = null
            )
            is ConversionResult.Success -> state.copy(
                outputRaw = result.rawCanonical,
                errorMessage = null
            )
            is ConversionResult.Error -> {
                val nextErrorEventId = if (result.message != state.errorMessage) {
                    state.errorEventId + 1L
                } else {
                    state.errorEventId
                }
                state.copy(
                    outputRaw = "",
                    errorMessage = result.message,
                    errorEventId = nextErrorEventId
                )
            }
        }
    }
}
