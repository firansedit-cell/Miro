package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.GameDataProvider
import com.example.data.model.Difficulty
import com.example.data.model.GameCategoryFilter
import com.example.data.model.GameType
import com.example.ui.components.LessonIllustration

@Composable
fun FillBlankGamePlayer(
    keyNonce: Int,
    category: GameCategoryFilter,
    difficulty: Difficulty,
    previousBest: Int,
    onSpeak: (String, Float?) -> Unit,
    onComplete: (Int, Int, Int, (Int) -> Unit) -> Unit,
    onPlayAgain: () -> Unit,
    onNextChallenge: () -> Unit,
    onExit: () -> Unit
) {
    val accent = Color(GameType.FILL_BLANK.accentHex)
    val rounds = remember(keyNonce, category, difficulty) {
        GameDataProvider.buildFillBlankRounds(category, difficulty)
    }

    var currentIndex by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var selectedAnswer by remember(keyNonce, category, difficulty) { mutableStateOf<String?>(null) }
    var score by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var streak by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var bestStreak by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var finished by remember(keyNonce, category, difficulty) { mutableStateOf(false) }
    var starsEarned by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }

    val round = rounds.getOrNull(currentIndex)
    val options = remember(round, difficulty) {
        if (round == null) emptyList()
        else {
            val distractors = round.distractors.take((difficulty.optionCount - 1).coerceAtLeast(1))
            (listOf(round.answer) + distractors).shuffled()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (finished || round == null) {
            GameResultsCard(
                gameTitle = GameType.FILL_BLANK.title,
                category = category,
                difficulty = difficulty,
                score = score,
                maxScore = rounds.size,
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
            title = GameType.FILL_BLANK.title,
            accentColor = accent,
            currentRound = currentIndex + 1,
            totalRounds = rounds.size,
            score = score,
            streak = streak,
            onExit = onExit
        )

        val displayedSentence = if (selectedAnswer != null) {
            round.sentenceTemplate.replace("___", round.answer)
        } else {
            round.sentenceTemplate.replace("___", "______")
        }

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
                if (round.illustrationKey != null) {
                    LessonIllustration(
                        key = round.illustrationKey,
                        contentDescriptionText = "Sentence clue illustration",
                        size = 80.dp,
                        colorHex = round.colorHex
                    )
                }
                Text(
                    text = displayedSentence,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Hint: ${round.hint}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                val state = when {
                    selectedAnswer == null -> OptionVisualState.DEFAULT
                    option == round.answer -> OptionVisualState.CORRECT
                    option == selectedAnswer -> OptionVisualState.WRONG
                    else -> OptionVisualState.DIMMED
                }
                GameOptionButton(
                    text = option,
                    state = state,
                    accentColor = accent,
                    enabled = selectedAnswer == null,
                    onClick = {
                        selectedAnswer = option
                        val fullSentence = round.sentenceTemplate.replace("___", round.answer)
                        if (option == round.answer) {
                            score++
                            streak++
                            if (streak > bestStreak) bestStreak = streak
                        } else {
                            streak = 0
                        }
                        onSpeak(fullSentence, 0.92f)
                    },
                    modifier = Modifier.testTag("fill_blank_option_$option")
                )
            }
        }

        val isCorrect = selectedAnswer?.let { it == round.answer }
        GameFeedbackBanner(
            isCorrect = isCorrect,
            correctExplanation = round.sentenceTemplate.replace("___", round.answer)
        )

        if (selectedAnswer != null) {
            Button(
                onClick = {
                    if (currentIndex + 1 >= rounds.size) {
                        finished = true
                        onComplete(score, rounds.size, bestStreak) { stars ->
                            starsEarned = stars
                        }
                    } else {
                        currentIndex++
                        selectedAnswer = null
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("fill_blank_next_button")
            ) {
                Text(
                    text = if (currentIndex + 1 >= rounds.size) "See Results" else "Next Sentence",
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
