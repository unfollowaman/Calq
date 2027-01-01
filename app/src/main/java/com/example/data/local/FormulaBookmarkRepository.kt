package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FormulaBookmarkRepository(private val dao: FormulaBookmarkDao) {

    val bookmarkedFormulaIds: Flow<Set<String>> = dao.getAllBookmarkedIds().map { stored ->
        FormulaBookmarkCompat.migrateBookmarkIds(stored.toSet()).canonicalIds
    }

    suspend fun toggleBookmark(formulaId: String): Boolean {
        val canonicalId = FormulaBookmarkCompat.resolveCanonicalId(formulaId)
        val currentlyBookmarked = dao.isBookmarked(canonicalId)
        if (currentlyBookmarked) {
            dao.deleteBookmark(canonicalId)
        } else {
            dao.insertBookmark(FormulaBookmarkEntity(formulaId = canonicalId))
        }
        return !currentlyBookmarked
    }
}
