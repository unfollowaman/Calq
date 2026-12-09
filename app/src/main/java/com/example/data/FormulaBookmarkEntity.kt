package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "formula_bookmarks")
data class FormulaBookmarkEntity(
    @PrimaryKey
    val formulaId: String,
    val bookmarkedAt: Long = System.currentTimeMillis()
)
