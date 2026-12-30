package com.example.data.model

enum class LessonCategory(
    val id: String,
    val title: String,
    val iconKey: String,
    val accentHex: Long
) {
    GREETINGS("greetings", "Greetings", "wave", 0xFF0891B2),
    VOCABULARY("vocab", "Daily Words", "star", 0xFF1D4ED8),
    NUMBERS("numbers", "Numbers", "number", 0xFF2563EB),
    COLORS("colors", "Colors", "color", 0xFF6D28D9),
    FAMILY("family", "Family", "family", 0xFFBE185D),
    BODY("body", "Body Parts", "hand", 0xFF0E7490),
    ANIMALS("animals", "Animals", "cat", 0xFFD97706),
    FRUITS("fruits", "Fruits", "apple", 0xFFDC2626),
    VEGETABLES("vegetables", "Vegetables", "carrot", 0xFF059669),
    FOOD("food", "Food & Drink", "bread", 0xFFC2410C),
    EVERYDAY_OBJECTS("objects", "Everyday Objects", "cup", 0xFF4338CA),
    TRANSPORTATION("transport", "Transportation", "bus", 0xFF0284C7),
    NATURE("nature", "Nature", "sun", 0xFF15803D),
    SCHOOL("school", "Education", "book", 0xFF7C3AED)
}

data class LessonItem(
    val id: String,
    val category: LessonCategory,
    val english: String,
    val phonetic: String = "",
    val illustrationKey: String = "star",
    val colorHex: Long? = null,
    val numberValue: Int? = null,
    val exampleSentence: String = ""
) {
    val displayPhonetic: String
        get() = phonetic.ifBlank { english }
}

data class EnglishLetter(
    val upper: String,
    val lower: String,
    val phoneticName: String,
    val soundHint: String,
    val exampleWord: String,
    val illustrationKey: String,
    val colorHex: Long
)

enum class GameCategoryFilter(
    val id: String,
    val label: String,
    val accentHex: Long,
    val lessonCategories: List<LessonCategory>
) {
    ALL(
        id = "brain_mix",
        label = "All Topics",
        accentHex = 0xFF1D4ED8,
        lessonCategories = LessonCategory.entries.toList()
    ),
    DAILY(
        id = "greetings_daily",
        label = "Daily English",
        accentHex = 0xFF0891B2,
        lessonCategories = listOf(LessonCategory.GREETINGS, LessonCategory.FAMILY, LessonCategory.VOCABULARY, LessonCategory.SCHOOL)
    ),
    NATURE_LIFE(
        id = "animals_nature",
        label = "Animals & Nature",
        accentHex = 0xFF059669,
        lessonCategories = listOf(LessonCategory.ANIMALS, LessonCategory.NATURE)
    ),
    FOOD_DRINKS(
        id = "food_drinks",
        label = "Food & Drink",
        accentHex = 0xFFC2410C,
        lessonCategories = listOf(LessonCategory.FOOD, LessonCategory.FRUITS, LessonCategory.VEGETABLES)
    ),
    NUMBERS_COLORS(
        id = "numbers_colors",
        label = "Numbers & Colors",
        accentHex = 0xFF6D28D9,
        lessonCategories = listOf(LessonCategory.NUMBERS, LessonCategory.COLORS)
    ),
    ALPHABET(
        id = "alphabet_letters",
        label = "Alphabet & Phonics",
        accentHex = 0xFFD97706,
        lessonCategories = emptyList()
    )
}

enum class GameType(
    val id: String,
    val title: String,
    val description: String,
    val accentHex: Long,
    val iconKey: String,
    val isMindGame: Boolean = false
) {
    MEMORY_MATCH(
        id = "memory_match",
        title = "Memory Match",
        description = "Flip cards and pair matching English words with visuals or phonics.",
        accentHex = 0xFF6D28D9,
        iconKey = "memory",
        isMindGame = true
    ),
    WORD_SCRAMBLE(
        id = "word_scramble",
        title = "Word Builder",
        description = "Unscramble letter tiles to spell core English vocabulary accurately.",
        accentHex = 0xFF0891B2,
        iconKey = "scramble",
        isMindGame = true
    ),
    SPEED_ROUND(
        id = "speed_round",
        title = "Speed Round",
        description = "Beat the clock and build accuracy streaks under pressure.",
        accentHex = 0xFFDC2626,
        iconKey = "speed",
        isMindGame = true
    ),
    FILL_BLANK(
        id = "fill_blank",
        title = "Fill the Blank",
        description = "Choose the best word to complete natural English sentences.",
        accentHex = 0xFF1D4ED8,
        iconKey = "blank",
        isMindGame = true
    ),
    ODD_ONE_OUT(
        id = "odd_one_out",
        title = "Odd One Out",
        description = "Identify which word does not belong in the semantic group.",
        accentHex = 0xFFD97706,
        iconKey = "odd",
        isMindGame = true
    ),
    PICTURE_MATCH(
        id = "picture_match",
        title = "Visual Match",
        description = "Connect visual cues directly with the right English word.",
        accentHex = 0xFFD97706,
        iconKey = "image"
    ),
    LETTER_RECOG(
        id = "letter_recog",
        title = "Phonics Finder",
        description = "Practice letter names, sounds, and starting words from A to Z.",
        accentHex = 0xFF059669,
        iconKey = "abc"
    ),
    LISTEN_CHOOSE(
        id = "listen_choose",
        title = "Listen & Choose",
        description = "Hear spoken English clearly and select the matching word.",
        accentHex = 0xFF2563EB,
        iconKey = "volume"
    ),
    NUMBER_CHALLENGE(
        id = "number_challenge",
        title = "Number Count",
        description = "Count visual icons and match the correct English number word.",
        accentHex = 0xFF6D28D9,
        iconKey = "number"
    ),
    COLOR_RECOG(
        id = "color_recog",
        title = "Color Match",
        description = "Pair color swatches with their English names.",
        accentHex = 0xFFDC2626,
        iconKey = "color"
    )
}

enum class Difficulty(
    val id: String,
    val label: String,
    val rounds: Int,
    val optionCount: Int,
    val starBonus: Int
) {
    EASY("easy", "Easy", rounds = 5, optionCount = 2, starBonus = 1),
    MEDIUM("medium", "Medium", rounds = 6, optionCount = 3, starBonus = 2),
    HARD("hard", "Hard", rounds = 8, optionCount = 4, starBonus = 3)
}

data class GameSessionResult(
    val gameId: String,
    val score: Int,
    val maxScore: Int,
    val starsEarned: Int,
    val timestamp: Long
)
