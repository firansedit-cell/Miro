package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.audio.SpeechUiState
import com.example.data.curriculum.CoreVocabulary
import com.example.data.curriculum.EnglishCurriculum
import com.example.data.curriculum.GameDataProvider
import com.example.data.model.Difficulty
import com.example.data.model.GameCategoryFilter
import com.example.data.model.GameType
import com.example.ui.components.LessonIllustration
import com.example.ui.components.SpeakerIconButton
import kotlinx.coroutines.delay

private data class QuizOption(
    val id: String,
    val label: String,
    val subLabel: String? = null
)

private data class QuizQuestion(
    val promptTitle: String,
    val promptSubtitle: String? = null,
    val speakText: String,
    val illustrationKey: String? = null,
    val colorHex: Long? = null,
    val numberValue: Int? = null,
    val displayGlyph: String? = null,
    val options: List<QuizOption>,
    val correctId: String,
    val explanation: String
)

private fun buildQuizQuestions(
    gameType: GameType,
    category: GameCategoryFilter,
    difficulty: Difficulty
): List<QuizQuestion> {
    val optionCount = difficulty.optionCount.coerceIn(2, 4)
    return when (gameType) {
        GameType.LETTER_RECOG -> {
            val all = EnglishCurriculum.letters
            all.shuffled().take(difficulty.rounds).map { target ->
                val distractors = all.filter { it.upper != target.upper }.shuffled().take(optionCount - 1)
                QuizQuestion(
                    promptTitle = "Which word starts with \"${target.upper}\"?",
                    promptSubtitle = "Sound hint: ${target.soundHint}",
                    speakText = "${target.upper}. ${target.exampleWord}",
                    displayGlyph = "${target.upper}${target.lower}",
                    colorHex = target.colorHex,
                    options = (listOf(target) + distractors).shuffled().map {
                        QuizOption(it.upper, it.exampleWord, "/${it.phoneticName}/")
                    },
                    correctId = target.upper,
                    explanation = "${target.upper} is for ${target.exampleWord} (${target.soundHint})."
                )
            }
        }
        GameType.NUMBER_CHALLENGE -> {
            val pool = CoreVocabulary.numbers
            pool.shuffled().take(difficulty.rounds).map { target ->
                val distractors = pool.filter { it.id != target.id }.shuffled().take(optionCount - 1)
                QuizQuestion(
                    promptTitle = "Which English word matches this number?",
                    speakText = target.english,
                    illustrationKey = "number",
                    numberValue = target.numberValue,
                    options = (listOf(target) + distractors).shuffled().map {
                        QuizOption(it.id, it.english, it.numberValue?.toString())
                    },
                    correctId = target.id,
                    explanation = "${target.numberValue ?: ""} is spelled \"${target.english}\"."
                )
            }
        }
        GameType.COLOR_RECOG -> {
            val pool = CoreVocabulary.colors
            pool.shuffled().take(difficulty.rounds).map { target ->
                val distractors = pool.filter { it.id != target.id }.shuffled().take(optionCount - 1)
                QuizQuestion(
                    promptTitle = "Identify this color in English",
                    speakText = target.english,
                    illustrationKey = "color",
                    colorHex = target.colorHex,
                    options = (listOf(target) + distractors).shuffled().map {
                        QuizOption(it.id, it.english)
                    },
                    correctId = target.id,
                    explanation = "That swatch is ${target.english}."
                )
            }
        }
        GameType.LISTEN_CHOOSE -> {
            val pool = GameDataProvider.itemsForCategory(category).ifEmpty { CoreVocabulary.greetings + CoreVocabulary.colors }
            pool.shuffled().take(difficulty.rounds).map { target ->
                val distractors = pool.filter { it.id != target.id }.shuffled().take(optionCount - 1)
                QuizQuestion(
                    promptTitle = "Listen carefully and choose the matching word",
                    promptSubtitle = "Hint: /${target.displayPhonetic}/ · ${target.category.title}",
                    speakText = target.english,
                    options = (listOf(target) + distractors).shuffled().map {
                        QuizOption(it.id, it.english)
                    },
                    correctId = target.id,
                    explanation = "The spoken word was \"${target.english}\"."
                )
            }
        }
        else -> {
            val pool = GameDataProvider.itemsForCategory(category).ifEmpty { CoreVocabulary.greetings + CoreVocabulary.colors }
            pool.shuffled().take(difficulty.rounds).map { target ->
                val distractors = pool.filter { it.id != target.id }.shuffled().take(optionCount - 1)
                QuizQuestion(
                    promptTitle = "Match the visual with the right English word",
                    speakText = target.english,
                    illustrationKey = target.illustrationKey,
                    colorHex = target.colorHex,
                    numberValue = target.numberValue,
                    options = (listOf(target) + distractors).shuffled().map {
                        QuizOption(it.id, it.english, it.category.title)
                    },
                    correctId = target.id,
                    explanation = "This represents \"${target.english}\" (${target.category.title})."
                )
            }
        }
    }
}

