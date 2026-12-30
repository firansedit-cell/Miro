package com.example.data.curriculum

import com.example.data.local.LessonProgressEntity
import com.example.data.model.LessonCategory
import com.example.data.model.LessonItem

/**
 * Structured English learning tracks inside MIRO.
 */
enum class LearningTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentHex: Long
) {
    FOUNDATIONS(
        id = "beginner",
        title = "Foundations",
        subtitle = "Greetings, numbers, colors, family & essentials",
        accentHex = 0xFF059669
    ),
    EVERYDAY_ENGLISH(
        id = "everyday_phrases",
        title = "Everyday English",
        subtitle = "Food, travel, work, nature & natural sentences",
        accentHex = 0xFF1D4ED8
    ),
    REVIEW(
        id = "review",
        title = "Smart Review",
        subtitle = "Focus on words you haven't mastered yet",
        accentHex = 0xFFD97706
    )
}

data class TrackProgress(
    val track: LearningTrack,
    val totalItems: Int,
    val masteredItems: Int,
    val practicedItems: Int
) {
    val masteryFraction: Float
        get() = (masteredItems.toFloat() / totalItems.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class UsefulPhrase(
    val id: String,
    val category: String,
    val text: String,
    val phonetic: String,
    val contextTip: String
)

object EverydayPhrasesContent {
    val phrases: List<UsefulPhrase> = listOf(
        UsefulPhrase("ph_1", "Greetings", "Nice to meet you!", "nise too meet yoo", "Use when introducing yourself to someone new."),
        UsefulPhrase("ph_2", "Greetings", "How is your day going?", "how iz yor day go-ing", "Friendly, natural alternative to 'How are you?'."),
        UsefulPhrase("ph_3", "Clarifying", "Could you speak a little slower, please?", "kood yoo speek a lit-ul slo-er pleez", "Polite way to ask someone to slow down."),
        UsefulPhrase("ph_4", "Clarifying", "What does this word mean?", "wut duz this wurd meen", "Great question when reading or listening."),
        UsefulPhrase("ph_5", "Daily Life", "I'm on my way.", "ime on my way", "Common phrase when heading to meet someone."),
        UsefulPhrase("ph_6", "Daily Life", "Could I have the bill, please?", "kood eye hav the bil pleez", "Polite request at a café or restaurant."),
        UsefulPhrase("ph_7", "Politeness", "Thank you for taking the time.", "thank yoo for tay-king the time", "Warm way to show appreciation at work or school."),
        UsefulPhrase("ph_8", "Confidence", "Let me think for a second.", "let mee think for a sek-und", "Buys time naturally during a conversation.")
    )
}

object LearningPaths {

    private val foundationCategories = setOf(
        LessonCategory.GREETINGS,
        LessonCategory.NUMBERS,
        LessonCategory.COLORS,
        LessonCategory.FAMILY,
        LessonCategory.BODY
    )

    private val everydayCategories = setOf(
        LessonCategory.FOOD,
        LessonCategory.FRUITS,
        LessonCategory.VEGETABLES,
        LessonCategory.ANIMALS,
        LessonCategory.NATURE,
        LessonCategory.SCHOOL,
        LessonCategory.EVERYDAY_OBJECTS,
        LessonCategory.TRANSPORTATION,
        LessonCategory.VOCABULARY
    )

    fun itemsForTrack(
        track: LearningTrack,
        allLessons: List<LessonItem> = CoreVocabularyMore.allLessons,
        progressList: List<LessonProgressEntity> = emptyList()
    ): List<LessonItem> {
        val progressById = progressList.associateBy { it.itemId }
        return when (track) {
            LearningTrack.FOUNDATIONS ->
                allLessons.filter { it.category in foundationCategories }
            LearningTrack.EVERYDAY_ENGLISH ->
                allLessons
                    .filter { it.category in everydayCategories }
                    .sortedByDescending { if (it.exampleSentence.isNotBlank()) 1 else 0 }
            LearningTrack.REVIEW -> {
                val startedNotMastered = allLessons.filter { item ->
                    val entry = progressById[item.id]
                    entry != null && !entry.mastered && entry.listenCount > 0
                }
                val unmasteredStarter = allLessons.filter { item ->
                    val entry = progressById[item.id]
                    entry == null || !entry.mastered
                }
                (startedNotMastered + unmasteredStarter).distinctBy { it.id }.take(24)
            }
        }
    }

    fun progressForTrack(
        track: LearningTrack,
        progressList: List<LessonProgressEntity>,
        allLessons: List<LessonItem> = CoreVocabularyMore.allLessons
    ): TrackProgress {
        val items = itemsForTrack(track, allLessons, progressList)
        val byId = progressList.associateBy { it.itemId }
        val mastered = items.count { byId[it.id]?.mastered == true }
        val practiced = items.count { (byId[it.id]?.listenCount ?: 0) > 0 }
        return TrackProgress(
            track = track,
            totalItems = items.size,
            masteredItems = mastered,
            practicedItems = practiced
        )
    }

    fun nextSuggestedItem(
        progressList: List<LessonProgressEntity>,
        allLessons: List<LessonItem> = CoreVocabularyMore.allLessons
    ): LessonItem? {
        val byId = progressList.associateBy { it.itemId }
        return allLessons.firstOrNull { byId[it.id]?.mastered != true } ?: allLessons.firstOrNull()
    }
}
