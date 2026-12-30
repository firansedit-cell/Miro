package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineData
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.LiveServerContent
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.TextPart
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

private const val TAG = "MiroLiveCoach"
const val GEMINI_LIVE_MODEL = "gemini-4-live"
private const val INPUT_SAMPLE_RATE = 16_000
private const val OUTPUT_SAMPLE_RATE = 24_000

enum class LiveConnectionState {
    IDLE,
    CONNECTING,
    CONNECTED_LISTENING,
    MODEL_SPEAKING,
    ERROR
}

data class LiveTranscriptMessage(
    val id: Long,
    val fromUser: Boolean,
    val text: String
)

data class LiveConversationUiState(
    val connectionState: LiveConnectionState = LiveConnectionState.IDLE,
    val micMuted: Boolean = false,
    val inputLevel: Float = 0f,
    val outputLevel: Float = 0f,
    val messages: List<LiveTranscriptMessage> = emptyList(),
    val pendingModelText: String = "",
    val errorMessage: String? = null,
    val statusHint: String = "Tap the mic to start practicing English"
) {
    val isActive: Boolean
        get() = connectionState == LiveConnectionState.CONNECTING ||
            connectionState == LiveConnectionState.CONNECTED_LISTENING ||
            connectionState == LiveConnectionState.MODEL_SPEAKING
}

/**
 * Manages real-time English voice conversations powered by Firebase AI Logic Live API.
 * Uses 16kHz mono PCM mic input and plays 24kHz mono PCM output via AudioTrack.
 */