@Composable
fun MultipleChoiceGamePlayer(
    keyNonce: Int,
    gameType: GameType,
    category: GameCategoryFilter,
    difficulty: Difficulty,
    previousBest: Int,
    speechState: SpeechUiState,
    onSpeak: (String, Float?) -> Unit,
    onComplete: (Int, Int, Int, (Int) -> Unit) -> Unit,
    onPlayAgain: () -> Unit,
    onNextChallenge: () -> Unit,
    onExit: () -> Unit
) {
    val accent = Color(gameType.accentHex)
    val questions = remember(keyNonce, gameType, category, difficulty) {
        buildQuizQuestions(gameType, category, difficulty)
    }

    var currentIndex by remember(keyNonce, gameType, category, difficulty) { mutableIntStateOf(0) }
    var selectedId by remember(keyNonce, gameType, category, difficulty) { mutableStateOf<String?>(null) }
    var score by remember(keyNonce, gameType, category, difficulty) { mutableIntStateOf(0) }
    var streak by remember(keyNonce, gameType, category, difficulty) { mutableIntStateOf(0) }
    var bestStreak by remember(keyNonce, gameType, category, difficulty) { mutableIntStateOf(0) }
    var finished by remember(keyNonce, gameType, category, difficulty) { mutableStateOf(false) }
    var starsEarned by remember(keyNonce, gameType, category, difficulty) { mutableIntStateOf(0) }

    val question = questions.getOrNull(currentIndex)

    LaunchedEffect(currentIndex, keyNonce, gameType) {
        if (question != null && gameType == GameType.LISTEN_CHOOSE && speechState.englishStatus.hasNativeVoice) {
            delay(250)
            onSpeak(question.speakText, 0.90f)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (finished || question == null) {
            GameResultsCard(
                gameTitle = gameType.title,
                category = category,
                difficulty = difficulty,
                score = score,
                maxScore = questions.size,
                bestStreak = bestStreak,
                starsEarned = starsEarned,
                previousBest = previousBest,
                accentColor = accent,
                onPlayAgain = onPlayAgain,
                onNextChallenge = onNextChallenge,
                onBackToHub = onExit
            )
            return@Column
        }

        GameTopBar(
            title = gameType.title,
            accentColor = accent,
            currentRound = currentIndex + 1,
            totalRounds = questions.size,
            score = score,
            streak = streak,
            onExit = onExit
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (question.displayGlyph != null) {
                    val glyphBg = Color(question.colorHex ?: gameType.accentHex).copy(alpha = 0.14f)
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(glyphBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = question.displayGlyph,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(question.colorHex ?: gameType.accentHex)
                        )
                    }
                } else if (question.illustrationKey != null) {
                    LessonIllustration(
                        key = question.illustrationKey,
                        contentDescriptionText = question.promptTitle,
                        size = 96.dp,
                        colorHex = question.colorHex,
                        numberValue = question.numberValue
                    )
                } else {
                    Surface(
                        onClick = { onSpeak(question.speakText, 0.90f) },
                        shape = RoundedCornerShape(20.dp),
                        color = accent.copy(alpha = 0.14f),
                        modifier = Modifier.size(88.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Replay spoken word",
                                tint = accent,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }

                Text(
                    text = question.promptTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                if (!question.promptSubtitle.isNullOrBlank()) {
                    Text(
                        text = question.promptSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                SpeakerIconButton(
                    state = if (speechState.activeKey == question.speakText) speechState.activeState else AudioPlaybackState.IDLE,
                    accentColor = accent,
                    contentDescriptionText = "Listen to pronunciation",
                    onClick = { onSpeak(question.speakText, 0.90f) }
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.options.forEach { option ->
                val state = when {
                    selectedId == null -> OptionVisualState.DEFAULT
                    option.id == question.correctId -> OptionVisualState.CORRECT
                    option.id == selectedId -> OptionVisualState.WRONG
                    else -> OptionVisualState.DIMMED
                }
                GameOptionButton(
                    text = option.label,
                    subText = option.subLabel,
                    state = state,
                    accentColor = accent,
                    enabled = selectedId == null,
                    onClick = {
                        selectedId = option.id
                        if (option.id == question.correctId) {
                            score++
                            streak++
                            if (streak > bestStreak) bestStreak = streak
                        } else {
                            streak = 0
                        }
                    },
                    modifier = Modifier.testTag("quiz_option_${option.id}")
                )
            }
        }

        val isCorrect = selectedId?.let { it == question.correctId }
        GameFeedbackBanner(
            isCorrect = isCorrect,
            correctExplanation = question.explanation
        )

        if (selectedId != null) {
            Button(
                onClick = {
                    if (currentIndex + 1 >= questions.size) {
                        finished = true
                        onComplete(score, questions.size, bestStreak) { stars ->
                            starsEarned = stars
                        }
                    } else {
                        currentIndex++
                        selectedId = null
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("quiz_next_button")
            ) {
                Text(
                    text = if (currentIndex + 1 >= questions.size) "See Results" else "Next Question",
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
