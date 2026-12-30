package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.audio.SpeechUiState
import com.example.data.local.UserSettings
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCoral
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: UserSettings,
    speechState: SpeechUiState,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetVolume: (Float) -> Unit,
    onSetSpeechRate: (Float) -> Unit,
    onSetAutoSpeak: (Boolean) -> Unit,
    onSetShowPhonetics: (Boolean) -> Unit,
    onSetPreferredEngine: (String?) -> Unit,
    onSetLearnerName: (String) -> Unit,
    onTestVoice: () -> Unit,
    onPauseSpeaking: () -> Unit,
    onResumeSpeaking: () -> Unit,
    onStopSpeaking: () -> Unit,
    onRefreshEngines: () -> Unit,
    onInstallTtsData: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onResetProgress: () -> Unit
) {
    var nameDraft by remember(settings.learnerName) { mutableStateOf(settings.learnerName) }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Card
        item {
            SettingsCard(title = "Learner Profile") {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it.take(28) },
                    label = { Text("Display Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_name_input"),
                    trailingIcon = {
                        TextButton(onClick = { onSetLearnerName(nameDraft) }) {
                            Text("Save")
                        }
                    }
                )
                Text(
                    text = "Daily Goal: ${settings.dailyGoalTarget} activities",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = settings.dailyGoalTarget.toFloat(),
                    onValueChange = { onSetDailyGoal(it.roundToInt()) },
                    valueRange = 3f..20f,
                    steps = 16
                )
            }
        }

        // Appearance Card
        item {
            SettingsCard(title = "Appearance") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        val selected = settings.themeMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { onSetThemeMode(mode) }
                                .testTag("theme_${mode.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) BrandBlue else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Audio & Learning Preferences
        item {
            SettingsCard(title = "Audio & Learning") {
                SwitchRow("Voice Audio Enabled", settings.soundEnabled, onSetSoundEnabled)
                SwitchRow("Auto-Speak on Selection", settings.autoSpeak, onSetAutoSpeak)
                SwitchRow("Show Pronunciation Guides", settings.showPhoneticGuides, onSetShowPhonetics)
                Text(
                    text = "Speech Speed: ${(settings.speechRate * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = settings.speechRate,
                    onValueChange = onSetSpeechRate,
                    valueRange = 0.6f..1.3f
                )
                Text(
                    text = "Voice Volume: ${(settings.volume * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = settings.volume,
                    onValueChange = onSetVolume,
                    valueRange = 0f..1f
                )
            }
        }

        // Voice Diagnostics
        item {
            VoiceDiagnosticsSection(
                speechState = speechState,
                preferredEngine = settings.preferredEnglishEngine,
                onSelectEngine = onSetPreferredEngine,
                onTestVoice = onTestVoice,
                onPause = onPauseSpeaking,
                onResume = onResumeSpeaking,
                onStop = onStopSpeaking,
                onRefresh = onRefreshEngines,
                onInstallData = onInstallTtsData,
                onOpenTtsSettings = onOpenTtsSettings
            )
        }

        // About Miro / Platform Status
        item {
            SettingsCard(title = "About Miro") {
                Text(
                    text = "Miro · Phase 1 Foundation",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "All core lessons, games, pronunciation drills, and native English voice are currently free on this device. Cloud accounts, grammar modules, writing feedback, and Pro subscriptions are planned for upcoming phases.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Reset Progress
        item {
            OutlinedButton(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandCoral),
                border = BorderStroke(1.dp, BrandCoral.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().testTag("settings_reset_button")
            ) {
                Text("Reset Learning Progress")
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset all progress?") },
            text = { Text("This clears your mastered vocabulary, game history, streaks, and earned stars on this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    }
                ) { Text("Reset", color = BrandCoral) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
