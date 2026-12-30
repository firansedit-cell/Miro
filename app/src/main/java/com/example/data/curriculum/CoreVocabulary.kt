package com.example.data.curriculum

import com.example.data.model.LessonCategory
import com.example.data.model.LessonItem

object CoreVocabulary {
    val numbers: List<LessonItem> = listOf(
        LessonItem("num_1", LessonCategory.NUMBERS, "One", "wun", "number", numberValue = 1, exampleSentence = "I have one notebook."),
        LessonItem("num_2", LessonCategory.NUMBERS, "Two", "too", "number", numberValue = 2, exampleSentence = "We need two tickets."),
        LessonItem("num_3", LessonCategory.NUMBERS, "Three", "three", "number", numberValue = 3, exampleSentence = "Three apples are on the table."),
        LessonItem("num_4", LessonCategory.NUMBERS, "Four", "for", "number", numberValue = 4, exampleSentence = "There are four seasons in a year."),
        LessonItem("num_5", LessonCategory.NUMBERS, "Five", "five", "number", numberValue = 5, exampleSentence = "Five minutes until we start."),
        LessonItem("num_6", LessonCategory.NUMBERS, "Six", "six", "number", numberValue = 6, exampleSentence = "Please bring six chairs."),
        LessonItem("num_7", LessonCategory.NUMBERS, "Seven", "sev-en", "number", numberValue = 7, exampleSentence = "There are seven days in a week."),
        LessonItem("num_8", LessonCategory.NUMBERS, "Eight", "ayt", "number", numberValue = 8, exampleSentence = "The meeting starts at eight o'clock."),
        LessonItem("num_9", LessonCategory.NUMBERS, "Nine", "nine", "number", numberValue = 9, exampleSentence = "She answered nine questions correctly."),
        LessonItem("num_10", LessonCategory.NUMBERS, "Ten", "ten", "number", numberValue = 10, exampleSentence = "Let's take a ten-minute break."),
        LessonItem("num_11", LessonCategory.NUMBERS, "Eleven", "e-lev-en", "number", numberValue = 11, exampleSentence = "Eleven players are on the field."),
        LessonItem("num_12", LessonCategory.NUMBERS, "Twelve", "twelve", "number", numberValue = 12, exampleSentence = "A year has twelve months."),
        LessonItem("num_13", LessonCategory.NUMBERS, "Thirteen", "thir-teen", "number", numberValue = 13),
        LessonItem("num_14", LessonCategory.NUMBERS, "Fourteen", "four-teen", "number", numberValue = 14),
        LessonItem("num_15", LessonCategory.NUMBERS, "Fifteen", "fif-teen", "number", numberValue = 15, exampleSentence = "It takes fifteen minutes to walk there."),
        LessonItem("num_16", LessonCategory.NUMBERS, "Sixteen", "six-teen", "number", numberValue = 16),
        LessonItem("num_17", LessonCategory.NUMBERS, "Seventeen", "sev-en-teen", "number", numberValue = 17),
        LessonItem("num_18", LessonCategory.NUMBERS, "Eighteen", "eigh-teen", "number", numberValue = 18),
        LessonItem("num_19", LessonCategory.NUMBERS, "Nineteen", "nine-teen", "number", numberValue = 19),
        LessonItem("num_20", LessonCategory.NUMBERS, "Twenty", "twen-ty", "number", numberValue = 20, exampleSentence = "Twenty students joined the class.")
    )

    val colors: List<LessonItem> = listOf(
        LessonItem("col_red", LessonCategory.COLORS, "Red", "red", "color", colorHex = 0xFFDC2626, exampleSentence = "The stop sign is red."),
        LessonItem("col_blue", LessonCategory.COLORS, "Blue", "bloo", "color", colorHex = 0xFF2563EB, exampleSentence = "The sky is clear and blue."),
        LessonItem("col_green", LessonCategory.COLORS, "Green", "green", "color", colorHex = 0xFF059669, exampleSentence = "The park has bright green grass."),
        LessonItem("col_yellow", LessonCategory.COLORS, "Yellow", "yel-oh", "color", colorHex = 0xFFF59E0B, exampleSentence = "She wore a yellow jacket."),
        LessonItem("col_orange", LessonCategory.COLORS, "Orange", "or-inj", "color", colorHex = 0xFFEA580C, exampleSentence = "Carrots are bright orange."),
        LessonItem("col_purple", LessonCategory.COLORS, "Purple", "pur-pul", "color", colorHex = 0xFF7C3AED, exampleSentence = "Purple flowers bloom in spring."),
        LessonItem("col_pink", LessonCategory.COLORS, "Pink", "pink", "color", colorHex = 0xFFEC4899),
        LessonItem("col_brown", LessonCategory.COLORS, "Brown", "brown", "color", colorHex = 0xFF78350F),
        LessonItem("col_black", LessonCategory.COLORS, "Black", "blak", "color", colorHex = 0xFF1E293B),
        LessonItem("col_white", LessonCategory.COLORS, "White", "white", "color", colorHex = 0xFFE2E8F0)
    )

