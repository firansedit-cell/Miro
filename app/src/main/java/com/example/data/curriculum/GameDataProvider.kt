package com.example.data.curriculum

import com.example.data.model.Difficulty
import com.example.data.model.GameCategoryFilter
import com.example.data.model.LessonCategory
import com.example.data.model.LessonItem

data class MemoryCard(
    val cardId: String,
    val pairKey: String,
    val label: String,
    val subLabel: String? = null,
    val illustrationKey: String? = null,
    val colorHex: Long? = null,
    val speakText: String? = null
)

data class ScrambleWord(
    val id: String,
    val targetWord: String,
    val tokens: List<String>,
    val hint: String,
    val illustrationKey: String? = null,
    val colorHex: Long? = null,
    val speakText: String
)

data class FillBlankRound(
    val category: GameCategoryFilter,
    val sentenceTemplate: String,
    val answer: String,
    val distractors: List<String>,
    val illustrationKey: String? = null,
    val colorHex: Long? = null,
    val hint: String
)

data class OddOneOutRound(
    val groupName: String,
    val items: List<LessonItem>,
    val oddIndex: Int,
    val oddItemCategory: String
) {
    val explanation: String
        get() = "${items[oddIndex].english} belongs to $oddItemCategory, while the others are $groupName."
}

object GameDataProvider {

    fun itemsForCategory(category: GameCategoryFilter): List<LessonItem> = when (category) {
        GameCategoryFilter.ALL -> CoreVocabularyMore.allLessons
        GameCategoryFilter.ALPHABET -> emptyList()
        else -> CoreVocabularyMore.allLessons.filter { it.category in category.lessonCategories }
    }

    fun tokenizeWord(word: String): List<String> =
        word.trim().filter { it.isLetter() }.map { it.uppercaseChar().toString() }

    fun buildMemoryDeck(
        category: GameCategoryFilter,
        difficulty: Difficulty
    ): List<MemoryCard> {
        val pairCount = when (difficulty) {
            Difficulty.EASY -> 4
            Difficulty.MEDIUM -> 6
            Difficulty.HARD -> 8
        }

        if (category == GameCategoryFilter.ALPHABET) {
            val chosen = EnglishCurriculum.letters.shuffled().take(pairCount)
            return chosen.flatMap { letter ->
                listOf(
                    MemoryCard(
                        cardId = "${letter.upper}_upper",
                        pairKey = letter.upper,
                        label = letter.upper,
                        subLabel = letter.phoneticName,
                        colorHex = letter.colorHex,
                        speakText = letter.upper
                    ),
                    MemoryCard(
                        cardId = "${letter.upper}_word",
                        pairKey = letter.upper,
                        label = letter.exampleWord,
                        subLabel = letter.lower,
                        illustrationKey = letter.illustrationKey,
                        colorHex = letter.colorHex,
                        speakText = letter.exampleWord
                    )
                )
            }.shuffled()
        }

        val pool = itemsForCategory(category).ifEmpty { CoreVocabularyMore.allLessons }
        val chosen = pool.shuffled().take(pairCount)
        return chosen.flatMap { item ->
            listOf(
                MemoryCard(
                    cardId = "${item.id}_word",
                    pairKey = item.id,
                    label = item.english,
                    subLabel = item.displayPhonetic,
                    colorHex = item.colorHex,
                    speakText = item.english
                ),
                MemoryCard(
                    cardId = "${item.id}_visual",
                    pairKey = item.id,
                    label = "",
                    illustrationKey = item.illustrationKey,
                    colorHex = item.colorHex,
                    speakText = item.english
                )
            )
        }.shuffled()
    }

    fun buildScrambleWords(
        category: GameCategoryFilter,
        difficulty: Difficulty
    ): List<ScrambleWord> {
        val maxLen = when (difficulty) {
            Difficulty.EASY -> 5
            Difficulty.MEDIUM -> 7
            Difficulty.HARD -> 12
        }
        val pool = (itemsForCategory(category).ifEmpty { CoreVocabularyMore.allLessons })
            .filter { item ->
                val lettersOnly = item.english.filter { it.isLetter() }
                lettersOnly.length in 3..maxLen && !item.english.contains(' ')
            }
            .ifEmpty { CoreVocabularyMore.allLessons.filter { !it.english.contains(' ') && it.english.length in 3..9 } }

        return pool.shuffled().take(difficulty.rounds).map { item ->
            val tokens = tokenizeWord(item.english)
            val scrambled = if (tokens.toSet().size > 1) {
                var attempt = tokens.shuffled()
                var tries = 0
                while (attempt == tokens && tries < 6) {
                    attempt = tokens.shuffled()
                    tries++
                }
                attempt
            } else tokens

            ScrambleWord(
                id = item.id,
                targetWord = tokens.joinToString(""),
                tokens = scrambled,
                hint = "${item.category.title} · /${item.displayPhonetic}/",
                illustrationKey = item.illustrationKey,
                colorHex = item.colorHex,
                speakText = item.english
            )
        }
    }

