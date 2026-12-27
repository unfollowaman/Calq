package com.example.viewmodel

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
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
import com.example.formula.search.FormulaSearchEngine
import com.example.formula.search.SearchSuggestion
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
    val searchCorrection: SearchSuggestion? = null,
    val searchSuggestions: List<SearchSuggestion> = emptyList(),
    val matchedTokensByFormulaId: Map<String, Set<String>> = emptyMap(),
    val hasMatchesOutsideCategory: Boolean = false,
    val selectedFormula: FormulaEntry? = null,
    val calculatorState: FormulaCalculatorState = FormulaCalculatorState(),
    val isExamplesExpanded: Boolean = false,
    val selectedExampleId: String? = null,
    val lastLoadedExampleId: String? = null
)

class FormulaLibraryViewModel(
    private val bookmarkRepository: FormulaBookmarkRepository? = null,
    private val savedStateHandle: SavedStateHandle? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreInitialState())
    val uiState: StateFlow<FormulaLibraryUiState> = _uiState.asStateFlow()

    var savedListScrollIndex: Int = (savedStateHandle?.get<Int>(KEY_LIST_SCROLL_INDEX) ?: 0).coerceAtLeast(0)
        private set
    var savedListScrollOffset: Int = (savedStateHandle?.get<Int>(KEY_LIST_SCROLL_OFFSET) ?: 0).coerceAtLeast(0)
        private set

    fun saveListScrollPosition(index: Int, offset: Int) {
        val safeIndex = index.coerceAtLeast(0)
        val safeOffset = offset.coerceAtLeast(0)
        if (savedListScrollIndex == safeIndex && savedListScrollOffset == safeOffset) return
        savedListScrollIndex = safeIndex
        savedListScrollOffset = safeOffset
        savedStateHandle?.let { handle ->
            handle[KEY_LIST_SCROLL_INDEX] = safeIndex
            handle[KEY_LIST_SCROLL_OFFSET] = safeOffset
        }
    }

    init {
        bookmarkRepository?.let { repo ->
            viewModelScope.launch {
                repo.bookmarkedFormulaIds.collect { ids ->
                    _uiState.update { state ->
                        applySearch(state.copy(bookmarkedIds = ids))
                    }
                }
            }
        }
    }

    private fun applySearch(state: FormulaLibraryUiState): FormulaLibraryUiState {
        val result = FormulaSearchEngine.search(
            query = state.searchQuery,
            category = state.selectedCategory,
            bookmarkedOnly = state.showBookmarkedOnly,
            bookmarkedIds = state.bookmarkedIds
        )
        val matchedMap = if (result.isEmptyQuery) {
            emptyMap()
        } else {
            result.hits.associate { it.entry.id to it.matchedTokens }
        }
        return state.copy(
            filteredFormulas = result.entries,
            searchCorrection = result.correctionSuggestion,
            searchSuggestions = result.suggestions,
            matchedTokensByFormulaId = matchedMap,
            hasMatchesOutsideCategory = result.hasMatchesOutsideCategory
        )
    }

    fun onSearchQueryChanged(query: String) {
        val changed = _uiState.value.searchQuery != query
        _uiState.update { state ->
            applySearch(state.copy(searchQuery = query))
        }
        if (changed) saveListScrollPosition(0, 0)
        persistFilterState(_uiState.value)
    }

    fun applySearchSuggestion(suggestionText: String) {
        onSearchQueryChanged(suggestionText)
    }

    fun clearSearch() {
        onSearchQueryChanged("")
    }

    fun selectCategory(category: FormulaCategory?) {
        val changed = _uiState.value.selectedCategory != category
        _uiState.update { state ->
            applySearch(state.copy(selectedCategory = category))
        }
        if (changed) saveListScrollPosition(0, 0)
        persistFilterState(_uiState.value)
    }

    fun toggleBookmarkedOnly() {
        _uiState.update { state ->
            applySearch(state.copy(showBookmarkedOnly = !state.showBookmarkedOnly))
        }
        saveListScrollPosition(0, 0)
        persistFilterState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
                applySearch(state.copy(bookmarkedIds = updated))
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value)
        return null
    }

    fun calculateFormula() {
        _uiState.update { state ->
            val result = FormulaCalculatorState.evaluate(state.calculatorState)
            state.copy(calculatorState = state.calculatorState.copy(result = result))
        }
        persistDetailState(_uiState.value, hasResult = _uiState.value.calculatorState.result != null)
    }

    fun clearCalculatorInputs() {
        _uiState.update { state ->
            val activeId = state.selectedFormula?.id ?: state.calculatorState.formulaId
            state.copy(
                calculatorState = FormulaCalculatorState.forFormula(activeId),
                lastLoadedExampleId = null
            )
        }
        persistDetailState(_uiState.value)
    }

    // ---- Phase 3: Worked Examples Actions ----

    /** Expands or collapses the Worked Examples section without modifying calculator inputs. */
    fun toggleExamplesExpanded() {
        _uiState.update { it.copy(isExamplesExpanded = !it.isExamplesExpanded) }
        persistDetailState(_uiState.value)
    }

    /** Selects which worked example is previewed without modifying calculator inputs. */
    fun selectWorkedExample(exampleId: String) {
        _uiState.update { state ->
            val activeFormulaId = state.selectedFormula?.id ?: return@update state
            val valid = WorkedExampleCatalog.forFormula(activeFormulaId).any { it.id == exampleId }
            if (!valid) return@update state
            state.copy(selectedExampleId = exampleId, isExamplesExpanded = true)
        }
        persistDetailState(_uiState.value)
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
        persistDetailState(_uiState.value, hasResult = _uiState.value.calculatorState.result != null)
    }

    private fun restoreInitialState(): FormulaLibraryUiState {
        val handle = savedStateHandle ?: return FormulaLibraryUiState()
        val query = handle.get<String>(KEY_SEARCH_QUERY) ?: ""
        val categoryId = handle.get<String>(KEY_SELECTED_CATEGORY)
        val category = categoryId?.let { FormulaCategory.fromId(it) }
        val bookmarkedOnly = handle.get<Boolean>(KEY_BOOKMARKED_ONLY) == true

        val selectedId = handle.get<String>(KEY_SELECTED_FORMULA_ID)
        val selectedFormula = selectedId?.let { FormulaCatalog.findById(it) }

        var calcState = FormulaCalculatorState()
        var isExamplesExpanded = false
        var selectedExampleId: String? = null
        var lastLoadedExampleId: String? = null

        if (selectedFormula != null) {
            var restoredCalc = FormulaCalculatorState.forFormula(selectedFormula.id)
            val savedModeId = handle.get<String>(KEY_CALC_MODE_ID)
            if (savedModeId != null && savedModeId != restoredCalc.activeModeId) {
                restoredCalc = FormulaCalculatorState.switchMode(restoredCalc, savedModeId)
            }
            val savedAngleName = handle.get<String>(KEY_CALC_ANGLE_UNIT)
            val restoredAngle = AngleUnit.entries.firstOrNull { it.name == savedAngleName } ?: restoredCalc.angleUnit
            val scalarBundle = handle.get<Bundle>(KEY_CALC_SCALARS)
            val restoredScalars = if (scalarBundle != null) {
                restoredCalc.scalarInputs.toMutableMap().apply {
                    for (k in scalarBundle.keySet()) {
                        scalarBundle.getString(k)?.let { put(k, it) }
                    }
                }
            } else {
                restoredCalc.scalarInputs
            }
            val listBundle = handle.get<Bundle>(KEY_CALC_LISTS)
            val restoredLists = if (listBundle != null) {
                restoredCalc.listInputs.toMutableMap().apply {
                    for (k in listBundle.keySet()) {
                        listBundle.getStringArrayList(k)?.let { put(k, it.toList()) }
                    }
                }
            } else {
                restoredCalc.listInputs
            }
            val pairedBundle = handle.get<Bundle>(KEY_CALC_PAIRED)
            var nextRowId = restoredCalc.nextRowId
            val restoredPaired = if (pairedBundle != null) {
                restoredCalc.pairedInputs.toMutableMap().apply {
                    for (varId in restoredCalc.pairedInputs.keys) {
                        val xs = pairedBundle.getStringArrayList("${varId}_x") ?: continue
                        val ys = pairedBundle.getStringArrayList("${varId}_y") ?: continue
                        val count = maxOf(xs.size, ys.size)
                        val rows = List(count) { idx ->
                            PairedInputRow(
                                id = nextRowId++,
                                xText = xs.getOrNull(idx).orEmpty(),
                                yText = ys.getOrNull(idx).orEmpty()
                            )
                        }
                        put(varId, rows)
                    }
                }
            } else {
                restoredCalc.pairedInputs
            }
            val inUnitsBundle = handle.get<Bundle>(KEY_CALC_IN_UNITS)
            val restoredInUnits = if (inUnitsBundle != null) {
                restoredCalc.inputUnits.toMutableMap().apply {
                    for (k in inUnitsBundle.keySet()) {
                        inUnitsBundle.getString(k)?.let { put(k, it) }
                    }
                }
            } else {
                restoredCalc.inputUnits
            }
            val outUnitsBundle = handle.get<Bundle>(KEY_CALC_OUT_UNITS)
            val restoredOutUnits = if (outUnitsBundle != null) {
                restoredCalc.outputUnits.toMutableMap().apply {
                    for (k in outUnitsBundle.keySet()) {
                        outUnitsBundle.getString(k)?.let { put(k, it) }
                    }
                }
            } else {
                restoredCalc.outputUnits
            }

            restoredCalc = restoredCalc.copy(
                angleUnit = restoredAngle,
                scalarInputs = restoredScalars,
                listInputs = restoredLists,
                pairedInputs = restoredPaired,
                inputUnits = restoredInUnits,
                outputUnits = restoredOutUnits,
                nextRowId = nextRowId
            )
            if (handle.get<Boolean>(KEY_CALC_HAS_RESULT) == true) {
                restoredCalc = restoredCalc.copy(result = FormulaCalculatorState.evaluate(restoredCalc))
            }

            calcState = restoredCalc
            isExamplesExpanded = handle.get<Boolean>(KEY_EXAMPLES_EXPANDED) == true
            selectedExampleId = handle.get<String>(KEY_SELECTED_EXAMPLE_ID)
                ?: WorkedExampleCatalog.forFormula(selectedFormula.id).firstOrNull()?.id
            lastLoadedExampleId = handle.get<String>(KEY_LAST_LOADED_EXAMPLE_ID)
        }

        return applySearch(
            FormulaLibraryUiState(
                searchQuery = query,
                selectedCategory = category,
                showBookmarkedOnly = bookmarkedOnly,
                selectedFormula = selectedFormula,
                calculatorState = calcState,
                isExamplesExpanded = isExamplesExpanded,
                selectedExampleId = selectedExampleId,
                lastLoadedExampleId = lastLoadedExampleId
            )
        )
    }

    private fun persistFilterState(state: FormulaLibraryUiState) {
        val handle = savedStateHandle ?: return
        handle[KEY_SEARCH_QUERY] = state.searchQuery
        handle[KEY_SELECTED_CATEGORY] = state.selectedCategory?.id
        handle[KEY_BOOKMARKED_ONLY] = state.showBookmarkedOnly
    }

    private fun persistDetailState(
        state: FormulaLibraryUiState,
        hasResult: Boolean = state.calculatorState.result != null
    ) {
        val handle = savedStateHandle ?: return
        val selected = state.selectedFormula
        if (selected == null) {
            handle[KEY_SELECTED_FORMULA_ID] = null
            handle.remove<String>(KEY_CALC_MODE_ID)
            handle.remove<String>(KEY_CALC_ANGLE_UNIT)
            handle.remove<Bundle>(KEY_CALC_SCALARS)
            handle.remove<Bundle>(KEY_CALC_LISTS)
            handle.remove<Bundle>(KEY_CALC_PAIRED)
            handle.remove<Bundle>(KEY_CALC_IN_UNITS)
            handle.remove<Bundle>(KEY_CALC_OUT_UNITS)
            handle.remove<Boolean>(KEY_CALC_HAS_RESULT)
            handle.remove<Boolean>(KEY_EXAMPLES_EXPANDED)
            handle.remove<String>(KEY_SELECTED_EXAMPLE_ID)
            handle.remove<String>(KEY_LAST_LOADED_EXAMPLE_ID)
            return
        }

        val calc = state.calculatorState
        handle[KEY_SELECTED_FORMULA_ID] = selected.id
        handle[KEY_CALC_MODE_ID] = calc.activeModeId
        handle[KEY_CALC_ANGLE_UNIT] = calc.angleUnit.name
        handle[KEY_CALC_SCALARS] = Bundle().apply {
            calc.scalarInputs.forEach { (k, v) -> putString(k, v) }
        }
        handle[KEY_CALC_LISTS] = Bundle().apply {
            calc.listInputs.forEach { (k, v) -> putStringArrayList(k, ArrayList(v)) }
        }
        handle[KEY_CALC_PAIRED] = Bundle().apply {
            calc.pairedInputs.forEach { (k, rows) ->
                putStringArrayList("${k}_x", ArrayList(rows.map { it.xText }))
                putStringArrayList("${k}_y", ArrayList(rows.map { it.yText }))
            }
        }
        handle[KEY_CALC_IN_UNITS] = Bundle().apply {
            calc.inputUnits.forEach { (k, v) -> putString(k, v) }
        }
        handle[KEY_CALC_OUT_UNITS] = Bundle().apply {
            calc.outputUnits.forEach { (k, v) -> putString(k, v) }
        }
        handle[KEY_CALC_HAS_RESULT] = hasResult
        handle[KEY_EXAMPLES_EXPANDED] = state.isExamplesExpanded
        handle[KEY_SELECTED_EXAMPLE_ID] = state.selectedExampleId
        handle[KEY_LAST_LOADED_EXAMPLE_ID] = state.lastLoadedExampleId
    }

    companion object {
        private const val KEY_SEARCH_QUERY = "fl_search_query"
        private const val KEY_SELECTED_CATEGORY = "fl_selected_category"
        private const val KEY_BOOKMARKED_ONLY = "fl_bookmarked_only"
        private const val KEY_SELECTED_FORMULA_ID = "fl_selected_formula_id"
        private const val KEY_CALC_MODE_ID = "fl_calc_mode_id"
        private const val KEY_CALC_ANGLE_UNIT = "fl_calc_angle_unit"
        private const val KEY_CALC_SCALARS = "fl_calc_scalars"
        private const val KEY_CALC_LISTS = "fl_calc_lists"
        private const val KEY_CALC_PAIRED = "fl_calc_paired"
        private const val KEY_CALC_IN_UNITS = "fl_calc_in_units"
        private const val KEY_CALC_OUT_UNITS = "fl_calc_out_units"
        private const val KEY_CALC_HAS_RESULT = "fl_calc_has_result"
        private const val KEY_EXAMPLES_EXPANDED = "fl_examples_expanded"
        private const val KEY_SELECTED_EXAMPLE_ID = "fl_selected_example_id"
        private const val KEY_LAST_LOADED_EXAMPLE_ID = "fl_last_loaded_example_id"
        private const val KEY_LIST_SCROLL_INDEX = "fl_list_scroll_index"
        private const val KEY_LIST_SCROLL_OFFSET = "fl_list_scroll_offset"
    }
}
