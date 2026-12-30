package com.example.ui.screens.talk

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.audio.LiveConnectionState
import com.example.audio.LiveConversationUiState
import com.example.ui.components.MiranolMascotAvatar
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.MiranolThemeTokens

@Composable
fun LiveTalkScreen(
    liveState: LiveConversationUiState,
    isOnline: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onToggleMute: () -> Unit,
    onSendText: (String) -> Unit,
    onClearTranscript: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val tokens = MiranolThemeTokens.colors
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStart()
    }

    val starterPrompts = listOf(
        "Let's practice a café order",
        "Correct my self-introduction",
        "Help me practice job interview answers",
        "Teach me 3 polite phrases"
    )

    LaunchedEffect(liveState.messages.size, liveState.pendingModelText) {
        if (liveState.messages.isNotEmpty() || liveState.pendingModelText.isNotBlank()) {
            listState.animateScrollToItem((liveState.messages.size).coerceAtLeast(0))
        }
    }

    val activeLevel = if (liveState.connectionState == LiveConnectionState.MODEL_SPEAKING) {
        liveState.outputLevel
    } else liveState.inputLevel
    val orbScale by animateFloatAsState(
        targetValue = 1f + (activeLevel * 0.22f),
        label = "orbScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Status & offline banner
        AnimatedVisibility(visible = !isOnline || !liveState.errorMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (!isOnline) tokens.warningSoft else tokens.errorSoft,
                border = BorderStroke(
                    1.dp,
                    if (!isOnline) tokens.warningFg.copy(alpha = 0.4f) else tokens.errorFg.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (!isOnline) tokens.warningFg else tokens.errorFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (!isOnline) {
                            "Offline — connect to the internet for live AI speaking practice."
                        } else liveState.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Open settings",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Conversation Transcript
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiranolMascotAvatar(modifier = Modifier.size(34.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Miro AI English Tutor",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = liveState.statusHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (liveState.messages.isNotEmpty()) {
                        IconButton(onClick = onClearTranscript) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Clear transcript",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (liveState.messages.isEmpty() && liveState.pendingModelText.isBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .scale(orbScale)
                                .clip(CircleShape)
                                .background(
                                    when (liveState.connectionState) {
                                        LiveConnectionState.MODEL_SPEAKING -> BrandGreen.copy(alpha = 0.16f)
                                        LiveConnectionState.CONNECTED_LISTENING -> BrandBlue.copy(alpha = 0.16f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when (liveState.connectionState) {
                                LiveConnectionState.CONNECTING -> CircularProgressIndicator(
                                    modifier = Modifier.size(30.dp),
                                    color = BrandBlue
                                )
                                LiveConnectionState.MODEL_SPEAKING -> Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = "Miro speaking",
                                    tint = BrandGreen,
                                    modifier = Modifier.size(38.dp)
                                )
                                else -> Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = BrandBlue,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Practice real English conversations out loud.",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap the mic button below, speak naturally, and receive gentle corrections.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(liveState.messages, key = { it.id }) { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (msg.fromUser) BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.widthIn(max = 280.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (msg.fromUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                        if (liveState.pendingModelText.isNotBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = tokens.blueSoft,
                                    modifier = Modifier.widthIn(max = 280.dp)
                                ) {
                                    Text(
                                        text = liveState.pendingModelText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Starter Topic Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(starterPrompts) { prompt ->
                AssistChip(
                    onClick = {
                        if (liveState.isActive) onSendText(prompt) else draft = prompt
                    },
                    label = { Text(prompt, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        // Typed prompt + Voice Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Type a message…") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).testTag("live_text_input"),
                trailingIcon = {
                    IconButton(
                        enabled = draft.isNotBlank() && liveState.isActive,
                        onClick = {
                            onSendText(draft)
                            draft = ""
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = if (draft.isNotBlank() && liveState.isActive) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )

            if (liveState.isActive) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (liveState.micMuted) tokens.warningSoft else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = if (liveState.micMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = if (liveState.micMuted) "Unmute microphone" else "Mute microphone",
                        tint = if (liveState.micMuted) tokens.warningFg else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onStop,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(BrandCoral)
                        .testTag("live_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = "End live session",
                        tint = Color.White
                    )
                }
            } else {
                IconButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) onStart() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(BrandBlue)
                        .testTag("live_start_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Start live speaking session",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
