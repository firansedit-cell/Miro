package com.example.ui.screens.lessons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.data.curriculum.UsefulPhrase
import com.example.data.model.EnglishLetter
import com.example.data.model.LessonItem
import com.example.ui.components.LessonIllustration
import com.example.ui.components.SpeakerIconButton
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandTeal

@Composable
internal fun VocabularyWordCard(
    item: LessonItem,
    isMastered: Boolean,
    showPhonetics: Boolean,
    audioState: AudioPlaybackState,
    onListen: () -> Unit,
    onListenSlow: () -> Unit,
    onMarkMastered: () -> Unit
) {
    val accent = Color(item.category.accentHex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onListen),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isMastered) BrandGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                if (item.colorHex != null) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(item.colorHex))
                    )
                } else {
                    LessonIllustration(
                        key = item.illustrationKey,
                        contentDescriptionText = item.english,
                        size = 34.dp,
                        colorHex = item.colorHex,
                        numberValue = item.numberValue
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.english,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isMastered) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Mastered",
                            tint = BrandGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (showPhonetics) {
                    Text(
                        text = "/${item.displayPhonetic}/",
                        style = MaterialTheme.typography.bodySmall,
                        color = accent,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (item.exampleSentence.isNotBlank()) {
                    Text(
                        text = item.exampleSentence,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onListenSlow) {
                    Icon(
                        imageVector = Icons.Rounded.SlowMotionVideo,
                        contentDescription = "Play ${item.english} slowly",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                SpeakerIconButton(
                    state = audioState,
                    accentColor = accent,
                    contentDescriptionText = "Play ${item.english}",
                    onClick = onListen
                )
                if (!isMastered) {
                    IconButton(onClick = onMarkMastered) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Mark ${item.english} mastered",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PhonicsLetterCard(
    letter: EnglishLetter,
    audioState: AudioPlaybackState,
    onListen: () -> Unit
) {
    val accent = Color(letter.colorHex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onListen),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${letter.upper}${letter.lower}",
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${letter.exampleWord} · \"${letter.phoneticName}\"",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = letter.soundHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SpeakerIconButton(
                state = audioState,
                accentColor = accent,
                contentDescriptionText = "Play ${letter.upper}, ${letter.exampleWord}",
                onClick = onListen
            )
        }
    }
}

@Composable
internal fun UsefulPhraseCard(
    phrase: UsefulPhrase,
    showPhonetics: Boolean,
    audioState: AudioPlaybackState,
    onListen: () -> Unit,
    onListenSlow: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onListen),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = phrase.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandTeal
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onListenSlow) {
                        Icon(
                            imageVector = Icons.Rounded.SlowMotionVideo,
                            contentDescription = "Play slowly",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    SpeakerIconButton(
                        state = audioState,
                        accentColor = BrandBlue,
                        contentDescriptionText = "Play ${phrase.text}",
                        onClick = onListen
                    )
                }
            }
            Text(
                text = phrase.text,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (showPhonetics) {
                Text(
                    text = "/${phrase.phonetic}/",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandBlue
                )
            }
            Text(
                text = phrase.contextTip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
