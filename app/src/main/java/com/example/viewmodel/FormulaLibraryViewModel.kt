package com.example.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.AngleUnit
import com.example.data.local.FormulaBookmarkRepository
import com.example.data.catalog.FormulaCatalog
import com.example.data.catalog.FormulaCategory
import com.example.data.catalog.FormulaEntry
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
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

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

    private val persistLock = Any()
    private var lastPersistedDetailSnapshot: String? = savedStateHandle?.get<String>(KEY_DETAIL_SNAPSHOT)
    private var lastPersistedSearchQuery: String? = savedStateHandle?.get<String>(KEY_SEARCH_QUERY)
    private var lastPersistedCategoryId: String? = savedStateHandle?.get<String>(KEY_SELECTED_CATEGORY)
    private var lastPersistedBookmarkedOnly: Boolean? = savedStateHandle?.get<Boolean>(KEY_BOOKMARKED_ONLY)

    private val _searchExecutionCount = AtomicInteger(0)
    internal val searchExecutionCount: Int
        get() = _searchExecutionCount.get()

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
                        if (state.bookmarkedIds == ids) return@update state
                        val updated = state.copy(bookmarkedIds = ids)
                        if (state.showBookmarkedOnly) {
                            applySearch(updated)
                        } else {
                            updated
                        }
                    }
                }
            }
        }
    }

    private fun applySearch(state: FormulaLibraryUiState): FormulaLibraryUiState {
        _searchExecutionCount.incrementAndGet()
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
        val committed = synchronized(persistLock) {
            var changed = false
            val next = _uiState.updateAndGet { state ->
                if (state.searchQuery == query) return@updateAndGet state
                changed = true
                applySearch(state.copy(searchQuery = query))
            }
            if (changed) {
                persistFilterStateLocked(next)
            }
            if (changed) next else null
        }
        if (committed != null) {
            saveListScrollPosition(0, 0)
        }
    }

    fun applySearchSuggestion(suggestionText: String) {
        onSearchQueryChanged(suggestionText)
    }

    fun clearSearch() {
        onSearchQueryChanged("")
    }

    fun selectCategory(category: FormulaCategory?) {
        val committed = synchronized(persistLock) {
            var changed = false
            val next = _uiState.updateAndGet { state ->
                if (state.selectedCategory == category) return@updateAndGet state
                changed = true
                applySearch(state.copy(selectedCategory = category))
            }
            if (changed) {
                persistFilterStateLocked(next)
            }
            if (changed) next else null
        }
        if (committed != null) {
            saveListScrollPosition(0, 0)
        }
    }

    fun toggleBookmarkedOnly() {
        synchronized(persistLock) {
            val next = _uiState.updateAndGet { state ->
                applySearch(state.copy(showBookmarkedOnly = !state.showBookmarkedOnly))
            }
            persistFilterStateLocked(next)
        }
        saveListScrollPosition(0, 0)
    }

    fun openFormulaDetail(formula: FormulaEntry) {
        val defaultExId = WorkedExampleCatalog.forFormula(formula.id).firstOrNull()?.id
        updateDetailAndPersist {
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
        updateDetailAndPersist {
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
        updateDetailAndPersist {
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
                if (updated == state.bookmarkedIds) return@update state
                val nextState = state.copy(bookmarkedIds = updated)
                if (state.showBookmarkedOnly) {
                    applySearch(nextState)
                } else {
                    nextState
                }
            }
        }
    }

    private fun updateDetailAndPersist(transform: (FormulaLibraryUiState) -> FormulaLibraryUiState): FormulaLibraryUiState {
        return synchronized(persistLock) {
            val next = _uiState.updateAndGet(transform)
            persistDetailStateLocked(next)
            next
        }
    }

    // ---- Interactive Formula Calculator Actions ----

    fun selectCalculatorMode(modeId: String) {
        updateDetailAndPersist { state ->
            state.copy(
                calculatorState = FormulaCalculatorState.switchMode(state.calculatorState, modeId)
            )
        }
    }

    fun selectAngleUnit(angleUnit: AngleUnit) {
        updateDetailAndPersist { state ->
            val current = state.calculatorState
            if (current.angleUnit == angleUnit) return@updateDetailAndPersist state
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
        updateDetailAndPersist { state ->
            val current = state.calculatorState
            if (current.scalarInputs[variableId] == value && current.result == null) {
                return@updateDetailAndPersist state
            }
            state.copy(
                calculatorState = current.copy(
                    scalarInputs = current.scalarInputs + (variableId to value),
                    result = null
                )
            )
        }
    }

    fun onInputUnitChanged(variableId: String, unitId: String) {
        updateDetailAndPersist { state ->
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
        updateDetailAndPersist { state ->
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
        updateDetailAndPersist { state ->
            val current = state.calculatorState
            val rows = current.listInputs[variableId].orEmpty().toMutableList()
            if (index !in rows.indices) return@updateDetailAndPersist state
            if (rows[index] == value && current.result == null) return@updateDetailAndPersist state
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
        updateDetailAndPersist { state ->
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
        updateDetailAndPersist { state ->
            val current = state.calculatorState
            val rows = current.listInputs[variableId].orEmpty().toMutableList()
            if (rows.size <= 1 || index !in rows.indices) return@updateDetailAndPersist state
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
        updateDetailAndPersist { state ->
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
        updateDetailAndPersist { state ->
            val current = state.calculatorState
            val rows = current.pairedInputs[variableId].orEmpty().toMutableList()
            if (index !in rows.indices) return@updateDetailAndPersist state
            val existing = rows[index]
            if (existing.xText == xText && existing.yText == yText && current.result == null) {
                return@updateDetailAndPersist state
            }
            rows[index] = existing.copy(xText = xText, yText = yText)
            state.copy(
                calculatorState = current.copy(
                    pairedInputs = current.pairedInputs + (variableId to rows),
                    result = null
                )
            )
        }
    }

    fun addPairedRow(variableId: String) {
        updateDetailAndPersist { state ->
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
        updateDetailAndPersist { state ->
            val current = state.calculatorState
            val rows = current.pairedInputs[variableId].orEmpty().toMutableList()
            if (rows.size <= 1 || index !in rows.indices) return@updateDetailAndPersist state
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
        updateDetailAndPersist { state ->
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
        updateDetailAndPersist { state ->
            val result = FormulaCalculatorState.evaluate(state.calculatorState)
            state.copy(calculatorState = state.calculatorState.copy(result = result))
        }
    }

    fun clearCalculatorInputs() {
        updateDetailAndPersist { state ->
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
        updateDetailAndPersist { it.copy(isExamplesExpanded = !it.isExamplesExpanded) }
    }

    /** Selects which worked example is previewed without modifying calculator inputs. */
    fun selectWorkedExample(exampleId: String) {
        updateDetailAndPersist { state ->
            val activeFormulaId = state.selectedFormula?.id ?: return@updateDetailAndPersist state
            val valid = WorkedExampleCatalog.forFormula(activeFormulaId).any { it.id == exampleId }
            if (!valid) return@updateDetailAndPersist state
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
        updateDetailAndPersist { state ->
            val activeFormulaId = state.selectedFormula?.id
            if (activeFormulaId != null && activeFormulaId != example.formulaId) return@updateDetailAndPersist state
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

    private fun restoreInitialState(): FormulaLibraryUiState {
        val handle = savedStateHandle ?: return applySearch(FormulaLibraryUiState())
        val query = handle.get<String>(KEY_SEARCH_QUERY) ?: ""
        val categoryId = handle.get<String>(KEY_SELECTED_CATEGORY)
        val category = categoryId?.let { FormulaCategory.fromId(it) }
        val bookmarkedOnly = handle.get<Boolean>(KEY_BOOKMARKED_ONLY) == true

        val detailSnapshot = handle.get<String>(KEY_DETAIL_SNAPSHOT)?.let { decodeDetailSnapshot(it) }

        return applySearch(
            FormulaLibraryUiState(
                searchQuery = query,
                selectedCategory = category,
                showBookmarkedOnly = bookmarkedOnly,
                selectedFormula = detailSnapshot?.selectedFormula,
                calculatorState = detailSnapshot?.calculatorState ?: FormulaCalculatorState(),
                isExamplesExpanded = detailSnapshot?.isExamplesExpanded ?: false,
                selectedExampleId = detailSnapshot?.selectedExampleId,
                lastLoadedExampleId = detailSnapshot?.lastLoadedExampleId
            )
        )
    }

    private fun persistFilterStateLocked(state: FormulaLibraryUiState) {
        val handle = savedStateHandle ?: return
        if (lastPersistedSearchQuery != state.searchQuery) {
            handle[KEY_SEARCH_QUERY] = state.searchQuery
            lastPersistedSearchQuery = state.searchQuery
        }
        val categoryId = state.selectedCategory?.id
        if (lastPersistedCategoryId != categoryId) {
            handle[KEY_SELECTED_CATEGORY] = categoryId
            lastPersistedCategoryId = categoryId
        }
        if (lastPersistedBookmarkedOnly != state.showBookmarkedOnly) {
            handle[KEY_BOOKMARKED_ONLY] = state.showBookmarkedOnly
            lastPersistedBookmarkedOnly = state.showBookmarkedOnly
        }
    }

    private fun persistDetailStateLocked(state: FormulaLibraryUiState) {
        val handle = savedStateHandle ?: return
        val selected = state.selectedFormula
        if (selected == null) {
            if (lastPersistedDetailSnapshot != null || handle.contains(KEY_DETAIL_SNAPSHOT)) {
                handle.remove<String>(KEY_DETAIL_SNAPSHOT)
                lastPersistedDetailSnapshot = null
            }
            return
        }

        val encoded = encodeDetailSnapshot(state)
        if (encoded == lastPersistedDetailSnapshot) return
        handle[KEY_DETAIL_SNAPSHOT] = encoded
        lastPersistedDetailSnapshot = encoded
    }

    private data class RestoredDetailSnapshot(
        val selectedFormula: FormulaEntry,
        val calculatorState: FormulaCalculatorState,
        val isExamplesExpanded: Boolean,
        val selectedExampleId: String?,
        val lastLoadedExampleId: String?
    )

    private fun encodeDetailSnapshot(state: FormulaLibraryUiState): String {
        val selected = checkNotNull(state.selectedFormula)
        val calc = state.calculatorState
        return SnapshotWriter().apply {
            writeString(selected.id)
            writeString(calc.activeModeId)
            writeString(calc.angleUnit.name)
            writeStringMap(calc.scalarInputs)
            writeListMap(calc.listInputs)
            writePairedMap(calc.pairedInputs)
            writeStringMap(calc.inputUnits)
            writeStringMap(calc.outputUnits)
            writeBoolean(calc.result != null)
            writeBoolean(state.isExamplesExpanded)
            writeString(state.selectedExampleId)
            writeString(state.lastLoadedExampleId)
        }.toString()
    }

    private fun decodeDetailSnapshot(raw: String): RestoredDetailSnapshot? = runCatching {
        val reader = SnapshotReader(raw)
        if (!reader.readMagic()) return null

        val formulaId = reader.readString() ?: return null
        val selectedFormula = FormulaCatalog.findById(formulaId) ?: return null
        var restoredCalc = FormulaCalculatorState.forFormula(selectedFormula.id)

        val savedModeId = reader.readString()
        if (savedModeId != null && savedModeId != restoredCalc.activeModeId) {
            restoredCalc = FormulaCalculatorState.switchMode(restoredCalc, savedModeId)
        }

        val savedAngleName = reader.readString()
        val restoredAngle = AngleUnit.entries.firstOrNull { it.name == savedAngleName } ?: restoredCalc.angleUnit

        val scalarUpdates = reader.readStringMap()
        val restoredScalars = if (scalarUpdates.isNotEmpty()) {
            restoredCalc.scalarInputs.toMutableMap().apply { putAll(scalarUpdates) }
        } else {
            restoredCalc.scalarInputs
        }

        val listUpdates = reader.readListMap()
        val restoredLists = if (listUpdates.isNotEmpty()) {
            restoredCalc.listInputs.toMutableMap().apply { putAll(listUpdates) }
        } else {
            restoredCalc.listInputs
        }

        val pairedUpdates = reader.readPairedMap()
        var nextRowId = restoredCalc.nextRowId
        val restoredPaired = if (pairedUpdates.isNotEmpty()) {
            restoredCalc.pairedInputs.toMutableMap().apply {
                for (varId in restoredCalc.pairedInputs.keys) {
                    val savedPairs = pairedUpdates[varId] ?: continue
                    val rows = List(savedPairs.size) { idx ->
                        val (xText, yText) = savedPairs[idx]
                        PairedInputRow(
                            id = nextRowId++,
                            xText = xText,
                            yText = yText
                        )
                    }
                    put(varId, rows)
                }
            }
        } else {
            restoredCalc.pairedInputs
        }

        val inUnitUpdates = reader.readStringMap()
        val restoredInUnits = if (inUnitUpdates.isNotEmpty()) {
            restoredCalc.inputUnits.toMutableMap().apply { putAll(inUnitUpdates) }
        } else {
            restoredCalc.inputUnits
        }

        val outUnitUpdates = reader.readStringMap()
        val restoredOutUnits = if (outUnitUpdates.isNotEmpty()) {
            restoredCalc.outputUnits.toMutableMap().apply { putAll(outUnitUpdates) }
        } else {
            restoredCalc.outputUnits
        }

        val hasResult = reader.readBoolean()
        val isExamplesExpanded = reader.readBoolean()
        val selectedExampleId = reader.readString()
            ?: WorkedExampleCatalog.forFormula(selectedFormula.id).firstOrNull()?.id
        val lastLoadedExampleId = reader.readString()

        restoredCalc = restoredCalc.copy(
            angleUnit = restoredAngle,
            scalarInputs = restoredScalars,
            listInputs = restoredLists,
            pairedInputs = restoredPaired,
            inputUnits = restoredInUnits,
            outputUnits = restoredOutUnits,
            nextRowId = nextRowId
        )
        if (hasResult) {
            restoredCalc = restoredCalc.copy(result = FormulaCalculatorState.evaluate(restoredCalc))
        }

        RestoredDetailSnapshot(
            selectedFormula = selectedFormula,
            calculatorState = restoredCalc,
            isExamplesExpanded = isExamplesExpanded,
            selectedExampleId = selectedExampleId,
            lastLoadedExampleId = lastLoadedExampleId
        )
    }.getOrNull()

    private class SnapshotWriter {
        private val sb = StringBuilder(256).apply { append(SNAPSHOT_MAGIC) }

        fun writeString(value: String?) {
            if (value == null) {
                sb.append("-1:")
            } else {
                sb.append(value.length).append(':').append(value)
            }
        }

        fun writeBoolean(value: Boolean) {
            sb.append(if (value) '1' else '0')
        }

        fun writeInt(value: Int) {
            sb.append(value).append(':')
        }

        fun writeStringMap(map: Map<String, String>) {
            writeInt(map.size)
            for ((k, v) in map) {
                writeString(k)
                writeString(v)
            }
        }

        fun writeListMap(map: Map<String, List<String>>) {
            writeInt(map.size)
            for ((k, list) in map) {
                writeString(k)
                writeInt(list.size)
                for (item in list) {
                    writeString(item)
                }
            }
        }

        fun writePairedMap(map: Map<String, List<PairedInputRow>>) {
            writeInt(map.size)
            for ((k, rows) in map) {
                writeString(k)
                writeInt(rows.size)
                for (row in rows) {
                    writeString(row.xText)
                    writeString(row.yText)
                }
            }
        }

        override fun toString(): String = sb.toString()
    }

    private class SnapshotReader(private val raw: String) {
        private var pos = 0

        fun readMagic(): Boolean {
            if (!raw.startsWith(SNAPSHOT_MAGIC)) return false
            pos = SNAPSHOT_MAGIC.length
            return true
        }

        fun readInt(): Int {
            val colon = raw.indexOf(':', startIndex = pos)
            require(colon >= pos) { "Malformed snapshot int at $pos" }
            val parsed = raw.substring(pos, colon).toInt()
            pos = colon + 1
            return parsed
        }

        fun readString(): String? {
            val len = readInt()
            if (len < 0) return null
            require(pos + len <= raw.length) { "Snapshot string out of bounds" }
            val str = raw.substring(pos, pos + len)
            pos += len
            return str
        }

        fun readBoolean(): Boolean {
            require(pos < raw.length) { "Snapshot boolean out of bounds" }
            val ch = raw[pos++]
            return when (ch) {
                '1' -> true
                '0' -> false
                else -> error("Invalid snapshot boolean: $ch")
            }
        }

        fun readStringMap(): Map<String, String> {
            val size = readInt()
            if (size <= 0) return emptyMap()
            val out = LinkedHashMap<String, String>(size)
            repeat(size) {
                val key = readString().orEmpty()
                val value = readString().orEmpty()
                out[key] = value
            }
            return out
        }

        fun readListMap(): Map<String, List<String>> {
            val size = readInt()
            if (size <= 0) return emptyMap()
            val out = LinkedHashMap<String, List<String>>(size)
            repeat(size) {
                val key = readString().orEmpty()
                val itemCount = readInt()
                val items = ArrayList<String>(itemCount.coerceAtLeast(0))
                repeat(itemCount) {
                    items.add(readString().orEmpty())
                }
                out[key] = items
            }
            return out
        }

        fun readPairedMap(): Map<String, List<Pair<String, String>>> {
            val size = readInt()
            if (size <= 0) return emptyMap()
            val out = LinkedHashMap<String, List<Pair<String, String>>>(size)
            repeat(size) {
                val key = readString().orEmpty()
                val rowCount = readInt()
                val rows = ArrayList<Pair<String, String>>(rowCount.coerceAtLeast(0))
                repeat(rowCount) {
                    val x = readString().orEmpty()
                    val y = readString().orEmpty()
                    rows.add(x to y)
                }
                out[key] = rows
            }
            return out
        }
    }

    companion object {
        private const val SNAPSHOT_MAGIC = "v1:"
        internal const val KEY_SEARCH_QUERY = "fl_search_query"
        internal const val KEY_SELECTED_CATEGORY = "fl_selected_category"
        internal const val KEY_BOOKMARKED_ONLY = "fl_bookmarked_only"
        internal const val KEY_DETAIL_SNAPSHOT = "fl_detail_snapshot"
        internal const val KEY_LIST_SCROLL_INDEX = "fl_list_scroll_index"
        internal const val KEY_LIST_SCROLL_OFFSET = "fl_list_scroll_offset"
    }
}
