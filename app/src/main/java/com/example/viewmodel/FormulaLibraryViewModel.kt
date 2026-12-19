package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FormulaBookmarkRepository
import com.example.data.FormulaCatalog
import com.example.data.FormulaCategory
import com.example.data.FormulaEntry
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
    val selectedFormula: FormulaEntry? = null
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
        _uiState.update { it.copy(selectedFormula = formula) }
    }

    fun openFormulaById(formulaId: String): Boolean {
        val entry = FormulaCatalog.findById(formulaId) ?: return false
        _uiState.update { it.copy(selectedFormula = entry) }
        return true
    }

    fun closeFormulaDetail() {
        _uiState.update { it.copy(selectedFormula = null) }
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
}
