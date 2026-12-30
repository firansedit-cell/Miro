package com.example.ui.screens.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.LiveConversationUiState
import com.example.audio.SpeechNoticeAction
import com.example.audio.SpeechUiState
import com.example.ui.components.SpeakingNoticeBanner
import com.example.ui.screens.talk.LiveTalkScreen
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGreen

/**
 * MIRO Practice Studio:
 * 0 = AI Tutor (Live bidirectional English voice practice)
 * 1 = Pronounce (Listen + speak + accuracy score)
 */
@Composable
fun PracticeHubScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    showPhonetics: Boolean,
    isOnline: Boolean,
    speechState: SpeechUiState,
    liveState: LiveConversationUiState,
    onStartLive: () -> Unit,
    onStopLive: () -> Unit,
    onToggleLiveMute: () -> Unit,
    onSendLiveText: (String) -> Unit,
    onClearLiveTranscript: () -> Unit,
    onSpeak: (String, Float?) -> Unit,
    onPracticeItem: (itemId: String, categoryId: String, markMastered: Boolean) -> Unit,
    onNoticeAction: (SpeechNoticeAction) -> Unit,
    onDismissNotice: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val tabs = listOf(
        Triple(Icons.Rounded.Mic, BrandBlue, "AI Tutor"),
        Triple(Icons.Rounded.RecordVoiceOver, BrandGreen, "Pronounce")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Practice Studio",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEachIndexed { index, (icon, accent, title) ->
                        val active = selectedTab == index
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable {
                                    if (index != 0) onStopLive()
                                    onSelectTab(index)
                                }
                                .testTag("practice_tab_$index"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (active) 1.dp else 0.dp
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            SpeakingNoticeBanner(
                message = speechState.noticeMessage,
                action = speechState.noticeAction,
                onAction = { onNoticeAction(speechState.noticeAction) },
                onDismiss = onDismissNotice
            )
        }

        if (selectedTab == 0) {
            LiveTalkScreen(
                liveState = liveState,
                isOnline = isOnline,
                onStart = onStartLive,
                onStop = onStopLive,
                onToggleMute = onToggleLiveMute,
                onSendText = onSendLiveText,
                onClearTranscript = onClearLiveTranscript,
                onOpenSettings = onOpenSettings
            )
        } else {
            PronunciationPanel(
                showPhonetics = showPhonetics,
                speechState = speechState,
                onSpeak = onSpeak,
                onPracticeItem = onPracticeItem,
                onOpenSettings = onOpenSettings
            )
        }
    }
}
