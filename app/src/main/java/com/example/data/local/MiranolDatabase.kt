package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LessonProgressEntity::class,
        GameHistoryEntity::class,
        DailyStreakEntity::class,
        GameHighScoreEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MiranolDatabase : RoomDatabase() {
    abstract fun miranolDao(): MiranolDao

    companion object {
        @Volatile
        private var instance: MiranolDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `game_high_scores` (
                        `scoreKey` TEXT NOT NULL,
                        `gameId` TEXT NOT NULL,
                        `languageCode` TEXT NOT NULL,
                        `difficultyId` TEXT NOT NULL,
                        `bestScore` INTEGER NOT NULL,
                        `bestMaxScore` INTEGER NOT NULL,
                        `bestStreak` INTEGER NOT NULL,
                        `playsCount` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`scoreKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): MiranolDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MiranolDatabase::class.java,
                    "miranol_learning.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
