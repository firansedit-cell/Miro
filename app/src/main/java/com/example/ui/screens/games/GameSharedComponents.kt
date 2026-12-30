package com.example.ui.screens.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Difficulty
import com.example.data.model.GameCategoryFilter
import com.example.ui.theme.MiranolThemeTokens

enum class OptionVisualState {
    DEFAULT,
    CORRECT,
    WRONG,
    DIMMED
}

@Composable
fun GameTopBar(
    title: String,
    accentColor: Color,
    currentRound: Int,
    totalRounds: Int,
    score: Int,
    streak: Int,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = MiranolThemeTokens.colors
    val progress by animateFloatAsState(
        targetValue = if (totalRounds > 0) (currentRound.toFloat() / totalRounds.toFloat()).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(300),
        label = "gameProgress"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("game_exit_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (streak >= 2) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = tokens.amberSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = tokens.amberFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "$streak",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = tokens.amberFg
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = tokens.blueSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Score",
                            tint = tokens.blueFg,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "$score/$totalRounds",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = tokens.blueFg
                        )
                    }
                }
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = accentColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
fun GameFeedbackBanner(
    isCorrect: Boolean?,
    correctExplanation: String,
    modifier: Modifier = Modifier
) {
    val tokens = MiranolThemeTokens.colors
    AnimatedContent(targetState = isCorrect, label = "feedback", modifier = modifier) { state ->
        if (state == null) {
            Spacer(modifier = Modifier.height(4.dp))
        } else {
            val bg = if (state) tokens.successSoft else tokens.errorSoft
            val fg = if (state) tokens.successFg else tokens.errorFg
            val icon = if (state) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel
            val label = if (state) "Correct!" else "Not quite"

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = bg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(22.dp))
                    Column {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = fg,
                            fontWeight = FontWeight.Bold
                        )
                        if (correctExplanation.isNotBlank()) {
                            Text(
                                text = correctExplanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameOptionButton(
    text: String,
    subText: String? = null,
    state: OptionVisualState,
    accentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = MiranolThemeTokens.colors
    val containerColor = when (state) {
        OptionVisualState.CORRECT -> tokens.successSoft
        OptionVisualState.WRONG -> tokens.errorSoft
        OptionVisualState.DIMMED -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        OptionVisualState.DEFAULT -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when (state) {
        OptionVisualState.CORRECT -> tokens.successFg
        OptionVisualState.WRONG -> tokens.errorFg
        OptionVisualState.DIMMED -> MaterialTheme.colorScheme.outlineVariant
        OptionVisualState.DEFAULT -> MaterialTheme.colorScheme.outlineVariant
    }
    val textColor = when (state) {
        OptionVisualState.CORRECT -> tokens.successFg
        OptionVisualState.WRONG -> tokens.errorFg
        OptionVisualState.DIMMED -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        OptionVisualState.DEFAULT -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(if (state == OptionVisualState.DEFAULT) 1.dp else 2.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )
                if (!subText.isNullOrBlank()) {
                    Text(
                        text = subText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            when (state) {
                OptionVisualState.CORRECT -> Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "Correct option",
                    tint = tokens.successFg,
                    modifier = Modifier.size(22.dp)
                )
                OptionVisualState.WRONG -> Icon(
                    Icons.Rounded.Cancel,
                    contentDescription = "Incorrect option",
                    tint = tokens.errorFg,
                    modifier = Modifier.size(22.dp)
                )
                else -> Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = if (state == OptionVisualState.DIMMED) 0.15f else 0.35f))
                )
            }
        }
    }
}

@Composable
fun GameResultsCard(
    gameTitle: String,
    category: GameCategoryFilter,
    difficulty: Difficulty,
    score: Int,
    maxScore: Int,
    bestStreak: Int,
    starsEarned: Int,
    previousBest: Int,
    accentColor: Color,
    onPlayAgain: () -> Unit,
    onNextChallenge: () -> Unit,
    onBackToHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = MiranolThemeTokens.colors
    val ratio = if (maxScore > 0) score.toFloat() / maxScore else 0f
    val isNewBest = score > previousBest && score > 0
    val headline = when {
        ratio >= 0.9f -> "Outstanding!"
        ratio >= 0.7f -> "Great Work!"
        ratio >= 0.4f -> "Nice Progress!"
        else -> "Keep Practicing!"
    }
    val subMessage = when {
        score == 0 -> "Review a few words and give this challenge another try."
        ratio >= 0.8f -> "Strong command of ${category.label.lowercase()} vocabulary."
        else -> "Every round builds confidence and recall."
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(if (ratio >= 0.6f) tokens.amberSoft else tokens.blueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Session complete",
                    tint = if (ratio >= 0.6f) tokens.amberFg else tokens.blueFg,
                    modifier = Modifier.size(38.dp)
                )
            }

            if (isNewBest) {
                Surface(shape = RoundedCornerShape(50), color = tokens.successSoft) {
                    Text(
                        text = "New High Score",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = tokens.successFg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = headline,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$gameTitle · ${difficulty.label}",
                style = MaterialTheme.typography.labelLarge,
                color = accentColor
            )
            Text(
                text = subMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ResultStatTile(
                    label = "Score",
                    value = "$score / $maxScore",
                    tint = tokens.blueFg,
                    bg = tokens.blueSoft,
                    modifier = Modifier.weight(1f)
                )
                ResultStatTile(
                    label = "Stars",
                    value = "+$starsEarned",
                    tint = tokens.amberFg,
                    bg = tokens.amberSoft,
                    modifier = Modifier.weight(1f)
                )
                ResultStatTile(
                    label = "Streak",
                    value = "$bestStreak",
                    tint = tokens.greenFg,
                    bg = tokens.greenSoft,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNextChallenge,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("game_next_challenge_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Next Challenge", fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPlayAgain,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("game_play_again_button")
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Play Again")
                    }
                    OutlinedButton(
                        onClick = onBackToHub,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("game_back_to_hub_button")
                    ) {
                        Text("Games Hub")
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStatTile(
    label: String,
    value: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = tint
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
