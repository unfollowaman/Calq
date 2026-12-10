package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationDao {

    @Query("SELECT * FROM calculations ORDER BY timestamp DESC, id DESC LIMIT :limit")
    fun getRecentCalculations(limit: Int = HISTORY_RETENTION_LIMIT): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculations ORDER BY timestamp DESC, id DESC LIMIT 10")
    fun getLastTenCalculations(): Flow<List<CalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(calculation: CalculationEntity): Long

    @Query("DELETE FROM calculations WHERE id NOT IN (SELECT id FROM calculations ORDER BY timestamp DESC, id DESC LIMIT :limit)")
    suspend fun trimOldCalculations(limit: Int = HISTORY_RETENTION_LIMIT)

    @Query("DELETE FROM calculations WHERE id = :id")
    suspend fun deleteCalculationById(id: Long)

    @Query("DELETE FROM calculations")
    suspend fun clearAllCalculations()

    @Query("SELECT COUNT(*) FROM calculations")
    suspend fun getCount(): Int

    companion object {
        const val HISTORY_RETENTION_LIMIT = 200
    }
}
