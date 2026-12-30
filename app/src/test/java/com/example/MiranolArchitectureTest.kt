package com.example

import com.example.ads.AdPlacement
import com.example.ads.AdShowResult
import com.example.ads.NoOpAdsController
import com.example.data.curriculum.CoreVocabularyMore
import com.example.data.curriculum.EverydayPhrasesContent
import com.example.data.curriculum.LearningPaths
import com.example.data.curriculum.LearningTrack
import com.example.data.local.DailyStreakEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.MiranolRepository
import com.example.data.model.Difficulty
import com.example.util.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MiranolArchitectureTest {

    @Test
    fun noOpAdsController_keepsAppFreeAndNeverBlocks() {
        val ads = NoOpAdsController()
        assertFalse(ads.policy.adsEnabled)
        assertTrue(ads.policy.childDirectedTreatment)
        assertTrue(ads.policy.neverInterruptLessons)

        AdPlacement.entries.forEach { placement ->
            assertFalse(ads.shouldShowBanner(placement))
        }

        ads.recordRoundCompleted(AdPlacement.BETWEEN_GAME_ROUNDS)
        ads.recordRoundCompleted(AdPlacement.BETWEEN_GAME_ROUNDS)
        assertEquals(2, ads.roundsSinceLastCheck)

        var outcome: AdShowResult? = null
        ads.maybeShowInterstitial(AdPlacement.BETWEEN_GAME_ROUNDS, null) { result ->
            outcome = result
        }
        assertTrue(outcome is AdShowResult.Skipped)
        assertEquals(1, ads.interstitialChecks)
    }

    @Test
    fun learningTracks_returnRealItemsAndPrioritizeReviewItems() {
        val all = CoreVocabularyMore.allLessons
        val foundations = LearningPaths.itemsForTrack(LearningTrack.FOUNDATIONS, all)
        val everyday = LearningPaths.itemsForTrack(LearningTrack.EVERYDAY_ENGLISH, all)
        assertTrue(foundations.isNotEmpty())
        assertTrue(everyday.isNotEmpty())

        val sampleMastered = foundations[0]
        val sampleInProgress = foundations[1]
        val progress = listOf(
            LessonProgressEntity(sampleMastered.id, sampleMastered.category.id, listenCount = 2, mastered = true),
            LessonProgressEntity(sampleInProgress.id, sampleInProgress.category.id, listenCount = 1, mastered = false)
        )

        val review = LearningPaths.itemsForTrack(LearningTrack.REVIEW, all, progress)
        assertTrue(review.isNotEmpty())
        assertEquals(sampleInProgress.id, review.first().id)
        assertFalse(review.any { it.id == sampleMastered.id })

        val tp = LearningPaths.progressForTrack(LearningTrack.FOUNDATIONS, progress, all)
        assertEquals(foundations.size, tp.totalItems)
        assertEquals(1, tp.masteredItems)
        assertEquals(2, tp.practicedItems)
    }

    @Test
    fun everydayPhrasesContent_containsCompleteEnglishPhrases() {
        assertTrue(EverydayPhrasesContent.phrases.size >= 5)
        EverydayPhrasesContent.phrases.forEach { phrase ->
            assertTrue(phrase.text.isNotBlank())
            assertTrue(phrase.phonetic.isNotBlank())
            assertTrue(phrase.contextTip.isNotBlank())
        }
    }

    @Test
    fun streakCalculator_computesConsecutiveAndBrokenStreaksAccurately() {
        val consecutive = listOf(
            DailyStreakEntity("2026-12-28", starsEarned = 3, activitiesCompleted = 1),
            DailyStreakEntity("2026-12-29", starsEarned = 5, activitiesCompleted = 2),
            DailyStreakEntity("2026-12-30", starsEarned = 2, activitiesCompleted = 1)
        )
        assertEquals(3, StreakCalculator.computeConsecutiveStreak(consecutive, todayKey = "2026-12-30"))
        assertEquals(3, StreakCalculator.computeLongestStreak(consecutive))

        // Active if practiced yesterday even before today's session
        val yesterdayOnly = listOf(
            DailyStreakEntity("2026-12-28", starsEarned = 3, activitiesCompleted = 1),
            DailyStreakEntity("2026-12-29", starsEarned = 5, activitiesCompleted = 1)
        )
        assertEquals(2, StreakCalculator.computeConsecutiveStreak(yesterdayOnly, todayKey = "2026-12-30"))

        // Broken when a full calendar day is missed
        val broken = listOf(
            DailyStreakEntity("2026-12-25", starsEarned = 2, activitiesCompleted = 1),
            DailyStreakEntity("2026-12-26", starsEarned = 2, activitiesCompleted = 1),
            DailyStreakEntity("2026-12-27", starsEarned = 2, activitiesCompleted = 1),
            DailyStreakEntity("2026-12-28", starsEarned = 2, activitiesCompleted = 1)
        )
        assertEquals(0, StreakCalculator.computeConsecutiveStreak(broken, todayKey = "2026-12-30"))
        assertEquals(4, StreakCalculator.computeLongestStreak(broken))
    }

    @Test
    fun computeStarsEarned_returnsZeroForZeroScore() {
        assertEquals(0, MiranolRepository.computeStarsEarned(Difficulty.EASY, score = 0, maxScore = 5, bestStreak = 0))
        assertEquals(0, MiranolRepository.computeStarsEarned(Difficulty.HARD, score = 0, maxScore = 8, bestStreak = 0))
        assertTrue(MiranolRepository.computeStarsEarned(Difficulty.MEDIUM, score = 4, maxScore = 6, bestStreak = 3) > 0)
    }
}
