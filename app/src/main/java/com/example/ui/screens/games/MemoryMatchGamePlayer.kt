package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QuestionMark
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.GameDataProvider
import com.example.data.curriculum.MemoryCard
import com.example.data.model.Difficulty
import com.example.data.model.GameCategoryFilter
import com.example.data.model.GameType
import com.example.ui.components.LessonIllustration
import com.example.ui.theme.MiranolThemeTokens
import kotlinx.coroutines.delay

@Composable
fun MemoryMatchGamePlayer(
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
    val accent = Color(GameType.MEMORY_MATCH.accentHex)
    val tokens = MiranolThemeTokens.colors
    val deck = remember(keyNonce, category, difficulty) {
        GameDataProvider.buildMemoryDeck(category, difficulty)
    }
    val totalPairs = deck.size / 2

    var flippedIds by remember(keyNonce, category, difficulty) { mutableStateOf<List<String>>(emptyList()) }
    var matchedKeys by remember(keyNonce, category, difficulty) { mutableStateOf<Set<String>>(emptySet()) }
    var moves by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var streak by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var bestStreak by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }
    var finished by remember(keyNonce, category, difficulty) { mutableStateOf(false) }
    var starsEarned by remember(keyNonce, category, difficulty) { mutableIntStateOf(0) }

    LaunchedEffect(flippedIds) {
        if (flippedIds.size == 2) {
            moves++
            val first = deck.firstOrNull { it.cardId == flippedIds[0] }
            val second = deck.firstOrNull { it.cardId == flippedIds[1] }
            if (first != null && second != null && first.pairKey == second.pairKey) {
                delay(360)
                matchedKeys = matchedKeys + first.pairKey
                streak++
                if (streak > bestStreak) bestStreak = streak
                flippedIds = emptyList()
                if (matchedKeys.size >= totalPairs && totalPairs > 0) {
                    finished = true
                    onComplete(totalPairs, totalPairs, bestStreak) { stars ->
                        starsEarned = stars
                    }
                }
            } else {
                streak = 0
                delay(780)
                flippedIds = emptyList()
            }
        }
    }

    val columns = if (deck.size <= 8) 2 else 4
    val rows = remember(deck, columns) { deck.chunked(columns) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (finished) {
            GameResultsCard(
                gameTitle = GameType.MEMORY_MATCH.title,
                category = category,
                difficulty = difficulty,
                score = matchedKeys.size,
                maxScore = totalPairs,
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
            title = GameType.MEMORY_MATCH.title,
            accentColor = accent,
            currentRound = matchedKeys.size,
            totalRounds = totalPairs,
            score = matchedKeys.size,
            streak = streak,
            onExit = onExit
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tap two cards to pair matching English words & cues.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "$moves moves",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowCards.forEach { card ->
                        val isMatched = card.pairKey in matchedKeys
                        val isFlipped = card.cardId in flippedIds || isMatched
                        MemoryCardTile(
                            card = card,
                            isFlipped = isFlipped,
                            isMatched = isMatched,
                            accentColor = accent,
                            successBg = tokens.successSoft,
                            successFg = tokens.successFg,
                            onClick = {
                                if (!isFlipped && flippedIds.size < 2) {
                                    flippedIds = flippedIds + card.cardId
                                    card.speakText?.let { onSpeak(it, 0.92f) }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowCards.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun MemoryCardTile(
    card: MemoryCard,
    isFlipped: Boolean,
    isMatched: Boolean,
    accentColor: Color,
    successBg: Color,
    successFg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isMatched -> successBg
        isFlipped -> MaterialTheme.colorScheme.surface
        else -> accentColor.copy(alpha = 0.12f)
    }
    val borderColor = when {
        isMatched -> successFg
        isFlipped -> accentColor
        else -> accentColor.copy(alpha = 0.25f)
    }

    Surface(
        onClick = onClick,
        enabled = !isMatched,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(if (isFlipped || isMatched) 2.dp else 1.dp, borderColor),
        modifier = modifier
            .aspectRatio(0.92f)
            .testTag("memory_card_${card.cardId}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!isFlipped) {
                Icon(
                    imageVector = Icons.Rounded.QuestionMark,
                    contentDescription = "Hidden memory card",
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (card.illustrationKey != null) {
                        LessonIllustration(
                            key = card.illustrationKey,
                            contentDescriptionText = card.speakText ?: card.label,
                            size = 46.dp,
                            colorHex = card.colorHex
                        )
                    }
                    if (card.label.isNotBlank()) {
                        Text(
                            text = card.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isMatched) successFg else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                    if (!card.subLabel.isNullOrBlank() && card.illustrationKey == null) {
                        Text(
                            text = card.subLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
