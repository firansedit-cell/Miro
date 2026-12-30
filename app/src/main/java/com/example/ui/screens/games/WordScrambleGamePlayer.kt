package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordScrambleGamePlayer(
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
    val accent = Color(GameType.WORD_SCRAMBLE.accentHex)
    val tokens = MiranolThemeTokens.colors
    val words = remember(keyNonce, category, difficulty) {
        GameDataProvider.buildScrambleWords(category, difficulty)
    }

    var currentIndex by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var pickedIndices by remember(keyNonce, category, difficulty) { mutableStateOf<List<Int>>(emptyList()) }
    var submitted by remember(keyNonce, category, difficulty) { mutableStateOf<Boolean?>(null) }
    var score by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var streak by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var bestStreak by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var finished by remember(keyNonce, category, difficulty) { mutableStateOf(false) }
    var starsEarned by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }

    val word = words.getOrNull(currentIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (finished || word == null) {
            GameResultsCard(
                gameTitle = GameType.WORD_SCRAMBLE.title,
                category = category,
                difficulty = difficulty,
                score = score,
                maxScore = words.size,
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

        val currentGuess = pickedIndices.joinToString("") { word.tokens[it] }

        GameTopBar(
            title = GameType.WORD_SCRAMBLE.title,
            accentColor = accent,
            currentRound = currentIndex + 1,
            totalRounds = words.size,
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
                if (word.illustrationKey != null) {
                    LessonIllustration(
                        key = word.illustrationKey,
                        contentDescriptionText = "Word hint illustration",
                        size = 84.dp,
                        colorHex = word.colorHex
                    )
                }
                Text(
                    text = word.hint,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                OutlinedButton(
                    onClick = { onSpeak(word.speakText, 0.85f) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Hear word hint",
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("  Listen", color = accent, fontWeight = FontWeight.SemiBold)
                }

                // Answer slots
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = when (submitted) {
                        true -> tokens.successSoft
                        false -> tokens.errorSoft
                        null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    },
                    border = BorderStroke(
                        1.5.dp,
                        when (submitted) {
                            true -> tokens.successFg
                            false -> tokens.errorFg
                            null -> accent.copy(alpha = 0.35f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = currentGuess.ifEmpty { "Tap letters below to spell" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            submitted == true -> tokens.successFg
                            submitted == false -> tokens.errorFg
                            currentGuess.isEmpty() -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 12.dp)
                    )
                }
            }
        }

        // Scrambled letter tiles
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            word.tokens.forEachIndexed { idx, letter ->
                val isUsed = idx in pickedIndices
                Surface(
                    onClick = {
                        if (submitted == null && !isUsed) {
                            pickedIndices = pickedIndices + idx
                        }
                    },
                    enabled = submitted == null && !isUsed,
                    shape = RoundedCornerShape(14.dp),
                    color = if (isUsed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.5.dp,
                        if (isUsed) MaterialTheme.colorScheme.outlineVariant else accent.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .widthIn(min = 50.dp)
                        .heightIn(min = 50.dp)
                        .testTag("scramble_tile_$idx")
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isUsed) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (submitted == null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { pickedIndices = emptyList() },
                    enabled = pickedIndices.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Clear letters", modifier = Modifier.size(18.dp))
                }
                OutlinedButton(
                    onClick = { if (pickedIndices.isNotEmpty()) pickedIndices = pickedIndices.dropLast(1) },
                    enabled = pickedIndices.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Undo last letter", modifier = Modifier.size(18.dp))
                }
                Button(
                    onClick = {
                        val ok = currentGuess.equals(word.targetWord, ignoreCase = true)
                        submitted = ok
                        if (ok) {
                            score++
                            streak++
                            if (streak > bestStreak) bestStreak = streak
                        } else {
                            streak = 0
                        }
                        onSpeak(word.speakText, 0.92f)
                    },
                    enabled = pickedIndices.size == word.tokens.size,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("scramble_check_button")
                ) {
                    Text("Check Spelling", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            GameFeedbackBanner(
                isCorrect = submitted,
                correctExplanation = "Correct spelling: ${word.targetWord}"
            )
            Button(
                onClick = {
                    if (currentIndex + 1 >= words.size) {
                        finished = true
                        onComplete(score, words.size, bestStreak) { stars ->
                            starsEarned = stars
                        }
                    } else {
                        currentIndex++
                        pickedIndices = emptyList()
                        submitted = null
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("scramble_next_button")
            ) {
                Text(
                    text = if (currentIndex + 1 >= words.size) "See Results" else "Next Word",
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
