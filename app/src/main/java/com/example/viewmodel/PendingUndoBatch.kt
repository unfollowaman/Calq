package com.example.viewmodel

/**
 * Coordinates single or rapid consecutive item deletions with a single coherent Undo window.
 *
 * - Consecutive deletions while an Undo snackbar is visible accumulate into the same batch
 *   (deduplicated by stable entity ID) and bump [version].
 * - [consumeForUndo] atomically drains the batch so each snapshot is restored at most once.
 * - [expireIfVersionMatches] only clears the batch when the dismissed snackbar corresponds
 *   to the latest batch [version], preventing a dismissed older snackbar from dropping newer
 *   pending deletions.
 */
data class PendingUndoSnapshot<T>(
    val items: List<T>,
    val version: Long
) {
    val count: Int get() = items.size
}

class PendingUndoBatch<T, K>(
    private val keySelector: (T) -> K
) {
    private val pendingByKey = LinkedHashMap<K, T>()
    private var currentVersion: Long = 0L

    @Synchronized
    fun recordDeletion(item: T): PendingUndoSnapshot<T> {
        val key = keySelector(item)
        if (!pendingByKey.containsKey(key)) {
            pendingByKey[key] = item
        }
        currentVersion += 1L
        return PendingUndoSnapshot(
            items = pendingByKey.values.toList(),
            version = currentVersion
        )
    }

    @Synchronized
    fun consumeForUndo(): List<T> {
        if (pendingByKey.isEmpty()) return emptyList()
        val snapshot = pendingByKey.values.toList()
        pendingByKey.clear()
        currentVersion += 1L
        return snapshot
    }

    @Synchronized
    fun expireIfVersionMatches(version: Long): Boolean {
        if (currentVersion != version) return false
        pendingByKey.clear()
        return true
    }

    @Synchronized
    fun clear() {
        pendingByKey.clear()
        currentVersion += 1L
    }

    @Synchronized
    fun pendingCount(): Int = pendingByKey.size
}