    fun buildFillBlankRounds(
        category: GameCategoryFilter,
        difficulty: Difficulty
    ): List<FillBlankRound> {
        val all = listOf(
            FillBlankRound(GameCategoryFilter.FOOD_DRINKS, "I eat a fresh ___ every morning.", "apple", listOf("chair", "bus", "moon"), "apple", null, "A crisp red or green fruit"),
            FillBlankRound(GameCategoryFilter.FOOD_DRINKS, "Could I have a glass of ___, please?", "water", listOf("book", "hat", "star"), "water", null, "Clear drink we need every day"),
            FillBlankRound(GameCategoryFilter.FOOD_DRINKS, "We bought warm ___ from the bakery.", "bread", listOf("pen", "lion", "rain"), "bread", null, "Baked loaf food"),
            FillBlankRound(GameCategoryFilter.NATURE_LIFE, "The ___ rises in the east every morning.", "sun", listOf("cup", "egg", "car"), "sun", null, "Bright star in the daytime sky"),
            FillBlankRound(GameCategoryFilter.NATURE_LIFE, "The ___ sleeps near the sunny window.", "cat", listOf("fork", "shoe", "desk"), "cat", null, "Small pet that purrs"),
            FillBlankRound(GameCategoryFilter.NATURE_LIFE, "I love listening to the ___ outside.", "rain", listOf("table", "shirt", "milk"), "rain", null, "Water falling from clouds"),
            FillBlankRound(GameCategoryFilter.DAILY, "___! How is your day going?", "Hello", listOf("Table", "Apple", "Chair"), "wave", null, "Friendly greeting"),
            FillBlankRound(GameCategoryFilter.DAILY, "Could you repeat that, ___?", "please", listOf("fast", "blue", "cold"), "wave", null, "Polite request word"),
            FillBlankRound(GameCategoryFilter.DAILY, "The ___ explained the grammar clearly.", "teacher", listOf("banana", "river", "jacket"), "school", null, "Person who leads a class"),
            FillBlankRound(GameCategoryFilter.DAILY, "I finished reading a great ___ last night.", "book", listOf("soup", "road", "wind"), "book", null, "Object with pages to read"),
            FillBlankRound(GameCategoryFilter.NUMBERS_COLORS, "The clear summer sky is ___.", "blue", listOf("seven", "bread", "horse"), "color", 0xFF2563EB, "Color of the ocean"),
            FillBlankRound(GameCategoryFilter.NUMBERS_COLORS, "There are ___ days in a week.", "seven", listOf("green", "three", "twelve"), "number", null, "Count from Monday to Sunday"),
            FillBlankRound(GameCategoryFilter.NUMBERS_COLORS, "A calendar year has ___ months.", "twelve", listOf("five", "purple", "chair"), "number", null, "January through December"),
            FillBlankRound(GameCategoryFilter.NUMBERS_COLORS, "Fresh park grass is bright ___.", "green", listOf("nine", "milk", "boat"), "color", 0xFF059669, "Color of leaves and grass"),
            FillBlankRound(GameCategoryFilter.DAILY, "The ___ arrives every ten minutes.", "bus", listOf("egg", "flower", "music"), "bus", null, "Public transport vehicle"),
            FillBlankRound(GameCategoryFilter.DAILY, "Bring an ___ if it looks cloudy.", "umbrella", listOf("orange", "pencil", "friend"), "umbrella", null, "Keeps you dry in the rain")
        )

        val matched = if (category == GameCategoryFilter.ALL || category == GameCategoryFilter.ALPHABET) {
            all
        } else {
            all.filter { it.category == category }.ifEmpty { all }
        }
        return (matched + all.filterNot { it in matched }).take(difficulty.rounds).shuffled()
    }

    fun buildOddOneOutRounds(
        category: GameCategoryFilter,
        difficulty: Difficulty
    ): List<OddOneOutRound> {
        val groupCategories = listOf(
            LessonCategory.ANIMALS,
            LessonCategory.FRUITS,
            LessonCategory.VEGETABLES,
            LessonCategory.FOOD,
            LessonCategory.COLORS,
            LessonCategory.NUMBERS,
            LessonCategory.TRANSPORTATION,
            LessonCategory.NATURE,
            LessonCategory.SCHOOL
        ).filter { cat ->
            category == GameCategoryFilter.ALL || category == GameCategoryFilter.ALPHABET || cat in category.lessonCategories
        }.ifEmpty { LessonCategory.entries }

        val targetCount = difficulty.rounds
        val itemsPerRound = difficulty.optionCount.coerceIn(3, 4)

        return (0 until targetCount).mapNotNull { index ->
            val mainCategory = groupCategories[index % groupCategories.size]
            val mainItems = CoreVocabularyMore.allLessons.filter { it.category == mainCategory }
            if (mainItems.size < itemsPerRound - 1) return@mapNotNull null

            val oddCategory = LessonCategory.entries.filter { it != mainCategory }.random()
            val oddItem = CoreVocabularyMore.allLessons.filter { it.category == oddCategory }.randomOrNull()
                ?: return@mapNotNull null

            val chosenMain = mainItems.shuffled().take(itemsPerRound - 1)
            val combined = (chosenMain + oddItem).shuffled()
            val oddIdx = combined.indexOfFirst { it.id == oddItem.id }

            OddOneOutRound(
                groupName = mainCategory.title,
                items = combined,
                oddIndex = oddIdx,
                oddItemCategory = oddCategory.title
            )
        }
    }
}
