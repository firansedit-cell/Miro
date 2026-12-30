package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.audio.EnglishVoiceStatus
import com.example.audio.SpeechNoticeAction
import com.example.ui.theme.MiranolThemeTokens

@Composable
fun SpeakerIconButton(
    state: AudioPlaybackState,
    accentColor: Color,
    contentDescriptionText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "speakerPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(420),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val tokens = MiranolThemeTokens.colors
    val containerColor = when (state) {
        AudioPlaybackState.PLAYING -> accentColor
        AudioPlaybackState.UNAVAILABLE -> tokens.warningSoft
        AudioPlaybackState.ERROR -> tokens.errorSoft
        AudioPlaybackState.IDLE -> accentColor.copy(alpha = if (tokens.isDark) 0.22f else 0.12f)
    }
    val iconTint = when (state) {
        AudioPlaybackState.PLAYING -> Color.White
        AudioPlaybackState.UNAVAILABLE -> tokens.warningFg
        AudioPlaybackState.ERROR -> tokens.errorFg
        AudioPlaybackState.IDLE -> accentColor
    }

    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .scale(if (state == AudioPlaybackState.PLAYING) pulseScale else 1f)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (state) {
                    AudioPlaybackState.PLAYING -> Icons.Rounded.GraphicEq
                    AudioPlaybackState.UNAVAILABLE -> Icons.Rounded.WarningAmber
                    AudioPlaybackState.ERROR -> Icons.Rounded.ErrorOutline
                    AudioPlaybackState.IDLE -> Icons.AutoMirrored.Rounded.VolumeUp
                },
                contentDescription = contentDescriptionText,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SpeakingNoticeBanner(
    message: String?,
    action: SpeechNoticeAction = SpeechNoticeAction.NONE,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = !message.isNullOrBlank(), modifier = modifier) {
        val tokens = MiranolThemeTokens.colors
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = tokens.warningSoft,
            border = BorderStroke(1.dp, tokens.warningFg.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = tokens.warningFg,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = message.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (onDismiss != null) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_dismiss),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                if (action != SpeechNoticeAction.NONE && onAction != null) {
                    val label = when (action) {
                        SpeechNoticeAction.INSTALL_TTS_DATA -> "Install Voice Data"
                        SpeechNoticeAction.OPEN_TTS_SETTINGS -> "Open TTS Settings"
                        SpeechNoticeAction.NONE -> ""
                    }
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = onAction) {
                            Icon(
                                imageVector = if (action == SpeechNoticeAction.INSTALL_TTS_DATA) {
                                    Icons.Rounded.Download
                                } else Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = tokens.warningFg,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = " $label",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.warningFg
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceStatusChip(
    status: EnglishVoiceStatus,
    modifier: Modifier = Modifier
) {
    val tokens = MiranolThemeTokens.colors
    val bg = if (status.hasNativeVoice) tokens.successSoft else tokens.warningSoft
    val fg = if (status.hasNativeVoice) tokens.successFg else tokens.warningFg
    val icon = if (status.hasNativeVoice) Icons.Rounded.RecordVoiceOver else Icons.Rounded.WarningAmber

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Text(
                text = status.badgeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
