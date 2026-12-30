package com.example.data.model

import com.example.data.local.GameHighScoreEntity
import com.example.data.local.GameHistoryEntity
import com.example.data.local.LessonProgressEntity

/**
 * Learner progression level computed from earned stars / XP points.
 */
data class LearnerLevel(
    val level: Int,
    val title: String,
    val minStars: Int,
    val nextLevelStars: Int,
    val currentStars: Int
) {
    val progressToNext: Float
        get() {
            val span = (nextLevelStars - minStars).coerceAtLeast(1)
            return ((currentStars - minStars).toFloat() / span).coerceIn(0f, 1f)
        }
}

data class AchievementBadge(
    val id: String,
    val iconKey: String,
    val title: String,
    val description: String,
    val currentValue: Int,
    val targetValue: Int,
    val accentHex: Long
) {
    val unlocked: Boolean
        get() = currentValue >= targetValue

    val progressFraction: Float
        get() = (currentValue.toFloat() / targetValue.coerceAtLeast(1)).coerceIn(0f, 1f)
}

/**
 * Pure Kotlin progression & reward engine for MIRO.
 */
object MiranolRewards {

    fun levelForStars(stars: Int): LearnerLevel {
        val tiers = listOf(
            Triple(1, 0, "Starter"),
            Triple(2, 10, "Word Builder"),
            Triple(3, 25, "Confident Speaker"),
            Triple(4, 50, "Fluency Seeker"),
            Triple(5, 90, "Sharp Communicator"),
            Triple(6, 150, "Global Speaker")
        )
        var current = tiers.first()
        var nextThreshold = tiers[1].second
        for (i in tiers.indices) {
            if (stars >= tiers[i].second) {
                current = tiers[i]
                nextThreshold = tiers.getOrNull(i + 1)?.second ?: (current.second + 100)
            }
        }
        return LearnerLevel(
            level = current.first,
            title = current.third,
            minStars = current.second,
            nextLevelStars = nextThreshold,
            currentStars = stars
        )
    }

    fun computeBadges(
        totalStars: Int,
        masteredCount: Int,
        consecutiveStreakDays: Int,
        bestOverallCombo: Int,
        lessonProgress: List<LessonProgressEntity>,
        gameHistory: List<GameHistoryEntity>,
        highScores: List<GameHighScoreEntity>
    ): List<AchievementBadge> {
        val memoryPlays = highScores.filter { it.gameId == GameType.MEMORY_MATCH.id }.sumOf { it.playsCount }
        val speedPlays = highScores.filter { it.gameId == GameType.SPEED_ROUND.id }.sumOf { it.playsCount }
        val practicedTotal = lessonProgress.sumOf { it.listenCount }
        val distinctCategories = lessonProgress.map { it.categoryId }.toSet().size
        val gamesCompleted = gameHistory.size

        return listOf(
            AchievementBadge(
                id = "first_word",
                iconKey = "star",
                title = "First Step",
                description = "Practice your first English word or phrase",
                currentValue = practicedTotal.coerceAtMost(1),
                targetValue = 1,
                accentHex = 0xFFD97706
            ),
            AchievementBadge(
                id = "word_collector_5",
                iconKey = "book",
                title = "Word Collector",
                description = "Master 5 English vocabulary items",
                currentValue = masteredCount.coerceAtMost(5),
                targetValue = 5,
                accentHex = 0xFF059669
            ),
            AchievementBadge(
                id = "word_scholar_20",
                iconKey = "school",
                title = "Vocabulary Pro",
                description = "Master 20 English vocabulary items",
                currentValue = masteredCount.coerceAtMost(20),
                targetValue = 20,
                accentHex = 0xFF1D4ED8
            ),
            AchievementBadge(
                id = "streak_3",
                iconKey = "fire",
                title = "3-Day Streak",
                description = "Practice 3 consecutive days in a row",
                currentValue = consecutiveStreakDays.coerceAtMost(3),
                targetValue = 3,
                accentHex = 0xFFDC2626
            ),
            AchievementBadge(
                id = "streak_7",
                iconKey = "flame",
                title = "Weekly Habit",
                description = "Reach a 7-day consecutive learning streak",
                currentValue = consecutiveStreakDays.coerceAtMost(7),
                targetValue = 7,
                accentHex = 0xFFEA580C
            ),
            AchievementBadge(
                id = "memory_master",
                iconKey = "memory",
                title = "Memory Sharp",
                description = "Complete 2 Memory Match rounds",
                currentValue = memoryPlays.coerceAtMost(2),
                targetValue = 2,
                accentHex = 0xFF6D28D9
            ),
            AchievementBadge(
                id = "speed_runner",
                iconKey = "bolt",
                title = "Quick Thinker",
                description = "Complete 2 Speed Rounds",
                currentValue = speedPlays.coerceAtMost(2),
                targetValue = 2,
                accentHex = 0xFFC2410C
            ),
            AchievementBadge(
                id = "hot_streak",
                iconKey = "trophy",
                title = "Accuracy Streak",
                description = "Hit 5 correct answers in a row",
                currentValue = bestOverallCombo.coerceAtMost(5),
                targetValue = 5,
                accentHex = 0xFFB45309
            ),
            AchievementBadge(
                id = "star_collector_25",
                iconKey = "stars",
                title = "Rising Learner",
                description = "Earn 25 total stars across Miro",
                currentValue = totalStars.coerceAtMost(25),
                targetValue = 25,
                accentHex = 0xFFD97706
            ),
            AchievementBadge(
                id = "topic_explorer",
                iconKey = "explore",
                title = "Topic Explorer",
                description = "Practice words from 5 different categories",
                currentValue = distinctCategories.coerceAtMost(5),
                targetValue = 5,
                accentHex = 0xFF0891B2
            ),
            AchievementBadge(
                id = "game_player_5",
                iconKey = "globe",
                title = "Active Challenger",
                description = "Finish 5 interactive English games",
                currentValue = gamesCompleted.coerceAtMost(5),
                targetValue = 5,
                accentHex = 0xFF4338CA
            ),
            AchievementBadge(
                id = "word_master_40",
                iconKey = "bookmark",
                title = "Core Fluency",
                description = "Master 40 English vocabulary items",
                currentValue = masteredCount.coerceAtMost(40),
                targetValue = 40,
                accentHex = 0xFF0F766E
            )
        )
    }
}
