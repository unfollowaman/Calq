package com.example.data

import kotlinx.coroutines.flow.Flow

class SavedCalculationRepository(private val dao: SavedCalculationDao) {

    val savedCalculations: Flow<List<SavedCalculationEntity>> = dao.getAllSavedCalculations()

    suspend fun saveCalculation(
        expression: String,
        result: String,
        title: String = ""
    ): Long {
        val entity = SavedCalculationEntity(
            title = title.trim(),
            expression = expression,
            result = result,
            timestamp = System.currentTimeMillis()
        )
        return dao.insertSavedCalculation(entity)
    }

    suspend fun updateTitle(id: Long, newTitle: String) {
        dao.updateTitle(id, newTitle.trim())
    }

    suspend fun deleteSavedCalculation(id: Long) {
        dao.deleteById(id)
    }

    suspend fun restoreSavedCalculation(entity: SavedCalculationEntity): Long {
        return dao.insertSavedCalculation(entity)
    }

    suspend fun restoreSavedCalculations(entities: List<SavedCalculationEntity>) {
        if (entities.isEmpty()) return
        entities.forEach { entity ->
            dao.insertSavedCalculation(entity)
        }
    }
}
