package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MiranolDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE itemId = :itemId LIMIT 1")
    suspend fun getLessonProgress(itemId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM game_history ORDER BY timestamp DESC LIMIT 40")
    fun observeGameHistory(): Flow<List<GameHistoryEntity>>

    @Insert
    suspend fun insertGameResult(result: GameHistoryEntity)

    @Query("SELECT COALESCE(SUM(starsEarned), 0) FROM game_history")
    fun observeGameStars(): Flow<Int>

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE mastered = 1")
    fun observeMasteredCount(): Flow<Int>

    @Query("SELECT * FROM daily_streak ORDER BY dateKey DESC LIMIT 30")
    fun observeDailyStreaks(): Flow<List<DailyStreakEntity>>

    @Query("SELECT * FROM daily_streak WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyStreak(dateKey: String): DailyStreakEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyStreak(streak: DailyStreakEntity)

    @Query("SELECT * FROM game_high_scores")
    fun observeAllHighScores(): Flow<List<GameHighScoreEntity>>

    @Query("SELECT * FROM game_high_scores WHERE scoreKey = :scoreKey LIMIT 1")
    suspend fun getHighScore(scoreKey: String): GameHighScoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHighScore(highScore: GameHighScoreEntity)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM game_history")
    suspend fun clearGameHistory()

    @Query("DELETE FROM daily_streak")
    suspend fun clearStreaks()

    @Query("DELETE FROM game_high_scores")
    suspend fun clearHighScores()
}
