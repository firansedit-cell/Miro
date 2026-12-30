package com.example

import com.example.data.curriculum.GameDataProvider
import com.example.data.local.GameHighScoreEntity
import com.example.data.model.Difficulty
import com.example.data.model.GameCategoryFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameDataProviderTest {

    @Test
    fun tokenizeWord_splitsIntoUppercaseEnglishLetters() {
        assertEquals(listOf("C", "A", "T"), GameDataProvider.tokenizeWord("cat"))
        assertEquals(listOf("A", "P", "P", "L", "E"), GameDataProvider.tokenizeWord(" Apple! "))
    }

    @Test
    fun buildMemoryDeck_returnsEvenMatchedPairsAcrossTopicsAndDifficulties() {
        val expectedCounts = mapOf(
            Difficulty.EASY to 8,
            Difficulty.MEDIUM to 12,
            Difficulty.HARD to 16
        )

        for (category in listOf(GameCategoryFilter.ALL, GameCategoryFilter.ALPHABET, GameCategoryFilter.FOOD_DRINKS)) {
            for ((difficulty, expectedSize) in expectedCounts) {
                val deck = GameDataProvider.buildMemoryDeck(category, difficulty)
                assertEquals(
                    "Deck size mismatch for $category/$difficulty",
                    expectedSize,
                    deck.size
                )
                val pairCounts = deck.groupingBy { it.pairKey }.eachCount()
                assertEquals(expectedSize / 2, pairCounts.size)
                assertTrue(pairCounts.values.all { it == 2 })
            }
        }
    }

    @Test
    fun buildScrambleWords_returnsNonEmptyValidEnglishWords() {
        for (category in GameCategoryFilter.entries) {
            val words = GameDataProvider.buildScrambleWords(category, Difficulty.MEDIUM)
            assertTrue("Expected scramble words for $category", words.isNotEmpty())
            words.forEach { word ->
                assertTrue(word.targetWord.isNotBlank())
                assertEquals(word.targetWord.length, word.tokens.size)
                assertTrue(word.hint.isNotBlank())
            }
        }
    }

    @Test
    fun buildFillBlankRounds_containsBlankAndMatchesDifficultyCount() {
        for (category in GameCategoryFilter.entries) {
            for (difficulty in Difficulty.entries) {
                val rounds = GameDataProvider.buildFillBlankRounds(category, difficulty)
                assertEquals(difficulty.rounds, rounds.size)
                rounds.forEach { round ->
                    assertTrue(round.sentenceTemplate.contains("___"))
                    assertTrue(round.answer.isNotBlank())
                    assertEquals(3, round.distractors.size)
                }
            }
        }
    }

    @Test
    fun buildOddOneOutRounds_returnsValidGroupAndIntruder() {
        for (category in GameCategoryFilter.entries) {
            for (difficulty in Difficulty.entries) {
                val rounds = GameDataProvider.buildOddOneOutRounds(category, difficulty)
                assertEquals(difficulty.rounds, rounds.size)
                val expectedItems = difficulty.optionCount.coerceIn(3, 4)
                rounds.forEach { round ->
                    assertEquals(expectedItems, round.items.size)
                    assertTrue(round.oddIndex in round.items.indices)
                    val oddCategory = round.items[round.oddIndex].category
                    val others = round.items.filterIndexed { index, _ -> index != round.oddIndex }
                    assertEquals(1, others.map { it.category }.toSet().size)
                    assertNotEquals(oddCategory, others.first().category)
                }
            }
        }
    }

    @Test
    fun gameHighScoreKeyFor_isUniquePerGameAndDifficulty() {
        val k1 = GameHighScoreEntity.keyFor("memory_match", "en", "easy")
        val k2 = GameHighScoreEntity.keyFor("memory_match", "en", "hard")
        val k3 = GameHighScoreEntity.keyFor("word_scramble", "en", "easy")
        assertEquals(3, setOf(k1, k2, k3).size)
    }
}
