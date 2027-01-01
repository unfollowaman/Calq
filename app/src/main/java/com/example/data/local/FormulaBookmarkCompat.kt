package com.example.data.local

import com.example.data.catalog.FormulaCatalog

/**
 * Result of resolving persisted bookmark IDs against canonical catalogue IDs.
 * Unresolved/unknown IDs are always retained instead of being silently dropped.
 */
data class BookmarkMigrationResult(
    val canonicalIds: Set<String>,
    val migratedMappings: Map<String, String>,
    val unresolvedIds: Set<String>
)

/**
 * Idempotent compatibility helper for formula bookmark IDs stored in Room.
 *
 * All 38 original formula IDs from the initial CALQ catalogue remain preserved verbatim
 * in Phase 1, so no destructive Room migration is required. Any future ID rename can be
 * registered in [legacyIdMap] to migrate stored references safely without data loss.
 */
object FormulaBookmarkCompat {

    val legacyIdMap: Map<String, String> = emptyMap()

    fun resolveCanonicalId(storedId: String): String {
        var current = storedId
        val visited = mutableSetOf<String>()
        while (current in legacyIdMap && visited.add(current)) {
            current = legacyIdMap.getValue(current)
        }
        return current
    }

    fun migrateBookmarkIds(
        storedIds: Set<String>,
        validCatalogIds: Set<String> = FormulaCatalog.allFormulaIds,
        idMap: Map<String, String> = legacyIdMap
    ): BookmarkMigrationResult {
        val canonical = linkedSetOf<String>()
        val migrated = linkedMapOf<String, String>()
        val unresolved = linkedSetOf<String>()

        storedIds.forEach { rawId ->
            var current = rawId
            val visited = mutableSetOf<String>()
            while (current in idMap && visited.add(current)) {
                current = idMap.getValue(current)
            }
            if (current != rawId) {
                migrated[rawId] = current
            }
            // Always retain the ID so unknown/custom bookmarks are never silently discarded.
            canonical.add(current)
            if (current !in validCatalogIds) {
                unresolved.add(current)
            }
        }

        return BookmarkMigrationResult(
            canonicalIds = canonical,
            migratedMappings = migrated,
            unresolvedIds = unresolved
        )
    }
}
