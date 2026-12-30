package com.example.data.local

import com.example.data.model.Difficulty
import com.example.data.model.GameType
import com.example.util.StreakCalculator
import kotlinx.coroutines.flow.Flow

class MiranolRepository(
    private val dao: MiranolDao,
    val settingsStore: SettingsDataStore
) {
    val allLessonProgress: Flow<List<LessonProgressEntity>> = dao.observeAllLessonProgress()
    val gameHistory: Flow<List<GameHistoryEntity>> = dao.observeGameHistory()
    val gameStars: Flow<Int> = dao.observeGameStars()
    val masteredCount: Flow<Int> = dao.observeMasteredCount()
    val dailyStreaks: Flow<List<DailyStreakEntity>> = dao.observeDailyStreaks()
    val highScores: Flow<List<GameHighScoreEntity>> = dao.observeAllHighScores()
    val settings: Flow<UserSettings> = settingsStore.settingsFlow

    suspend fun recordLessonPractice(itemId: String, categoryId: String, markMastered: Boolean = false) {
        val existing = dao.getLessonProgress(itemId)
        val nextCount = (existing?.listenCount ?: 0) + 1
        val isNowMastered = (existing?.mastered == true) || markMastered || nextCount >= 2
        dao.upsertLessonProgress(
            LessonProgressEntity(
                itemId = itemId,
                categoryId = categoryId,
                listenCount = nextCount,
                mastered = isNowMastered,
                updatedAt = System.currentTimeMillis()
            )
        )
        recordDailyActivity(starsDelta = if (existing?.mastered != true && isNowMastered) 1 else 0)
    }

    suspend fun recordGameComplete(
        gameType: GameType,
        difficulty: Difficulty,
        score: Int,
        maxScore: Int,
        bestStreak: Int = 0
    ): Int {
        val stars = computeStarsEarned(difficulty, score, maxScore, bestStreak)
        val now = System.currentTimeMillis()
        dao.insertGameResult(
            GameHistoryEntity(
                gameId = gameType.id,
                languageCode = "en",
                difficultyId = difficulty.id,
                score = score,
                maxScore = maxScore,
                starsEarned = stars,
                timestamp = now
            )
        )
        val key = GameHighScoreEntity.keyFor(gameType.id, "en", difficulty.id)
        val existing = dao.getHighScore(key)
        val isNewBest = existing == null || score > existing.bestScore
        dao.upsertHighScore(
            GameHighScoreEntity(
                scoreKey = key,
                gameId = gameType.id,
                languageCode = "en",
                difficultyId = difficulty.id,
                bestScore = if (isNewBest) score else existing.bestScore,
                bestMaxScore = if (isNewBest) maxScore else existing.bestMaxScore,
                bestStreak = maxOf(existing?.bestStreak ?: 0, bestStreak),
                playsCount = (existing?.playsCount ?: 0) + 1,
                updatedAt = now
            )
        )
        recordDailyActivity(starsDelta = stars)
        return stars
    }

    private suspend fun recordDailyActivity(starsDelta: Int) {
        val today = StreakCalculator.todayKey()
        val existing = dao.getDailyStreak(today)
        dao.upsertDailyStreak(
            DailyStreakEntity(
                dateKey = today,
                starsEarned = (existing?.starsEarned ?: 0) + starsDelta,
                activitiesCompleted = (existing?.activitiesCompleted ?: 0) + 1
            )
        )
    }

    suspend fun resetAllProgress() {
        dao.clearLessonProgress()
        dao.clearGameHistory()
        dao.clearStreaks()
        dao.clearHighScores()
    }

    companion object {
        /**
         * Pure scoring rule fixing the zero-score bug: scoring 0 earns 0 stars.
         */
        fun computeStarsEarned(
            difficulty: Difficulty,
            score: Int,
            maxScore: Int,
            bestStreak: Int = 0
        ): Int {
            if (score <= 0 || maxScore <= 0) return 0
            val ratio = (score.toFloat() / maxScore).coerceIn(0f, 1f)
            val baseStars = (ratio * 5f).toInt().coerceAtLeast(1)
            val streakBonus = (bestStreak / 3).coerceAtMost(2)
            return (baseStars + difficulty.starBonus + streakBonus).coerceAtMost(10)
        }

        fun todayDateKey(): String = StreakCalculator.todayKey()
    }
}
