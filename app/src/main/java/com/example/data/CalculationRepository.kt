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

    suspend fun clearHistory() {
        calculationDao.clearAllCalculations()
    }
}
