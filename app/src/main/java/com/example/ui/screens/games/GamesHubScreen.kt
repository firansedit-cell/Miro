package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdPlacement
import com.example.ads.AdsController
import com.example.ads.OptionalAdBanner
import com.example.audio.SpeechNoticeAction
import com.example.audio.SpeechUiState
import com.example.data.model.Difficulty
import com.example.data.model.GameCategoryFilter
import com.example.data.model.GameType
import com.example.ui.components.SpeakingNoticeBanner
import com.example.ui.components.VoiceStatusChip
import com.example.ui.theme.MiranolThemeTokens
import com.example.ui.viewmodel.MiranolAppUiState

@Composable
fun GamesHubScreen(
    appState: MiranolAppUiState,
    speechState: SpeechUiState,
    adsController: AdsController,
    onSpeak: (String, Float?) -> Unit,
    onRecordGameComplete: (GameType, Difficulty, Int, Int, Int, (Int) -> Unit) -> Unit,
    onNoticeAction: (SpeechNoticeAction) -> Unit,
    onDismissNotice: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeGame by remember { mutableStateOf<GameType?>(null) }
    var selectedCategory by remember { mutableStateOf(GameCategoryFilter.ALL) }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.MEDIUM) }
    var sessionNonce by remember { mutableIntStateOf(0) }

    BackHandler(enabled = activeGame != null) {
        activeGame = null
    }

    val currentGame = activeGame
    if (currentGame != null) {
        val previousBest = appState.highScoreFor(currentGame.id, selectedDifficulty.id)?.bestScore ?: 0
        val nextGameAction: () -> Unit = {
            val allGames = GameType.entries
            val nextIdx = (allGames.indexOf(currentGame) + 1) % allGames.size
            activeGame = allGames[nextIdx]
            sessionNonce++
        }
        val playAgainAction: () -> Unit = {
            sessionNonce++
        }
        val finishGame: (Int, Int, Int, (Int) -> Unit) -> Unit = { score, maxScore, bestStreak, onStars ->
            adsController.recordRoundCompleted(AdPlacement.BETWEEN_GAME_ROUNDS)
            onRecordGameComplete(currentGame, selectedDifficulty, score, maxScore, bestStreak, onStars)
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                SpeakingNoticeBanner(
                    message = speechState.noticeMessage,
                    action = speechState.noticeAction,
                    onAction = { onNoticeAction(speechState.noticeAction) },
                    onDismiss = onDismissNotice,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                when (currentGame) {
                    GameType.MEMORY_MATCH -> MemoryMatchGamePlayer(
                        keyNonce = sessionNonce,
                        category = selectedCategory,
                        difficulty = selectedDifficulty,
                        previousBest = previousBest,
                        onSpeak = onSpeak,
                        onComplete = finishGame,
                        onPlayAgain = playAgainAction,
                        onNextChallenge = nextGameAction,
                        onExit = { activeGame = null }
                    )
                    GameType.WORD_SCRAMBLE -> WordScrambleGamePlayer(
                        keyNonce = sessionNonce,
                        category = selectedCategory,
                        difficulty = selectedDifficulty,
                        previousBest = previousBest,
                        onSpeak = onSpeak,
                        onComplete = finishGame,
                        onPlayAgain = playAgainAction,
                        onNextChallenge = nextGameAction,
                        onExit = { activeGame = null }
                    )
                    GameType.SPEED_ROUND -> SpeedRoundGamePlayer(
                        keyNonce = sessionNonce,
                        category = selectedCategory,
                        difficulty = selectedDifficulty,
                        previousBest = previousBest,
                        onSpeak = onSpeak,
                        onComplete = finishGame,
                        onPlayAgain = playAgainAction,
                        onNextChallenge = nextGameAction,
                        onExit = { activeGame = null }
                    )
                    GameType.FILL_BLANK -> FillBlankGamePlayer(
                        keyNonce = sessionNonce,
                        category = selectedCategory,
                        difficulty = selectedDifficulty,
                        previousBest = previousBest,
                        onSpeak = onSpeak,
                        onComplete = finishGame,
                        onPlayAgain = playAgainAction,
                        onNextChallenge = nextGameAction,
                        onExit = { activeGame = null }
                    )
                    GameType.ODD_ONE_OUT -> OddOneOutGamePlayer(
                        keyNonce = sessionNonce,
                        category = selectedCategory,
                        difficulty = selectedDifficulty,
                        previousBest = previousBest,
                        onSpeak = onSpeak,
                        onComplete = finishGame,
                        onPlayAgain = playAgainAction,
                        onNextChallenge = nextGameAction,
                        onExit = { activeGame = null }
                    )
                    GameType.PICTURE_MATCH,
                    GameType.LETTER_RECOG,
                    GameType.LISTEN_CHOOSE,
                    GameType.NUMBER_CHALLENGE,
                    GameType.COLOR_RECOG -> MultipleChoiceGamePlayer(
                        keyNonce = sessionNonce,
                        gameType = currentGame,
                        category = selectedCategory,
                        difficulty = selectedDifficulty,
                        previousBest = previousBest,
                        speechState = speechState,
                        onSpeak = onSpeak,
                        onComplete = finishGame,
                        onPlayAgain = playAgainAction,
                        onNextChallenge = nextGameAction,
                        onExit = { activeGame = null }
                    )
                }
            }
        }
        return
    }

    val tokens = MiranolThemeTokens.colors
    val mindGames = remember { GameType.entries.filter { it.isMindGame } }
    val classicGames = remember { GameType.entries.filter { !it.isMindGame } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Games Hub",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        VoiceStatusChip(status = speechState.englishStatus)
                    }
                    Text(
                        text = "Sharpen vocabulary, phonics, listening, and recall through interactive English challenges.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SpeakingNoticeBanner(
                    message = speechState.noticeMessage,
                    action = speechState.noticeAction,
                    onAction = { onNoticeAction(speechState.noticeAction) },
                    onDismiss = onDismissNotice
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameSummaryPill(
                        icon = Icons.Rounded.Star,
                        value = "${appState.gameStars}",
                        label = "Game Stars",
                        tint = tokens.amberFg,
                        bg = tokens.amberSoft,
                        modifier = Modifier.weight(1f)
                    )
                    GameSummaryPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "${appState.bestOverallStreak}",
                        label = "Best Combo",
                        tint = tokens.coralFg,
                        bg = tokens.coralSoft,
                        modifier = Modifier.weight(1f)
                    )
                    GameSummaryPill(
                        icon = Icons.Rounded.Extension,
                        value = "${appState.gameHistory.size}",
                        label = "Rounds",
                        tint = tokens.blueFg,
                        bg = tokens.blueSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Quick Challenge",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${selectedCategory.label} · ${selectedDifficulty.label} (${selectedDifficulty.rounds} rounds)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = {
                                    activeGame = GameType.FILL_BLANK
                                    sessionNonce++
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("games_quick_challenge_button")
                            ) {
                                Text("Play", fontWeight = FontWeight.Bold)
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.padding(start = 4.dp).size(18.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Topic",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GameCategoryFilter.entries.forEach { cat ->
                                    val selected = cat == selectedCategory
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat.label, maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Difficulty",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Difficulty.entries.forEach { diff ->
                                    val selected = diff == selectedDifficulty
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedDifficulty = diff },
                                        label = { Text(diff.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = tokens.greenSoft,
                                            selectedLabelColor = tokens.greenFg
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Core Challenges",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(mindGames, key = { it.id }) { game ->
                val bestScore = appState.highScoreFor(game.id, selectedDifficulty.id)?.bestScore ?: 0
                GameHubCard(
                    game = game,
                    bestScore = bestScore,
                    hintNote = null,
                    onClick = {
                        activeGame = game
                        sessionNonce++
                    }
                )
            }

            item {
                Text(
                    text = "Foundations & Listening",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(classicGames, key = { it.id }) { game ->
                val bestScore = appState.highScoreFor(game.id, selectedDifficulty.id)?.bestScore ?: 0
                val hintNote = if (game == GameType.LISTEN_CHOOSE && !speechState.englishStatus.hasNativeVoice) {
                    "Text hint mode (English voice unavailable)"
                } else null
                GameHubCard(
                    game = game,
                    bestScore = bestScore,
                    hintNote = hintNote,
                    onClick = {
                        activeGame = game
                        sessionNonce++
                    }
                )
            }

            item {
                OptionalAdBanner(
                    controller = adsController,
                    placement = AdPlacement.HOME_FOOTER_OPTIONAL
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GameSummaryPill(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = tint
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GameHubCard(
    game: GameType,
    bestScore: Int,
    hintNote: String?,
    onClick: () -> Unit
) {
    val accent = Color(game.accentHex)
    val icon = gameIconFor(game)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("game_card_${game.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = game.title, tint = accent, modifier = Modifier.size(24.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (bestScore > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "Best $bestScore",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = game.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!hintNote.isNullOrBlank()) {
                    Text(
                        text = hintNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MiranolThemeTokens.colors.warningFg,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Play ${game.title}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun gameIconFor(game: GameType): ImageVector = when (game) {
    GameType.MEMORY_MATCH -> Icons.Rounded.GridView
    GameType.WORD_SCRAMBLE -> Icons.Rounded.Spellcheck
    GameType.SPEED_ROUND -> Icons.Rounded.Bolt
    GameType.FILL_BLANK -> Icons.Rounded.TextFields
    GameType.ODD_ONE_OUT -> Icons.Rounded.QuestionMark
    GameType.PICTURE_MATCH -> Icons.Rounded.ImageSearch
    GameType.LETTER_RECOG -> Icons.Rounded.SortByAlpha
    GameType.LISTEN_CHOOSE -> Icons.AutoMirrored.Rounded.VolumeUp
    GameType.NUMBER_CHALLENGE -> Icons.Rounded.Numbers
    GameType.COLOR_RECOG -> Icons.Rounded.Palette
}