    val family: List<LessonItem> = listOf(
        LessonItem("fam_mother", LessonCategory.FAMILY, "Mother", "mu-ther", "family", exampleSentence = "My mother teaches history."),
        LessonItem("fam_father", LessonCategory.FAMILY, "Father", "fa-ther", "family", exampleSentence = "My father enjoys cooking dinner."),
        LessonItem("fam_sister", LessonCategory.FAMILY, "Sister", "sis-ter", "family", exampleSentence = "My sister lives in another city."),
        LessonItem("fam_brother", LessonCategory.FAMILY, "Brother", "bru-ther", "family", exampleSentence = "My brother plays basketball."),
        LessonItem("fam_baby", LessonCategory.FAMILY, "Baby", "bay-bee", "baby", exampleSentence = "The baby is sleeping peacefully."),
        LessonItem("fam_grandma", LessonCategory.FAMILY, "Grandmother", "grand-mu-ther", "family"),
        LessonItem("fam_grandpa", LessonCategory.FAMILY, "Grandfather", "grand-fa-ther", "family"),
        LessonItem("fam_friend", LessonCategory.FAMILY, "Friend", "frend", "wave", exampleSentence = "She is a close friend of mine.")
    )

    val greetings: List<LessonItem> = listOf(
        LessonItem("gr_hello", LessonCategory.GREETINGS, "Hello", "hel-lo", "wave", exampleSentence = "Hello! How are you today?"),
        LessonItem("gr_morning", LessonCategory.GREETINGS, "Good morning", "good mor-ning", "sun", exampleSentence = "Good morning, everyone!"),
        LessonItem("gr_afternoon", LessonCategory.GREETINGS, "Good afternoon", "good af-ter-noon", "sun", exampleSentence = "Good afternoon, nice to meet you."),
        LessonItem("gr_evening", LessonCategory.GREETINGS, "Good evening", "good eev-ning", "moon", exampleSentence = "Good evening, welcome home."),
        LessonItem("gr_thanks", LessonCategory.GREETINGS, "Thank you", "thank yoo", "heart", exampleSentence = "Thank you very much for your help."),
        LessonItem("gr_please", LessonCategory.GREETINGS, "Please", "pleez", "wave", exampleSentence = "Could you repeat that, please?"),
        LessonItem("gr_sorry", LessonCategory.GREETINGS, "Excuse me", "ik-skyooz mee", "heart", exampleSentence = "Excuse me, could I ask a question?"),
        LessonItem("gr_bye", LessonCategory.GREETINGS, "Goodbye", "good-bye", "wave", exampleSentence = "Goodbye! Have a great day."),
        LessonItem("gr_yes", LessonCategory.GREETINGS, "Of course", "uv kors", "star", exampleSentence = "Of course, I'd be happy to help."),
        LessonItem("gr_no", LessonCategory.GREETINGS, "Not right now", "not rite now", "star", exampleSentence = "Not right now, maybe later.")
    )

    val bodyParts: List<LessonItem> = listOf(
        LessonItem("body_eye", LessonCategory.BODY, "Eye", "eye", "eye"),
        LessonItem("body_ear", LessonCategory.BODY, "Ear", "eer", "ear"),
        LessonItem("body_nose", LessonCategory.BODY, "Nose", "noze", "face"),
        LessonItem("body_mouth", LessonCategory.BODY, "Mouth", "mouth", "face"),
        LessonItem("body_hand", LessonCategory.BODY, "Hand", "hand", "hand"),
        LessonItem("body_foot", LessonCategory.BODY, "Foot", "foot", "walk"),
        LessonItem("body_head", LessonCategory.BODY, "Head", "hed", "face"),
        LessonItem("body_heart", LessonCategory.BODY, "Heart", "hart", "heart")
    )
}
