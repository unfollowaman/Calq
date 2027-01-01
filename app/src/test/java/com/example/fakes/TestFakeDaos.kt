package com.example.fakes

import com.example.data.local.CalculationDao
import com.example.data.local.CalculationEntity
import com.example.data.local.FormulaBookmarkDao
import com.example.data.local.FormulaBookmarkEntity
import com.example.data.local.SavedCalculationDao
import com.example.data.local.SavedCalculationEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeCalculationDao : CalculationDao {
    private val items = mutableListOf<CalculationEntity>()
    private var nextId = 1L
    private val flow = MutableStateFlow<List<CalculationEntity>>(emptyList())

    override fun getRecentCalculations(limit: Int): Flow<List<CalculationEntity>> =
        flow.map { it.take(limit) }

    override fun getLastTenCalculations(): Flow<List<CalculationEntity>> =
        flow.map { it.take(10) }

    override suspend fun insertCalculation(calculation: CalculationEntity): Long {
        val id = nextId++
        val saved = calculation.copy(id = id)
        items.add(0, saved)
        flow.value = items.toList()
        return id
    }

    override suspend fun insertCalculations(calculations: List<CalculationEntity>): List<Long> =
        calculations.map { insertCalculation(it) }

    override suspend fun trimOldCalculations(limit: Int) {
        if (items.size > limit) {
            val trimmed = items.take(limit).toMutableList()
            items.clear()
            items.addAll(trimmed)
            flow.value = items.toList()
        }
    }

    override suspend fun deleteCalculationById(id: Long) {
        items.removeAll { it.id == id }
        flow.value = items.toList()
    }

    override suspend fun clearAllCalculations() {
        items.clear()
        flow.value = emptyList()
    }

    override suspend fun getCount(): Int = items.size
}

class FakeFormulaBookmarkDao : FormulaBookmarkDao {
    private val map = linkedMapOf<String, FormulaBookmarkEntity>()
    private val flow = MutableStateFlow<List<String>>(emptyList())

    override fun getAllBookmarkedIds(): Flow<List<String>> = flow

    override suspend fun insertBookmark(bookmark: FormulaBookmarkEntity) {
        map[bookmark.formulaId] = bookmark
        flow.value = map.keys.toList()
    }

    override suspend fun deleteBookmark(formulaId: String) {
        map.remove(formulaId)
        flow.value = map.keys.toList()
    }

    override suspend fun isBookmarked(formulaId: String): Boolean = map.containsKey(formulaId)
}

class FakeSavedCalculationDao : SavedCalculationDao {
    private val items = mutableListOf<SavedCalculationEntity>()
    private var nextId = 1L
    private val flow = MutableStateFlow<List<SavedCalculationEntity>>(emptyList())

    override fun getAllSavedCalculations(): Flow<List<SavedCalculationEntity>> = flow

    override suspend fun insertSavedCalculation(saved: SavedCalculationEntity): Long {
        val id = nextId++
        items.add(0, saved.copy(id = id))
        flow.value = items.toList()
        return id
    }

    override suspend fun insertSavedCalculations(saved: List<SavedCalculationEntity>): List<Long> =
        saved.map { insertSavedCalculation(it) }

    override suspend fun updateTitle(id: Long, title: String) {
        val idx = items.indexOfFirst { it.id == id }
        if (idx >= 0) {
            items[idx] = items[idx].copy(title = title)
            flow.value = items.toList()
        }
    }

    override suspend fun deleteById(id: Long) {
        items.removeAll { it.id == id }
        flow.value = items.toList()
    }

    override suspend fun clearAll() {
        items.clear()
        flow.value = emptyList()
    }
}
