package com.example.data

import kotlinx.coroutines.flow.Flow

class CalculationRepository(
    private val calculationDao: CalculationDao,
    private val retentionLimit: Int = CalculationDao.HISTORY_RETENTION_LIMIT
) {

    val recentCalculations: Flow<List<CalculationEntity>> =
        calculationDao.getRecentCalculations(retentionLimit)

    suspend fun saveCalculation(expression: String, result: String): Long {
        val entity = CalculationEntity(
            expression = expression,
            result = result,
            timestamp = System.currentTimeMillis()
        )
        val id = calculationDao.insertCalculation(entity)
        calculationDao.trimOldCalculations(retentionLimit)
        return id
    }

    suspend fun deleteCalculation(id: Long) {
        calculationDao.deleteCalculationById(id)
    }

    suspend fun restoreCalculation(entity: CalculationEntity): Long {
        val id = calculationDao.insertCalculation(entity)
        calculationDao.trimOldCalculations(retentionLimit)
        return id
    }

    suspend fun restoreCalculations(entities: List<CalculationEntity>) {
        if (entities.isEmpty()) return
        entities.forEach { entity ->
            calculationDao.insertCalculation(entity)
        }
        calculationDao.trimOldCalculations(retentionLimit)
    }

    suspend fun clearHistory() {
        calculationDao.clearAllCalculations()
    }
}
