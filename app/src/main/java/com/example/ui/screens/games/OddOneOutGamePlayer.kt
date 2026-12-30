package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.example.ui.theme.MiranolThemeTokens

@Composable
fun OddOneOutGamePlayer(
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
    val accent = Color(GameType.ODD_ONE_OUT.accentHex)
    val tokens = MiranolThemeTokens.colors
    val rounds = remember(keyNonce, category, difficulty) {
        GameDataProvider.buildOddOneOutRounds(category, difficulty)
    }

    var currentIndex by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var selectedIndex by remember(keyNonce, category, difficulty) { mutableStateOf<Int?>(null) }
    var score by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var streak by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var bestStreak by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var finished by remember(keyNonce, category, difficulty) { mutableStateOf(false) }
    var starsEarned by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }

    val round = rounds.getOrNull(currentIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (finished || round == null) {
            GameResultsCard(
                gameTitle = GameType.ODD_ONE_OUT.title,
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
            title = GameType.ODD_ONE_OUT.title,
            accentColor = accent,
            currentRound = currentIndex + 1,
            totalRounds = rounds.size,
            score = score,
            streak = streak,
            onExit = onExit
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Which word does NOT belong?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Most items belong to the same English topic.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        val rows = remember(round) { round.items.withIndex().toList().chunked(2) }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { indexed ->
                        val item = indexed.value
                        val idx = indexed.index
                        val isCorrect = idx == round.oddIndex
                        val isSelected = idx == selectedIndex
                        val bg = when {
                            selectedIndex == null -> MaterialTheme.colorScheme.surface
                            isCorrect -> tokens.successSoft
                            isSelected -> tokens.errorSoft
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        }
                        val borderColor = when {
                            selectedIndex == null -> MaterialTheme.colorScheme.outlineVariant
                            isCorrect -> tokens.successFg
                            isSelected -> tokens.errorFg
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }

                        Surface(
                            onClick = {
                                if (selectedIndex == null) {
                                    selectedIndex = idx
                                    if (isCorrect) {
                                        score++
                                        streak++
                                        if (streak > bestStreak) bestStreak = streak
                                    } else {
                                        streak = 0
                                    }
                                    onSpeak(item.english, 0.92f)
                                }
                            },
                            enabled = selectedIndex == null,
                            shape = RoundedCornerShape(18.dp),
                            color = bg,
                            border = BorderStroke(if (selectedIndex == null) 1.dp else 2.dp, borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 136.dp)
                                .testTag("odd_one_out_item_$idx")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LessonIllustration(
                                    key = item.illustrationKey,
                                    contentDescriptionText = item.english,
                                    size = 58.dp,
                                    colorHex = item.colorHex,
                                    numberValue = item.numberValue
                                )
                                Text(
                                    text = item.english,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        selectedIndex != null && isCorrect -> tokens.successFg
                                        selectedIndex != null && isSelected -> tokens.errorFg
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    textAlign = TextAlign.Center
                                )
                                if (selectedIndex != null) {
                                    Text(
                                        text = item.category.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        val isCorrect = selectedIndex?.let { it == round.oddIndex }
        GameFeedbackBanner(
            isCorrect = isCorrect,
            correctExplanation = round.explanation
        )

        if (selectedIndex != null) {
            Button(
                onClick = {
                    if (currentIndex + 1 >= rounds.size) {
                        finished = true
                        onComplete(score, rounds.size, bestStreak) { stars ->
                            starsEarned = stars
                        }
                    } else {
                        currentIndex++
                        selectedIndex = null
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("odd_one_out_next_button")
            ) {
                Text(
                    text = if (currentIndex + 1 >= rounds.size) "See Results" else "Next Group",
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
