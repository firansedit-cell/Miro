package com.example.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.audio.PlaybackTestStatus
import com.example.audio.SpeechUiState
import com.example.ui.components.VoiceStatusChip
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.MiranolThemeTokens

@Composable
internal fun VoiceDiagnosticsSection(
    speechState: SpeechUiState,
    preferredEngine: String?,
    onSelectEngine: (String?) -> Unit,
    onTestVoice: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onRefresh: () -> Unit,
    onInstallData: () -> Unit,
    onOpenTtsSettings: () -> Unit
) {
    val tokens = MiranolThemeTokens.colors
    var showAllVoices by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                Text("English Voice Diagnostics", style = MaterialTheme.typography.titleMedium)
                VoiceStatusChip(status = speechState.englishStatus)
            }

            Text(
                text = if (!speechState.voicesLoaded) {
                    "Loading Android TTS engines (${speechState.enginesReady}/${speechState.enginesTotal})…"
                } else {
                    speechState.englishStatus.summary
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Playback Test Status
            val testLabel = when (speechState.playbackTest.status) {
                PlaybackTestStatus.NOT_TESTED -> "Not tested yet"
                PlaybackTestStatus.PLAYING -> "Playing sample…"
                PlaybackTestStatus.SUCCEEDED -> "Playback succeeded (${speechState.playbackTest.detail})"
                PlaybackTestStatus.UNAVAILABLE -> "Unavailable: ${speechState.playbackTest.detail}"
                PlaybackTestStatus.FAILED -> "Failed: ${speechState.playbackTest.detail}"
            }
            Text(
                text = "Last live test: $testLabel",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = when (speechState.playbackTest.status) {
                    PlaybackTestStatus.SUCCEEDED -> tokens.successFg
                    PlaybackTestStatus.FAILED, PlaybackTestStatus.UNAVAILABLE -> tokens.warningFg
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            // Test + Playback Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTestVoice,
                    modifier = Modifier.weight(1f).testTag("settings_test_en_voice")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Test Voice")
                }
                OutlinedButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("settings_refresh_tts")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Rescan TTS engines", modifier = Modifier.size(18.dp))
                }
            }

            AnimatedVisibility(visible = speechState.activeState == AudioPlaybackState.PLAYING || speechState.isPaused) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (speechState.isPaused) {
                        OutlinedButton(onClick = onResume, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Resume")
                        }
                    } else {
                        OutlinedButton(onClick = onPause, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pause")
                        }
                    }
                    OutlinedButton(onClick = onStop, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Stop")
                    }
                }
            }

            // System Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onInstallData, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Voice Data", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(onClick = onOpenTtsSettings, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("TTS Settings", style = MaterialTheme.typography.labelMedium)
                }
            }

            // Engine Selector
            if (speechState.availableEngines.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Preferred English Engine", style = MaterialTheme.typography.labelLarge)
                EngineOptionRow(
                    label = "Automatic (best offline English)",
                    sub = "Prefers natural system voices",
                    selected = preferredEngine.isNullOrBlank(),
                    onClick = { onSelectEngine(null) }
                )
                speechState.availableEngines.forEach { engine ->
                    EngineOptionRow(
                        label = engine.label,
                        sub = if (engine.supportsEnglish) "Supports English" else "No English voice",
                        selected = preferredEngine == engine.packageName,
                        onClick = { onSelectEngine(engine.packageName) }
                    )
                }
            }

            // Discovered English Voices List
            if (speechState.discoveredVoices.isNotEmpty()) {
                TextButton(
                    onClick = { showAllVoices = !showAllVoices },
                    modifier = Modifier.fillMaxWidth().testTag("settings_toggle_all_voices")
                ) {
                    Text(
                        text = if (showAllVoices) "Hide Discovered Voices" else "Show Discovered Voices (${speechState.discoveredVoices.size})",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Icon(
                        imageVector = if (showAllVoices) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null
                    )
                }
                AnimatedVisibility(visible = showAllVoices) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        speechState.discoveredVoices.filter { it.matchesEnglish }.take(40).forEach { voice ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                    Text(
                                        text = "${voice.languageCode} · ${voice.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${voice.engineLabel} · ${if (voice.requiresNetwork) "Network" else "Offline"} · ${if (voice.isInstalled) "Installed" else "Not installed"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EngineOptionRow(
    label: String,
    sub: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(1.dp, BrandBlue) else null
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) BrandBlue else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
