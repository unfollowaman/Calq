package com.example.data

import com.example.data.catalog.AdvancedAndAppliedFormulas
import com.example.data.catalog.CoreMathFormulas
import com.example.data.catalog.GeometryAndTrigFormulas

/**
 * Single authoritative offline source for CALQ's Formula Library.
 * Combines modular verified formula collections in deterministic category and entry order.
 */
object FormulaCatalog {

    val allFormulas: List<FormulaEntry> = (
        CoreMathFormulas.entries +
            GeometryAndTrigFormulas.entries +
            AdvancedAndAppliedFormulas.entries
        ).sortedWith(compareBy({ it.category.displayOrder }, { it.displayOrder }, { it.id }))

    private val formulasById: Map<String, FormulaEntry> = allFormulas.associateBy { it.id }

    private val formulasByCategory: Map<FormulaCategory, List<FormulaEntry>> =
        allFormulas.groupBy { it.category }

    val allFormulaIds: Set<String> = formulasById.keys

    /** All defined categories sorted deterministically by [FormulaCategory.displayOrder]. */
    val categories: List<FormulaCategory> = FormulaCategory.ordered

    /** Categories that contain at least one formula, preventing accidental empty filter chips. */
    val nonEmptyCategories: List<FormulaCategory> =
        categories.filter { formulasByCategory[it].orEmpty().isNotEmpty() }

    fun findById(id: String): FormulaEntry? = formulasById[FormulaBookmarkCompat.resolveCanonicalId(id)]

    fun findByCategory(category: FormulaCategory): List<FormulaEntry> =
        formulasByCategory[category].orEmpty()

    fun findByCategoryId(categoryId: String): List<FormulaEntry> =
        FormulaCategory.fromId(categoryId)?.let { findByCategory(it) }.orEmpty()

    fun formulaCountByCategory(category: FormulaCategory): Int =
        formulasByCategory[category]?.size ?: 0

    fun filter(
        query: String = "",
        category: FormulaCategory? = null,
        bookmarkedOnly: Boolean = false,
        bookmarkedIds: Set<String> = emptySet()
    ): List<FormulaEntry> {
        val trimmed = query.trim().lowercase()
        val canonicalBookmarks = if (bookmarkedOnly) {
            FormulaBookmarkCompat.migrateBookmarkIds(
                storedIds = bookmarkedIds,
                validCatalogIds = allFormulaIds
            ).canonicalIds
        } else {
            emptySet()
        }

        return allFormulas.filter { entry ->
            val matchesCategory = category == null || entry.category == category
            val matchesBookmark = !bookmarkedOnly || entry.id in canonicalBookmarks
            val matchesQuery = trimmed.isEmpty() ||
                entry.name.lowercase().contains(trimmed) ||
                entry.aliases.any { it.lowercase().contains(trimmed) } ||
                entry.expression.lowercase().contains(trimmed) ||
                entry.plainTextExpression.lowercase().contains(trimmed) ||
                entry.category.displayName.lowercase().contains(trimmed) ||
                entry.explanation.lowercase().contains(trimmed) ||
                entry.units?.lowercase()?.contains(trimmed) == true ||
                entry.variables.any { v ->
                    v.symbol.lowercase().contains(trimmed) ||
                        v.description.lowercase().contains(trimmed)
                }
            matchesCategory && matchesBookmark && matchesQuery
        }
    }
}
