package com.example.data

import kotlinx.coroutines.flow.Flow

class CalculationRepository(private val calculationDao: CalculationDao) {

    val recentCalculations: Flow<List<CalculationEntity>> =
        calculationDao.getLastTenCalculations()

    suspend fun saveCalculation(expression: String, result: String): Long {
        val entity = CalculationEntity(
            expression = expression,
            result = result,
            timestamp = System.currentTimeMillis()
        )
        val id = calculationDao.insertCalculation(entity)
        // Maintain strictly last 10 calculations in persistent storage
        calculationDao.trimOldCalculations()
        return id
    }

    suspend fun deleteCalculation(id: Long) {
        calculationDao.deleteCalculationById(id)
    }

    suspend fun clearHistory() {
        calculationDao.clearAllCalculations()
    }
}
