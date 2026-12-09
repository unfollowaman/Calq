package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FormulaBookmarkRepository(private val dao: FormulaBookmarkDao) {

    val bookmarkedFormulaIds: Flow<Set<String>> = dao.getAllBookmarkedIds().map { it.toSet() }

    suspend fun toggleBookmark(formulaId: String): Boolean {
        val currentlyBookmarked = dao.isBookmarked(formulaId)
        if (currentlyBookmarked) {
            dao.deleteBookmark(formulaId)
        } else {
            dao.insertBookmark(FormulaBookmarkEntity(formulaId = formulaId))
        }
        return !currentlyBookmarked
    }
}
