package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CoreVocabulary
import com.example.data.curriculum.GameDataProvider
import com.example.data.model.Difficulty
import com.example.data.model.GameCategoryFilter
import com.example.data.model.GameType
import com.example.data.model.LessonItem
import com.example.ui.components.LessonIllustration
import com.example.ui.theme.MiranolThemeTokens
import kotlinx.coroutines.delay

private data class SpeedPrompt(
    val target: LessonItem,
    val options: List<LessonItem>
)

@Composable
fun SpeedRoundGamePlayer(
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
    val accent = Color(GameType.SPEED_ROUND.accentHex)
    val tokens = MiranolThemeTokens.colors
    val secondsPerQuestion = when (difficulty) {
        Difficulty.EASY -> 10
        Difficulty.MEDIUM -> 8
        Difficulty.HARD -> 6
    }

    val prompts = remember(keyNonce, category, difficulty) {
        val pool = GameDataProvider.itemsForCategory(category)
            .ifEmpty { CoreVocabulary.greetings + CoreVocabulary.colors + CoreVocabulary.numbers }
        val optCount = difficulty.optionCount.coerceIn(2, 4)
        pool.shuffled().take(difficulty.rounds).map { target ->
            val distractors = pool.filter { it.id != target.id }.shuffled().take(optCount - 1)
            SpeedPrompt(target = target, options = (listOf(target) + distractors).shuffled())
        }
    }

    var currentIndex by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var timeLeft by remember(keyNonce, category, difficulty) { mutableIntStateOf(secondsPerQuestion) }
    var selectedId by remember(keyNonce, category, difficulty) { mutableStateOf<String?>(null) }
    var score by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var streak by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var bestStreak by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var finished by remember(keyNonce, category, difficulty) { mutableStateOf(false) }
    var starsEarned by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }

    val prompt = prompts.getOrNull(currentIndex)

    fun advance() {
        if (currentIndex + 1 >= prompts.size) {
            finished = true
            onComplete(score, prompts.size, bestStreak) { stars ->
                starsEarned = stars
            }
        } else {
            currentIndex++
            selectedId = null
            timeLeft = secondsPerQuestion
        }
    }

    LaunchedEffect(currentIndex, keyNonce, selectedId, finished) {
        if (finished || prompt == null || selectedId != null) return@LaunchedEffect
        timeLeft = secondsPerQuestion
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        streak = 0
        selectedId = "__timeout__"
        delay(650)
        advance()
    }

    LaunchedEffect(selectedId) {
        if (selectedId != null && selectedId != "__timeout__" && !finished) {
            delay(650)
            advance()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (finished || prompt == null) {
            GameResultsCard(
                gameTitle = GameType.SPEED_ROUND.title,
                category = category,
                difficulty = difficulty,
                score = score,
                maxScore = prompts.size,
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
            title = GameType.SPEED_ROUND.title,
            accentColor = accent,
            currentRound = currentIndex + 1,
            totalRounds = prompts.size,
            score = score,
            streak = streak,
            onExit = onExit
        )

        val urgent = timeLeft <= 3
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = "Remaining seconds",
                        tint = if (urgent) tokens.errorFg else accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${timeLeft}s remaining",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (urgent) tokens.errorFg else MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = prompt.target.category.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LinearProgressIndicator(
                progress = { (timeLeft.toFloat() / secondsPerQuestion.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (urgent) tokens.errorFg else accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LessonIllustration(
                    key = prompt.target.illustrationKey,
                    contentDescriptionText = "Speed round visual clue",
                    size = 92.dp,
                    colorHex = prompt.target.colorHex,
                    numberValue = prompt.target.numberValue
                )
                Text(
                    text = "Quick! Which word matches?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            prompt.options.forEach { option ->
                val state = when {
                    selectedId == null -> OptionVisualState.DEFAULT
                    option.id == prompt.target.id -> OptionVisualState.CORRECT
                    option.id == selectedId -> OptionVisualState.WRONG
                    else -> OptionVisualState.DIMMED
                }
                GameOptionButton(
                    text = option.english,
                    subText = "/${option.displayPhonetic}/",
                    state = state,
                    accentColor = accent,
                    enabled = selectedId == null,
                    onClick = {
                        selectedId = option.id
                        if (option.id == prompt.target.id) {
                            score++
                            streak++
                            if (streak > bestStreak) bestStreak = streak
                        } else {
                            streak = 0
                        }
                        onSpeak(prompt.target.english, 1.0f)
                    },
                    modifier = Modifier.testTag("speed_option_${option.id}")
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
