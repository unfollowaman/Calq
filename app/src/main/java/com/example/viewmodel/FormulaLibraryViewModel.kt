package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AngleUnit
import com.example.data.FormulaBookmarkRepository
import com.example.data.FormulaCatalog
import com.example.data.FormulaCategory
import com.example.data.FormulaEntry
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaMathHelpers
import com.example.formula.examples.FormulaWorkedExample
import com.example.formula.examples.WorkedExampleCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormulaLibraryUiState(
    val searchQuery: String = "",
    val selectedCategory: FormulaCategory? = null,
    val showBookmarkedOnly: Boolean = false,
    val bookmarkedIds: Set<String> = emptySet(),
    val categories: List<FormulaCategory> = FormulaCatalog.nonEmptyCategories,
    val filteredFormulas: List<FormulaEntry> = FormulaCatalog.allFormulas,
    val selectedFormula: FormulaEntry? = null,
    val calculatorState: FormulaCalculatorState = FormulaCalculatorState(),
    val isExamplesExpanded: Boolean = false,
    val selectedExampleId: String? = null,
    val lastLoadedExampleId: String? = null
)

class FormulaLibraryViewModel(
    private val bookmarkRepository: FormulaBookmarkRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormulaLibraryUiState())
    val uiState: StateFlow<FormulaLibraryUiState> = _uiState.asStateFlow()

    init {
        bookmarkRepository?.let { repo ->
            viewModelScope.launch {
                repo.bookmarkedFormulaIds.collect { ids ->
                    _uiState.update { state ->
                        val next = state.copy(bookmarkedIds = ids)
                        next.copy(
                            filteredFormulas = FormulaCatalog.filter(
                                query = next.searchQuery,
                                category = next.selectedCategory,
                                bookmarkedOnly = next.showBookmarkedOnly,
                                bookmarkedIds = ids
                            )
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            val next = state.copy(searchQuery = query)
            next.copy(
                filteredFormulas = FormulaCatalog.filter(
                    query = next.searchQuery,
                    category = next.selectedCategory,
                    bookmarkedOnly = next.showBookmarkedOnly,
                    bookmarkedIds = next.bookmarkedIds
                )
            )
        }
    }

    fun selectCategory(category: FormulaCategory?) {
        _uiState.update { state ->
            val next = state.copy(selectedCategory = category)
            next.copy(
                filteredFormulas = FormulaCatalog.filter(
                    query = next.searchQuery,
                    category = next.selectedCategory,
                    bookmarkedOnly = next.showBookmarkedOnly,
                    bookmarkedIds = next.bookmarkedIds
                )
            )
        }
    }

    fun toggleBookmarkedOnly() {
        _uiState.update { state ->
            val next = state.copy(showBookmarkedOnly = !state.showBookmarkedOnly)
            next.copy(
                filteredFormulas = FormulaCatalog.filter(
                    query = next.searchQuery,
                    category = next.selectedCategory,
                    bookmarkedOnly = next.showBookmarkedOnly,
                    bookmarkedIds = next.bookmarkedIds
                )
            )
        }
    }

    fun openFormulaDetail(formula: FormulaEntry) {
        val defaultExId = WorkedExampleCatalog.forFormula(formula.id).firstOrNull()?.id
        _uiState.update {
            it.copy(
                selectedFormula = formula,
                calculatorState = FormulaCalculatorState.forFormula(formula.id),
                isExamplesExpanded = false,
                selectedExampleId = defaultExId,
                lastLoadedExampleId = null
            )
        }
    }

    fun openFormulaById(formulaId: String): Boolean {
        val entry = FormulaCatalog.findById(formulaId) ?: return false
        val defaultExId = WorkedExampleCatalog.forFormula(entry.id).firstOrNull()?.id
        _uiState.update {
            it.copy(
                selectedFormula = entry,
                calculatorState = FormulaCalculatorState.forFormula(entry.id),
                isExamplesExpanded = false,
                selectedExampleId = defaultExId,
                lastLoadedExampleId = null
            )
        }
        return true
    }

    fun closeFormulaDetail() {
        _uiState.update {
            it.copy(
                selectedFormula = null,
                calculatorState = FormulaCalculatorState(),
                isExamplesExpanded = false,
                selectedExampleId = null,
                lastLoadedExampleId = null
            )
        }
    }

    fun toggleBookmark(formulaId: String) {
        if (bookmarkRepository != null) {
            viewModelScope.launch {
                bookmarkRepository.toggleBookmark(formulaId)
            }
        } else {
            _uiState.update { state ->
                val updated = if (formulaId in state.bookmarkedIds) {
                    state.bookmarkedIds - formulaId
                } else {
                    state.bookmarkedIds + formulaId
                }
                state.copy(
                    bookmarkedIds = updated,
                    filteredFormulas = FormulaCatalog.filter(
                        query = state.searchQuery,
                        category = state.selectedCategory,
                        bookmarkedOnly = state.showBookmarkedOnly,
                        bookmarkedIds = updated
                    )
                )
            }
        }
    }

    // ---- Interactive Formula Calculator Actions ----

    fun selectCalculatorMode(modeId: String) {
        _uiState.update { state ->
            state.copy(
                calculatorState = FormulaCalculatorState.switchMode(state.calculatorState, modeId)
            )
        }
    }

    fun selectAngleUnit(angleUnit: AngleUnit) {
        _uiState.update { state ->
            val current = state.calculatorState
            if (current.angleUnit == angleUnit) return@update state
            val updated = current.copy(angleUnit = angleUnit)
            val next = if (current.result is FormulaCalculationResult.Success) {
                updated.copy(result = FormulaCalculatorState.evaluate(updated))
            } else {
                updated.copy(result = null)
            }
            state.copy(calculatorState = next)
        }
    }

    fun onScalarInputChanged(variableId: String, value: String) {
        _uiState.update { state ->
            val current = state.calculatorState
            state.copy(
                calculatorState = current.copy(
                    scalarInputs = current.scalarInputs + (variableId to value),
                    result = null
                )
            )
        }
    }

    fun onInputUnitChanged(variableId: String, unitId: String) {
        _uiState.update { state ->
            val current = state.calculatorState
            val updated = current.copy(inputUnits = current.inputUnits + (variableId to unitId))
            val next = if (current.result is FormulaCalculationResult.Success) {
                updated.copy(result = FormulaCalculatorState.evaluate(updated))
            } else {
                updated.copy(result = null)
            }
            state.copy(calculatorState = next)
        }
    }

    fun onOutputUnitChanged(variableId: String, unitId: String) {
        _uiState.update { state ->
            val current = state.calculatorState
            val updated = current.copy(outputUnits = current.outputUnits + (variableId to unitId))
            val next = if (current.result is FormulaCalculationResult.Success) {
                updated.copy(result = FormulaCalculatorState.evaluate(updated))
            } else {
                updated
            }
            state.copy(calculatorState = next)
        }
    }

    fun onListRowChanged(variableId: String, index: Int, value: String) {
        _uiState.update { state ->
            val current = state.calculatorState
            val rows = current.listInputs[variableId].orEmpty().toMutableList()
            if (index !in rows.indices) return@update state
            rows[index] = value
            state.copy(
                calculatorState = current.copy(
                    listInputs = current.listInputs + (variableId to rows),
                    result = null
                )
            )
        }
    }

    fun addListRow(variableId: String) {
        _uiState.update { state ->
            val current = state.calculatorState
            val rows = current.listInputs[variableId].orEmpty() + ""
            state.copy(
                calculatorState = current.copy(
                    listInputs = current.listInputs + (variableId to rows),
                    result = null
                )
            )
        }
    }

    fun removeListRow(variableId: String, index: Int) {
        _uiState.update { state ->
            val current = state.calculatorState
            val rows = current.listInputs[variableId].orEmpty().toMutableList()
            if (rows.size <= 1 || index !in rows.indices) return@update state
            rows.removeAt(index)
            state.copy(
                calculatorState = current.copy(
                    listInputs = current.listInputs + (variableId to rows),
                    result = null
                )
            )
        }
    }

    /**
     * Parses bulk whitespace/comma/semicolon-separated numbers and replaces the list rows.
     * Returns an error message on invalid input, or null on success.
     */
    fun pasteListBulk(variableId: String, rawText: String): String? {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return "Paste at least one number."
        val tokens = trimmed.split(Regex("[,;\\s]+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return "No valid numbers found."
        for (token in tokens) {
            if (FormulaMathHelpers.parseStrictNumber(token) == null) {
                return "Invalid number: \"$token\"."
            }
        }
        _uiState.update { state ->
            val current = state.calculatorState
            state.copy(
                calculatorState = current.copy(
                    listInputs = current.listInputs + (variableId to tokens),
                    result = null
                )
            )
        }
        return null
    }

    fun onPairedRowChanged(variableId: String, index: Int, xText: String, yText: String) {
        _uiState.update { state ->
            val current = state.calculatorState
            val rows = current.pairedInputs[variableId].orEmpty().toMutableList()
            if (index !in rows.indices) return@update state
            rows[index] = rows[index].copy(xText = xText, yText = yText)
            state.copy(
                calculatorState = current.copy(
                    pairedInputs = current.pairedInputs + (variableId to rows),
                    result = null
                )
            )
        }
    }

    fun addPairedRow(variableId: String) {
        _uiState.update { state ->
            val current = state.calculatorState
            val newId = current.nextRowId
            val rows = current.pairedInputs[variableId].orEmpty() + PairedInputRow(id = newId)
            state.copy(
                calculatorState = current.copy(
                    pairedInputs = current.pairedInputs + (variableId to rows),
                    nextRowId = newId + 1,
                    result = null
                )
            )
        }
    }

    fun removePairedRow(variableId: String, index: Int) {
        _uiState.update { state ->
            val current = state.calculatorState
            val rows = current.pairedInputs[variableId].orEmpty().toMutableList()
            if (rows.size <= 1 || index !in rows.indices) return@update state
            rows.removeAt(index)
            state.copy(
                calculatorState = current.copy(
                    pairedInputs = current.pairedInputs + (variableId to rows),
                    result = null
                )
            )
        }
    }

    /**
     * Parses one `(x, y)` pair per line (comma, semicolon, or whitespace separated) and replaces rows.
     * Returns an error message on invalid input, or null on success.
     */
    fun pastePairedBulk(variableId: String, rawText: String): String? {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return "Paste at least one pair (e.g. 1, 2)."
        val parsed = mutableListOf<Pair<String, String>>()
        for ((idx, line) in lines.withIndex()) {
            val parts = line.split(Regex("[,;\\s]+")).filter { it.isNotBlank() }
            if (parts.size != 2) {
                return "Line ${idx + 1} must contain exactly 2 numbers: \"$line\"."
            }
            if (FormulaMathHelpers.parseStrictNumber(parts[0]) == null ||
                FormulaMathHelpers.parseStrictNumber(parts[1]) == null
            ) {
                return "Invalid number on line ${idx + 1}: \"$line\"."
            }
            parsed.add(parts[0] to parts[1])
        }
        _uiState.update { state ->
            val current = state.calculatorState
            var nextId = current.nextRowId
            val rows = parsed.map { (x, y) -> PairedInputRow(id = nextId++, xText = x, yText = y) }
            state.copy(
                calculatorState = current.copy(
                    pairedInputs = current.pairedInputs + (variableId to rows),
                    nextRowId = nextId,
                    result = null
                )
            )
        }
        return null
    }

    fun calculateFormula() {
        _uiState.update { state ->
            val result = FormulaCalculatorState.evaluate(state.calculatorState)
            state.copy(calculatorState = state.calculatorState.copy(result = result))
        }
    }

    fun clearCalculatorInputs() {
        _uiState.update { state ->
            val activeId = state.selectedFormula?.id ?: state.calculatorState.formulaId
            state.copy(
                calculatorState = FormulaCalculatorState.forFormula(activeId),
                lastLoadedExampleId = null
            )
        }
    }

    // ---- Phase 3: Worked Examples Actions ----

    /** Expands or collapses the Worked Examples section without modifying calculator inputs. */
    fun toggleExamplesExpanded() {
        _uiState.update { it.copy(isExamplesExpanded = !it.isExamplesExpanded) }
    }

    /** Selects which worked example is previewed without modifying calculator inputs. */
    fun selectWorkedExample(exampleId: String) {
        _uiState.update { state ->
            val activeFormulaId = state.selectedFormula?.id ?: return@update state
            val valid = WorkedExampleCatalog.forFormula(activeFormulaId).any { it.id == exampleId }
            if (!valid) return@update state
            state.copy(selectedExampleId = exampleId, isExamplesExpanded = true)
        }
    }

    /**
     * Explicitly loads an executable worked example into the formula calculator state.
     * Never called automatically when browsing or expanding examples.
     */
    fun applyWorkedExampleToCalculator(
        example: FormulaWorkedExample,
        evaluateImmediately: Boolean = true
    ) {
        if (example.isConceptualOnly || example.modeId == null) return
        _uiState.update { state ->
            val activeFormulaId = state.selectedFormula?.id
            if (activeFormulaId != null && activeFormulaId != example.formulaId) return@update state
            state.copy(
                calculatorState = WorkedExampleCatalog.applyToCalculator(
                    example = example,
                    evaluateImmediately = evaluateImmediately
                ),
                selectedExampleId = example.id,
                lastLoadedExampleId = example.id
            )
        }
    }
}
