package com.example.data.local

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
        return calculationDao.insertAndTrimCalculation(entity, retentionLimit)
    }

    suspend fun deleteCalculation(id: Long) {
        calculationDao.deleteCalculationById(id)
    }

    suspend fun restoreCalculation(entity: CalculationEntity): Long {
        return calculationDao.insertAndTrimCalculation(entity, retentionLimit)
    }

    suspend fun restoreCalculations(entities: List<CalculationEntity>) {
        if (entities.isEmpty()) return
        calculationDao.restoreCalculationsAndTrim(entities, retentionLimit)
    }

    suspend fun clearHistory() {
        calculationDao.clearAllCalculations()
    }
}
