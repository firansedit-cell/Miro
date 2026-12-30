package com.example.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AdPlacement
import com.example.ads.AdsController
import com.example.ads.OptionalAdBanner
import com.example.audio.SpeechNoticeAction
import com.example.audio.SpeechUiState
import com.example.audio.VoiceMatcher
import com.example.data.curriculum.LearningPaths
import com.example.data.curriculum.LearningTrack
import com.example.ui.components.MiranolHeroArtwork
import com.example.ui.components.MiranolMascotAvatar
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.SpeakingNoticeBanner
import com.example.ui.components.VoiceStatusChip
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandPlum
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.MiranolThemeTokens
import com.example.ui.viewmodel.MiranolAppUiState

@Composable
fun HomeScreen(
    appState: MiranolAppUiState,
    speechState: SpeechUiState,
    adsController: AdsController,
    onOpenLearn: (subTab: Int) -> Unit,
    onOpenPractice: (subTab: Int) -> Unit,
    onOpenGames: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onSpeak: (String, Float?) -> Unit,
    onNoticeAction: (SpeechNoticeAction) -> Unit,
    onDismissNotice: () -> Unit
) {
    val tokens = MiranolThemeTokens.colors
    val nextItem = LearningPaths.nextSuggestedItem(appState.lessonProgress)
    val dailyGoal = appState.settings.dailyGoalTarget.coerceAtLeast(1)
    val dailyProgress = (appState.todayActivities.toFloat() / dailyGoal).coerceIn(0f, 1f)
    val level = appState.learnerLevel

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MiranolMascotAvatar(modifier = Modifier.size(44.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                VoiceStatusChip(status = speechState.englishStatus)
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_open_settings),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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

        // Hero Welcome & Daily Goal Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
            ) {
                MiranolHeroArtwork(modifier = Modifier.matchParentSize())
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Welcome back, ${appState.settings.learnerName}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Build clear pronunciation, natural vocabulary, and speaking confidence every day.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Goal · ${appState.todayActivities}/$dailyGoal activities",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Level ${level.level} · ${level.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { dailyProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color(0xFF34D399),
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                    Button(
                        onClick = { onOpenLearn(0) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = BrandBlue
                        ),
                        modifier = Modifier.testTag("home_continue_button")
                    ) {
                        Text("Continue Learning", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.size(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Compact Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    icon = Icons.Rounded.LocalFireDepartment,
                    tint = BrandAmber,
                    softBg = tokens.amberSoft,
                    value = "${appState.activeStreakDays}d",
                    label = "Streak",
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenProgress)
                )
                MetricTile(
                    icon = Icons.Rounded.Star,
                    tint = BrandBlue,
                    softBg = tokens.blueSoft,
                    value = "${appState.totalStars}",
                    label = "Stars",
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenProgress)
                )
                MetricTile(
                    icon = Icons.Rounded.TrendingUp,
                    tint = BrandGreen,
                    softBg = tokens.greenSoft,
                    value = "${appState.masteredCount}",
                    label = "Mastered",
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenProgress)
                )
            }
        }

        // Featured Next Word
        if (nextItem != null) {
            item {
                val audioKey = VoiceMatcher.normalizeAudioKey(nextItem.english)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "RECOMMENDED WORD · ${nextItem.category.title.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = nextItem.english,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (appState.settings.showPhoneticGuides) {
                                Text(
                                    text = "/${nextItem.displayPhonetic}/",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (nextItem.exampleSentence.isNotBlank()) {
                                Text(
                                    text = "“${nextItem.exampleSentence}”",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        SpeakerIconButton(
                            state = speechState.stateForKey(audioKey),
                            accentColor = BrandBlue,
                            contentDescriptionText = "Listen to ${nextItem.english}",
                            onClick = { onSpeak(nextItem.english, null) },
                            modifier = Modifier.testTag("home_word_speak_button")
                        )
                    }
                }
            }
        }

        // Quick Practice Actions
        item {
            Text(
                text = "Practice Studio",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    title = "AI Tutor",
                    subtitle = "Live voice chat",
                    icon = Icons.Rounded.Mic,
                    accent = BrandBlue,
                    softBg = tokens.blueSoft,
                    onClick = { onOpenPractice(0) },
                    modifier = Modifier.weight(1f).testTag("home_ai_tutor_card")
                )
                QuickActionCard(
                    title = "Pronounce",
                    subtitle = "Speak & score",
                    icon = Icons.Rounded.RecordVoiceOver,
                    accent = BrandGreen,
                    softBg = tokens.greenSoft,
                    onClick = { onOpenPractice(1) },
                    modifier = Modifier.weight(1f).testTag("home_pronounce_card")
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    title = "Vocabulary",
                    subtitle = "Core topics & A–Z",
                    icon = Icons.Rounded.MenuBook,
                    accent = BrandTeal,
                    softBg = tokens.tealSoft,
                    onClick = { onOpenLearn(0) },
                    modifier = Modifier.weight(1f).testTag("home_vocab_card")
                )
                QuickActionCard(
                    title = "Games",
                    subtitle = "Quiz & build",
                    icon = Icons.Rounded.SportsEsports,
                    accent = BrandPlum,
                    softBg = tokens.plumSoft,
                    onClick = onOpenGames,
                    modifier = Modifier.weight(1f).testTag("home_games_card")
                )
            }
        }

        // Learning Tracks
        item {
            Text(
                text = "Learning Paths",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        LearningTrack.entries.forEach { track ->
            item(key = track.id) {
                val progress = LearningPaths.progressForTrack(track, appState.lessonProgress)
                val accent = Color(track.accentHex)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLearn(if (track == LearningTrack.EVERYDAY_ENGLISH) 2 else 0) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${progress.masteredItems}/${progress.totalItems} mastered",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                        Text(
                            text = track.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { progress.masteryFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = accent,
                            trackColor = accent.copy(alpha = 0.16f)
                        )
                    }
                }
            }
        }

        item {
            OptionalAdBanner(controller = adsController, placement = AdPlacement.HOME_FOOTER_OPTIONAL)
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    tint: Color,
    softBg: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(softBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    softBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(softBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
