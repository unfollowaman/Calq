package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CalculationEntity::class,
        SavedCalculationEntity::class,
        FormulaBookmarkEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class CalqDatabase : RoomDatabase() {

    abstract fun calculationDao(): CalculationDao
    abstract fun savedCalculationDao(): SavedCalculationDao
    abstract fun formulaBookmarkDao(): FormulaBookmarkDao

    companion object {
        @Volatile
        private var INSTANCE: CalqDatabase? = null

        /**
         * Preserves all existing rows in `calculations` while adding
         * `saved_calculations` and `formula_bookmarks`.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_calculations` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `expression` TEXT NOT NULL,
                        `result` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `formula_bookmarks` (
                        `formulaId` TEXT NOT NULL,
                        `bookmarkedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`formulaId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): CalqDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CalqDatabase::class.java,
                    "calq_history.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
