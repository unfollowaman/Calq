package com.example.viewmodel

import androidx.lifecycle.SavedStateHandle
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

class UnitConverterViewModel(
    private val savedStateHandle: SavedStateHandle? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(recompute(restoreInitialState()))
    val uiState: StateFlow<UnitConverterUiState> = _uiState.asStateFlow()

    fun selectCategory(category: ConversionCategory) {
        updateAndPersist { state ->
            if (state.selectedCategory == category) return@updateAndPersist state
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
        updateAndPersist { state ->
            recompute(state.copy(sourceUnit = unit))
        }
    }

    fun selectTargetUnit(unit: ConversionUnit) {
        updateAndPersist { state ->
            recompute(state.copy(targetUnit = unit))
        }
    }

    fun swapUnits() {
        updateAndPersist { state ->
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
            updateAndPersist {
                it.copy(
                    inputText = "",
                    outputRaw = "",
                    errorMessage = null
                )
            }
            return
        }
        if (cleaned == "-" || cleaned == "." || cleaned == "-.") {
            updateAndPersist { state ->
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
        updateAndPersist { state ->
            recompute(state.copy(inputText = cleaned))
        }
    }

    fun toggleSign() {
        updateAndPersist { state ->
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
        updateAndPersist { state ->
            recompute(state.copy(inputText = ""))
        }
    }

    fun prefillValue(rawNumeric: String, targetCategory: ConversionCategory? = null) {
        val cleaned = rawNumeric.trim()
            .replace(",", "")
            .replace(" ", "")
            .replace('−', '-')
        val parsed = cleaned.toDoubleOrNull() ?: return
        if (!parsed.isFinite()) return

        updateAndPersist { state ->
            val category = targetCategory ?: state.selectedCategory
            val baseState = if (category != state.selectedCategory) {
                val units = UnitConverterEngine.unitsForCategory(category)
                val (defaultFrom, defaultTo) = UnitConverterEngine.defaultPair(category)
                state.copy(
                    selectedCategory = category,
                    availableUnits = units,
                    sourceUnit = defaultFrom,
                    targetUnit = defaultTo
                )
            } else {
                state
            }
            recompute(baseState.copy(inputText = cleaned))
        }
    }

    private inline fun updateAndPersist(
        crossinline transform: (UnitConverterUiState) -> UnitConverterUiState
    ) {
        var latest: UnitConverterUiState? = null
        _uiState.update { current ->
            val next = transform(current)
            latest = next
            next
        }
        latest?.let(::persistState)
    }

    private fun restoreInitialState(): UnitConverterUiState {
        val handle = savedStateHandle ?: return UnitConverterUiState()
        val categoryName = handle.get<String>(KEY_CATEGORY) ?: return UnitConverterUiState()
        val category = ConversionCategory.entries.firstOrNull { it.name == categoryName }
            ?: ConversionCategory.LENGTH
        val units = UnitConverterEngine.unitsForCategory(category)
        val (defaultFrom, defaultTo) = UnitConverterEngine.defaultPair(category)
        val sourceId = handle.get<String>(KEY_SOURCE_UNIT_ID)
        val targetId = handle.get<String>(KEY_TARGET_UNIT_ID)
        val sourceUnit = units.firstOrNull { it.id == sourceId } ?: defaultFrom
        val targetUnit = units.firstOrNull { it.id == targetId } ?: defaultTo
        val inputText = handle.get<String>(KEY_INPUT_TEXT) ?: "1"
        return UnitConverterUiState(
            selectedCategory = category,
            availableUnits = units,
            sourceUnit = sourceUnit,
            targetUnit = targetUnit,
            inputText = inputText
        )
    }

    private fun persistState(state: UnitConverterUiState) {
        val handle = savedStateHandle ?: return
        handle[KEY_CATEGORY] = state.selectedCategory.name
        handle[KEY_SOURCE_UNIT_ID] = state.sourceUnit.id
        handle[KEY_TARGET_UNIT_ID] = state.targetUnit.id
        handle[KEY_INPUT_TEXT] = state.inputText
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

    companion object {
        private const val KEY_CATEGORY = "uc_category"
        private const val KEY_SOURCE_UNIT_ID = "uc_source_unit_id"
        private const val KEY_TARGET_UNIT_ID = "uc_target_unit_id"
        private const val KEY_INPUT_TEXT = "uc_input_text"
    }
}