@OptIn(PublicPreviewAPI::class)
class LiveConversationManager(private val context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var session: LiveSession? = null
    private var sessionJob: Job? = null
    private var micJob: Job? = null
    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    private var nextMessageId = 1L

    private val _state = MutableStateFlow(LiveConversationUiState())
    val state: StateFlow<LiveConversationUiState> = _state.asStateFlow()

    fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            appContext,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    fun clearTranscript() {
        _state.update { it.copy(messages = emptyList(), pendingModelText = "") }
    }

    fun toggleMute() {
        val next = !_state.value.micMuted
        _state.update {
            it.copy(
                micMuted = next,
                inputLevel = if (next) 0f else it.inputLevel,
                statusHint = when {
                    !it.isActive -> "Tap the mic to start practicing English"
                    next -> "Microphone muted"
                    else -> "Listening… go ahead and speak!"
                }
            )
        }
    }

    @OptIn(PublicPreviewAPI::class)
    fun startSession() {
        if (_state.value.connectionState == LiveConnectionState.CONNECTING) return
        if (!hasMicPermission()) {
            _state.update {
                it.copy(
                    connectionState = LiveConnectionState.ERROR,
                    errorMessage = "Microphone permission is required for live speaking practice.",
                    statusHint = "Allow microphone access to talk"
                )
            }
            return
        }

        stopSession(resetError = true)
        _state.update {
            it.copy(
                connectionState = LiveConnectionState.CONNECTING,
                micMuted = false,
                errorMessage = null,
                pendingModelText = "",
                statusHint = "Connecting to Miro AI Tutor…"
            )
        }

        sessionJob = scope.launch {
            try {
                val liveModel = Firebase.ai.liveModel(
                    modelName = GEMINI_LIVE_MODEL,
                    generationConfig = liveGenerationConfig {
                        responseModality = ResponseModality.AUDIO
                        speechConfig = SpeechConfig(voice = Voice("Kore"))
                    },
                    systemInstruction = content {
                        text(
                            "You are Miro, a clear, encouraging international English tutor. " +
                                "Speak natural, crisp English at a comfortable pace in 1–3 concise sentences. " +
                                "Gently correct grammar or word-choice mistakes when helpful, model a natural phrase, " +
                                "and invite the learner to reply or repeat."
                        )
                    }
                )

                val connected = liveModel.connect()
                session = connected

                setupAudioTrack()
                _state.update {
                    it.copy(
                        connectionState = LiveConnectionState.CONNECTED_LISTENING,
                        statusHint = "Listening… go ahead and speak!"
                    )
                }

                micJob = launch { streamMicrophone(connected) }

                val turnTextBuffer = StringBuilder()
                connected.receive().collect { message ->
                    when (message) {
                        is LiveServerContent -> {
                            if (message.interrupted) {
                                flushAudioTrack()
                                _state.update {
                                    it.copy(
                                        connectionState = LiveConnectionState.CONNECTED_LISTENING,
                                        outputLevel = 0f,
                                        pendingModelText = "",
                                        statusHint = "Listening… go ahead and speak!"
                                    )
                                }
                                turnTextBuffer.clear()
                                return@collect
                            }

                            val parts = message.content?.parts.orEmpty()
                            for (part in parts) {
                                when (part) {
                                    is InlineDataPart -> {
                                        if (part.mimeType.startsWith("audio/")) {
                                            val pcm = part.inlineData
                                            if (pcm.isNotEmpty()) {
                                                writeOutputAudio(pcm)
                                                val amp = computeRmsLevel(pcm)
                                                _state.update {
                                                    it.copy(
                                                        connectionState = LiveConnectionState.MODEL_SPEAKING,
                                                        outputLevel = amp,
                                                        statusHint = "Miro is speaking…"
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    is TextPart -> {
                                        if (part.text.isNotBlank()) {
                                            turnTextBuffer.append(part.text)
                                            _state.update {
                                                it.copy(pendingModelText = turnTextBuffer.toString())
                                            }
                                        }
                                    }
                                    else -> Unit
                                }
                            }

                            if (message.turnComplete) {
                                val completed = turnTextBuffer.toString().trim()
                                turnTextBuffer.clear()
                                _state.update { current ->
                                    val updated = if (completed.isNotBlank()) {
                                        current.messages + LiveTranscriptMessage(
                                            id = nextMessageId++,
                                            fromUser = false,
                                            text = completed
                                        )
                                    } else current.messages
                                    current.copy(
                                        connectionState = LiveConnectionState.CONNECTED_LISTENING,
                                        outputLevel = 0f,
                                        pendingModelText = "",
                                        messages = updated.takeLast(30),
                                        statusHint = "Listening… go ahead and speak!"
                                    )
                                }
                            }
                        }
                        else -> Unit
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Live English session failed", e)
                cleanupHardwareAndSession()
                _state.update {
                    it.copy(
                        connectionState = LiveConnectionState.ERROR,
                        inputLevel = 0f,
                        outputLevel = 0f,
                        pendingModelText = "",
                        errorMessage = formatLiveError(e),
                        statusHint = "Tap the mic to try again"
                    )
                }
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    fun sendTextMessage(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        val activeSession = session
        if (activeSession == null || !_state.value.isActive) {
            _state.update { it.copy(errorMessage = "Tap the mic first to start a live session.") }
            return
        }

        _state.update { current ->
            current.copy(
                messages = (current.messages + LiveTranscriptMessage(
                    id = nextMessageId++,
                    fromUser = true,
                    text = cleaned
                )).takeLast(30),
                errorMessage = null,
                statusHint = "Miro is thinking…"
            )
        }

        scope.launch {
            try {
                activeSession.send(cleaned)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed sending text to live session", e)
                _state.update { it.copy(errorMessage = formatLiveError(e)) }
            }
        }
    }

    fun stopSession(resetError: Boolean = true) {
        micJob?.cancel()
        micJob = null
        sessionJob?.cancel()
        sessionJob = null
        cleanupHardwareAndSession()
        _state.update {
            it.copy(
                connectionState = LiveConnectionState.IDLE,
                micMuted = false,
                inputLevel = 0f,
                outputLevel = 0f,
                pendingModelText = "",
                errorMessage = if (resetError) null else it.errorMessage,
                statusHint = "Tap the mic to start practicing English"
            )
        }
    }

    fun release() {
        stopSession()
        scope.cancel()
    }

    @OptIn(PublicPreviewAPI::class)
    @SuppressLint("MissingPermission")
    private suspend fun streamMicrophone(activeSession: LiveSession) {
        val minBuf = AudioRecord.getMinBufferSize(
            INPUT_SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(INPUT_SAMPLE_RATE / 5)

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            INPUT_SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBuf * 2
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            throw IllegalStateException("Could not initialize microphone recorder on this device.")
        }
        audioRecord = recorder

        val buffer = ByteArray(3200)
        try {
            recorder.startRecording()
            while (currentCoroutineContext().isActive) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0 && !_state.value.micMuted) {
                    val chunk = if (read == buffer.size) buffer.copyOf() else buffer.copyOfRange(0, read)
                    val level = computeRmsLevel(chunk)
                    _state.update { it.copy(inputLevel = level) }
                    activeSession.sendAudioRealtime(InlineData(chunk, "audio/pcm"))
                } else if (_state.value.micMuted) {
                    _state.update { it.copy(inputLevel = 0f) }
                }
            }
        } finally {
            runCatching { recorder.stop() }
            runCatching { recorder.release() }
            if (audioRecord === recorder) audioRecord = null
        }
    }

    private fun setupAudioTrack() {
        val minOut = AudioTrack.getMinBufferSize(
            OUTPUT_SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(OUTPUT_SAMPLE_RATE / 4)

        val track = AudioTrack(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
            AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(OUTPUT_SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build(),
            minOut * 2,
            AudioTrack.MODE_STREAM,
            AudioManager.AUDIO_SESSION_ID_GENERATE
        )
        track.play()
        audioTrack = track
    }

    private fun writeOutputAudio(pcmBytes: ByteArray) {
        val track = audioTrack ?: return
        runCatching {
            if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                track.play()
            }
            track.write(pcmBytes, 0, pcmBytes.size)
        }
    }

    private fun flushAudioTrack() {
        val track = audioTrack ?: return
        runCatching {
            track.pause()
            track.flush()
            track.play()
        }
    }

    private fun cleanupHardwareAndSession() {
        runCatching { audioRecord?.stop() }
        runCatching { audioRecord?.release() }
        audioRecord = null

        runCatching { audioTrack?.stop() }
        runCatching { audioTrack?.release() }
        audioTrack = null

        val s = session
        session = null
        if (s != null) {
            scope.launch { runCatching { s.close() } }
        }
    }

    private fun computeRmsLevel(pcm16Le: ByteArray): Float {
        if (pcm16Le.size < 2) return 0f
        var sumSquares = 0.0
        val sampleCount = pcm16Le.size / 2
        var i = 0
        while (i + 1 < pcm16Le.size) {
            val lo = pcm16Le[i].toInt() and 0xFF
            val hi = pcm16Le[i + 1].toInt()
            val sample = (hi shl 8) or lo
            val normalized = sample / 32768.0
            sumSquares += normalized * normalized
            i += 2
        }
        val rms = sqrt(sumSquares / sampleCount).toFloat()
        return (rms * 4.5f).coerceIn(0f, 1f)
    }

    private fun formatLiveError(error: Throwable): String {
        val msg = error.message.orEmpty().lowercase()
        return when {
            error is QuotaExceededException || "429" in msg || "quota" in msg || "resource_exhausted" in msg || "billing" in msg ->
                "Live AI quota limit reached. Please try again later."
            "403" in msg || "app check" in msg || "401" in msg ->
                "Live AI authentication failed. Check App Check or Firebase configuration."
            "network" in msg || "timeout" in msg || "resolve host" in msg || "connection" in msg ->
                "No connection to the AI Tutor service. Check your internet and try again."
            else ->
                "Live speaking session disconnected. Tap the mic to retry."
        }
    }
}
