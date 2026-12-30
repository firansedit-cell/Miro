package com.example

import com.example.data.local.GameHighScoreEntity
import com.example.data.local.GameHistoryEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.model.GameType
import com.example.data.model.MiranolRewards
import com.example.ui.theme.AppThemeMode
import com.example.util.PronunciationResult
import com.example.util.PronunciationScorer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MiranolUpgradeTest {

    @Test
    fun appThemeMode_parsesSafelyWithSystemFallback() {
        assertEquals(AppThemeMode.DARK, AppThemeMode.fromId("dark"))
        assertEquals(AppThemeMode.LIGHT, AppThemeMode.fromId("LIGHT"))
        assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromId("unknown"))
        assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromId(null))
    }

    @Test
    fun pronunciationScorer_handlesExactNearAndMissEnglish() {
        val exact = PronunciationScorer.score("Good morning!", "Good morning")
        assertEquals(100, exact.scorePercent)
        assertEquals(PronunciationResult.Verdict.EXCELLENT, exact.verdict)

        val near = PronunciationScorer.score("good mornin", "Good morning")
        assertTrue(near.scorePercent >= 80)

        val miss = PronunciationScorer.score("apple", "elephant")
        assertEquals(PronunciationResult.Verdict.KEEP_TRYING, miss.verdict)
    }

    @Test
    fun rewardsEngine_computesLevelsAndUnlocksBadgesHonestly() {
        val lvl1 = MiranolRewards.levelForStars(0)
        assertEquals(1, lvl1.level)
        assertEquals(0f, lvl1.progressToNext, 0.001f)

        val lvl3 = MiranolRewards.levelForStars(30)
        assertEquals(3, lvl3.level)
        assertTrue(lvl3.progressToNext > 0f)

        val emptyBadges = MiranolRewards.computeBadges(
            totalStars = 0,
            masteredCount = 0,
            consecutiveStreakDays = 0,
            bestOverallCombo = 0,
            lessonProgress = emptyList(),
            gameHistory = emptyList(),
            highScores = emptyList()
        )
        assertEquals(12, emptyBadges.size)
        assertTrue(emptyBadges.none { it.unlocked })

        val unlockedBadges = MiranolRewards.computeBadges(
            totalStars = 30,
            masteredCount = 6,
            consecutiveStreakDays = 3,
            bestOverallCombo = 5,
            lessonProgress = listOf(
                LessonProgressEntity("a", "animals", 2, true),
                LessonProgressEntity("b", "fruits", 2, true),
                LessonProgressEntity("c", "food", 2, true),
                LessonProgressEntity("d", "colors", 2, true),
                LessonProgressEntity("e", "numbers", 2, true)
            ),
            gameHistory = listOf(
                GameHistoryEntity(1, GameType.MEMORY_MATCH.id, "en", "easy", 5, 5, 6),
                GameHistoryEntity(2, GameType.SPEED_ROUND.id, "en", "easy", 5, 5, 6),
                GameHistoryEntity(3, GameType.ODD_ONE_OUT.id, "en", "easy", 5, 5, 6),
                GameHistoryEntity(4, GameType.FILL_BLANK.id, "en", "easy", 5, 5, 6),
                GameHistoryEntity(5, GameType.WORD_SCRAMBLE.id, "en", "easy", 5, 5, 6)
            ),
            highScores = listOf(
                GameHighScoreEntity("memory_match_en_easy", GameType.MEMORY_MATCH.id, "en", "easy", 5, 5, 5, playsCount = 2),
                GameHighScoreEntity("speed_round_en_easy", GameType.SPEED_ROUND.id, "en", "easy", 5, 5, 5, playsCount = 2)
            )
        )
        val byId = unlockedBadges.associateBy { it.id }
        assertTrue(byId["first_word"]!!.unlocked)
        assertTrue(byId["word_collector_5"]!!.unlocked)
        assertFalse(byId["word_scholar_20"]!!.unlocked)
        assertTrue(byId["streak_3"]!!.unlocked)
        assertTrue(byId["memory_master"]!!.unlocked)
        assertTrue(byId["speed_runner"]!!.unlocked)
        assertTrue(byId["hot_streak"]!!.unlocked)
        assertTrue(byId["star_collector_25"]!!.unlocked)
        assertTrue(byId["topic_explorer"]!!.unlocked)
        assertTrue(byId["game_player_5"]!!.unlocked)
        assertFalse(byId["word_master_40"]!!.unlocked)
    }
}
