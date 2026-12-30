package com.example.ui.screens.practice

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.audio.SpeechUiState
import com.example.data.curriculum.CoreVocabularyMore
import com.example.ui.components.LessonIllustration
import com.example.ui.components.VoiceStatusChip
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.MiranolThemeTokens
import com.example.util.PronunciationResult
import com.example.util.PronunciationScorer

@Composable
fun PronunciationPanel(
    showPhonetics: Boolean,
    speechState: SpeechUiState,
    onSpeak: (String, Float?) -> Unit,
    onPracticeItem: (itemId: String, categoryId: String, markMastered: Boolean) -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val tokens = MiranolThemeTokens.colors
    val deck = remember { CoreVocabularyMore.allLessons.filter { it.exampleSentence.isNotBlank() }.ifEmpty { CoreVocabularyMore.allLessons } }
    var currentIndex by remember { mutableIntStateOf(0) }
    var practiceSentence by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<PronunciationResult?>(null) }

    val item = deck[currentIndex % deck.size]
    val targetText = if (practiceSentence && item.exampleSentence.isNotBlank()) item.exampleSentence else item.english

    val recognizerAvailable = remember { SpeechRecognizer.isRecognitionAvailable(context) }
    val speechRecognizer = remember(recognizerAvailable) {
        if (recognizerAvailable) SpeechRecognizer.createSpeechRecognizer(context) else null
    }

    DisposableEffect(speechRecognizer) {
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    fun startListening() {
        val sr = speechRecognizer ?: run {
            errorMsg = "Speech recognition is not available on this device."
            return
        }
        errorMsg = null
        result = null
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) {
                isListening = false
                errorMsg = "Could not catch that clearly. Please try speaking again."
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                val scored = PronunciationScorer.score(heard, targetText)
                result = scored
                if (scored.scorePercent >= 75) {
                    onPracticeItem(item.id, item.category.id, scored.scorePercent >= 85)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        runCatching { sr.startListening(intent) }.onFailure {
            isListening = false
            errorMsg = "Unable to start microphone recognition."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListening() else errorMsg = "Microphone permission is required for pronunciation scoring."
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VoiceStatusChip(status = speechState.englishStatus)
                OutlinedButton(
                    onClick = {
                        practiceSentence = !practiceSentence
                        result = null
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(if (practiceSentence) "Switch to Word" else "Practice Sentence", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Main Drill Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(BrandGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        LessonIllustration(
                            key = item.illustrationKey,
                            contentDescriptionText = item.english,
                            size = 48.dp,
                            colorHex = item.colorHex,
                            numberValue = item.numberValue
                        )
                    }
                    Text(
                        text = targetText,
                        style = if (practiceSentence) MaterialTheme.typography.titleLarge else MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    if (showPhonetics && !practiceSentence) {
                        Text(
                            text = "/${item.displayPhonetic}/",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrandBlue
                        )
                    }
                    Text(
                        text = "${currentIndex % deck.size + 1} of ${deck.size} · ${item.category.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { onSpeak(targetText, null) }) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Listen")
                        }
                        OutlinedButton(onClick = { onSpeak(targetText, 0.72f) }) {
                            Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Slow")
                        }
                    }

                    Button(
                        onClick = {
                            if (isListening) {
                                runCatching { speechRecognizer?.stopListening() }
                                isListening = false
                            } else {
                                val ok = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (ok) startListening() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isListening) BrandCoral else BrandGreen
                        ),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("pronounce_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (isListening) "Listening… Tap to Stop" else "Tap to Speak & Score")
                    }
                }
            }
        }

        // Result Card
        item {
            AnimatedVisibility(visible = result != null) {
                result?.let { r ->
                    val color = when (r.verdict) {
                        PronunciationResult.Verdict.EXCELLENT -> tokens.successFg
                        PronunciationResult.Verdict.GOOD -> BrandBlue
                        PronunciationResult.Verdict.KEEP_TRYING -> tokens.warningFg
                    }
                    val soft = when (r.verdict) {
                        PronunciationResult.Verdict.EXCELLENT -> tokens.successSoft
                        PronunciationResult.Verdict.GOOD -> tokens.blueSoft
                        PronunciationResult.Verdict.KEEP_TRYING -> tokens.warningSoft
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = soft,
                        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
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
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = when (r.verdict) {
                                            PronunciationResult.Verdict.EXCELLENT -> "Clear Pronunciation!"
                                            PronunciationResult.Verdict.GOOD -> "Good Attempt!"
                                            PronunciationResult.Verdict.KEEP_TRYING -> "Try Once More"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = color
                                    )
                                }
                                Text(
                                    text = "${r.scorePercent}%",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = color,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { r.scorePercent / 100f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                color = color,
                                trackColor = Color.White.copy(alpha = 0.4f)
                            )
                            Text(
                                text = "You said: “${r.spokenText}”",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Error Banner
        item {
            AnimatedVisibility(visible = !errorMsg.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = tokens.warningSoft
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = tokens.warningFg, modifier = Modifier.size(18.dp))
                        Text(errorMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Prev / Next Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        currentIndex = (currentIndex - 1 + deck.size) % deck.size
                        result = null
                        errorMsg = null
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = null)
                    Text("Previous")
                }
                Button(
                    onClick = {
                        currentIndex = (currentIndex + 1) % deck.size
                        result = null
                        errorMsg = null
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Next")
                    Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = null)
                }
            }
        }
    }
}
