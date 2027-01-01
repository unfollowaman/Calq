package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedCalculationDao {

    @Query("SELECT * FROM saved_calculations ORDER BY timestamp DESC, id DESC")
    fun getAllSavedCalculations(): Flow<List<SavedCalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedCalculation(saved: SavedCalculationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedCalculations(saved: List<SavedCalculationEntity>): List<Long>

    @Transaction
    suspend fun restoreSavedCalculationsBatch(saved: List<SavedCalculationEntity>): List<Long> {
        if (saved.isEmpty()) return emptyList()
        return insertSavedCalculations(saved)
    }

    @Query("UPDATE saved_calculations SET title = :title WHERE id = :id")
    suspend fun updateTitle(id: Long, title: String)

    @Query("DELETE FROM saved_calculations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM saved_calculations")
    suspend fun clearAll()
}
