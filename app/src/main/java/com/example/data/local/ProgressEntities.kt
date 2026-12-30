package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val itemId: String,
    val categoryId: String,
    val listenCount: Int = 0,
    val mastered: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameId: String,
    val languageCode: String,
    val difficultyId: String,
    val score: Int,
    val maxScore: Int,
    val starsEarned: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_streak")
data class DailyStreakEntity(
    @PrimaryKey val dateKey: String,
    val starsEarned: Int = 0,
    val activitiesCompleted: Int = 0
)

@Entity(tableName = "game_high_scores")
data class GameHighScoreEntity(
    @PrimaryKey val scoreKey: String,
    val gameId: String,
    val languageCode: String,
    val difficultyId: String,
    val bestScore: Int = 0,
    val bestMaxScore: Int = 0,
    val bestStreak: Int = 0,
    val playsCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        fun keyFor(gameId: String, languageCode: String, difficultyId: String): String =
            "${gameId}_${languageCode}_${difficultyId}"
    }
}
