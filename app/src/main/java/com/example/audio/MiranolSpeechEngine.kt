package com.example.audio

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import java.util.UUID

private const val TAG = "MiroSpeechEngine"

private data class PendingSpeechRequest(
    val text: String,
    val overrideRate: Float?,
    val isDiagnosticTest: Boolean
)

/**
 * Clean, English-only Android TextToSpeech controller for MIRO.
 *
 * Scans all installed system TTS engines, waits for voice inventories to finish loading,
 * prefers offline high-quality English voices (avoiding non-English fallback), handles audio
 * focus cleanly, and provides real per-voice diagnostics.
 */
class MiranolSpeechEngine(private val context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var focusRequest: AudioFocusRequest? = null
    private var defaultTts: TextToSpeech? = null
    private val engineInstances = linkedMapOf<String, TextToSpeech>()
    private val engineLabels = linkedMapOf<String, String>()
    private val engineReady = linkedSetOf<String>()

    private var pendingInitCount = 0
    private var pendingSpeech: PendingSpeechRequest? = null
    private var activeUtteranceId: String? = null
    private var activeTts: TextToSpeech? = null
    private var preferredEnginePackage: String? = null
    private var isTestUtterance: Boolean = false
    private var pausedText: String? = null
    private var pausedOverrideRate: Float? = null

    private val _state = MutableStateFlow(SpeechUiState())
    val state: StateFlow<SpeechUiState> = _state.asStateFlow()

    init {
        initializeEngines()
    }

    fun updatePreferences(
        soundEnabled: Boolean,
        volume: Float,
        speechRate: Float,
        autoSpeak: Boolean,
        preferredEnglishEngine: String?
    ) {
        val engineChanged = preferredEnginePackage != preferredEnglishEngine
        preferredEnginePackage = preferredEnglishEngine
        _state.update {
            it.copy(
                soundEnabled = soundEnabled,
                volume = volume.coerceIn(0f, 1f),
                speechRate = speechRate.coerceIn(0.6f, 1.3f),
                autoSpeak = autoSpeak
            )
        }
        if (engineChanged && _state.value.voicesLoaded) {
            refreshDiagnostics()
        }
    }

    fun refreshEngines() {
        releaseEngines()
        initializeEngines()
    }

    private fun initializeEngines() {
        _state.update {
            it.copy(
                ttsInitialized = false,
                voicesLoaded = false,
                enginesTotal = 0,
                enginesReady = 0
            )
        }
        try {
            val probe = TextToSpeech(appContext) { status ->
                mainHandler.post {
                    val engine = defaultTts ?: return@post
                    if (status == TextToSpeech.SUCCESS) {
                        val defaultPkg = engine.defaultEngine.orEmpty()
                        if (defaultPkg.isNotBlank()) {
                            engineInstances[defaultPkg] = engine
                            engineLabels[defaultPkg] = engineLabels[defaultPkg] ?: defaultPkg
                            engineReady.add(defaultPkg)
                        }
                        attachListener(engine)
                        discoverAdditionalEngines(engine, defaultPkg)
                    } else {
                        Log.w(TAG, "Default TTS failed to initialize: status=$status")
                        _state.update {
                            it.copy(
                                ttsInitialized = true,
                                voicesLoaded = true,
                                enginesTotal = 0,
                                enginesReady = 0,
                                noticeMessage = "Android Text-to-Speech could not initialize on this device.",
                                noticeAction = SpeechNoticeAction.OPEN_TTS_SETTINGS
                            )
                        }
                        pendingSpeech = null
                    }
                }
            }
            defaultTts = probe
        } catch (e: Exception) {
            Log.e(TAG, "Exception initializing Android TTS", e)
            _state.update {
                it.copy(
                    ttsInitialized = true,
                    voicesLoaded = true,
                    noticeMessage = "Text-to-Speech is unavailable on this device.",
                    noticeAction = SpeechNoticeAction.OPEN_TTS_SETTINGS
                )
            }
        }
    }

    private fun discoverAdditionalEngines(defaultEngine: TextToSpeech, defaultPkg: String) {
        val installed = runCatching { defaultEngine.engines }.getOrDefault(emptyList())
        installed.forEach { info ->
            engineLabels[info.name] = info.label?.takeIf { it.isNotBlank() } ?: info.name
        }
        val others = installed
            .map { it.name }
            .filter { it.isNotBlank() && it != defaultPkg }
            .distinct()

        val total = (if (defaultPkg.isNotBlank()) 1 else 0) + others.size
        pendingInitCount = others.size
        _state.update { it.copy(ttsInitialized = true, enginesTotal = total, enginesReady = engineReady.size) }

        if (others.isEmpty()) {
            finishLoadingVoices()
            return
        }

        others.forEach { pkg ->
            try {
                lateinit var secondary: TextToSpeech
                secondary = TextToSpeech(appContext, { status ->
                    mainHandler.post {
                        if (status == TextToSpeech.SUCCESS) {
                            engineInstances[pkg] = secondary
                            engineReady.add(pkg)
                            attachListener(secondary)
                        } else {
                            runCatching { secondary.shutdown() }
                        }
                        pendingInitCount = (pendingInitCount - 1).coerceAtLeast(0)
                        _state.update { it.copy(enginesReady = engineReady.size) }
                        if (pendingInitCount == 0) {
                            finishLoadingVoices()
                        }
                    }
                }, pkg)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to bind secondary TTS engine: $pkg", e)
                pendingInitCount = (pendingInitCount - 1).coerceAtLeast(0)
                if (pendingInitCount == 0) {
                    finishLoadingVoices()
                }
            }
        }
    }

    private fun finishLoadingVoices() {
        _state.update { it.copy(voicesLoaded = true, enginesReady = engineReady.size) }
        refreshDiagnostics()
        val queued = pendingSpeech
        pendingSpeech = null
        if (queued != null) {
            speakInternal(queued.text, queued.overrideRate, queued.isDiagnosticTest)
        }
    }

    private fun refreshDiagnostics() {
        val defaultPkg = runCatching { defaultTts?.defaultEngine }.getOrNull().orEmpty()
        val engines = mutableListOf<EngineInfo>()
        val allVoices = mutableListOf<DiscoveredVoiceInfo>()

        engineInstances.forEach { (pkg, tts) ->
            val label = engineLabels[pkg] ?: pkg
            val voices = runCatching { tts.voices }.getOrNull().orEmpty()
            val bestEn = VoiceMatcher.matchBestEnglishVoice(voices, allowNetworkVoices = true)
            val fallbackSupport = bestEn != null || isEnglishLanguageAvailable(tts)

            engines.add(
                EngineInfo(
                    packageName = pkg,
                    label = label,
                    isDefault = pkg == defaultPkg,
                    supportsEnglish = fallbackSupport,
                    matchedVoiceName = bestEn?.name
                )
            )

            voices.forEach { voice ->
                allVoices.add(
                    DiscoveredVoiceInfo(
                        name = voice.name.orEmpty(),
                        languageCode = voice.locale?.toLanguageTag().orEmpty().ifBlank { "unknown" },
                        enginePackage = pkg,
                        engineLabel = label,
                        requiresNetwork = voice.isNetworkConnectionRequired,
                        isInstalled = !VoiceMatcher.isVoiceNotInstalled(voice),
                        matchesEnglish = VoiceMatcher.isEnglishVoice(voice)
                    )
                )
            }
        }

        val sortedVoices = allVoices.sortedWith(
            compareByDescending<DiscoveredVoiceInfo> { it.matchesEnglish }
                .thenByDescending { it.isInstalled }
                .thenBy { it.requiresNetwork }
                .thenBy { it.languageCode }
        )

        val selected = selectBestEnglishEngine()
        val status = if (selected != null) {
            val (pkg, _, voice) = selected
            EnglishVoiceStatus(
                hasNativeVoice = true,
                matchedVoiceName = voice?.name,
                matchedVoiceLocale = voice?.locale?.toLanguageTag() ?: "en-US",
                matchedEnginePackage = pkg,
                matchedEngineLabel = engineLabels[pkg] ?: pkg,
                requiresNetwork = voice?.isNetworkConnectionRequired == true,
                dataMissing = false
            )
        } else {
            val missing = engineInstances.values.any { tts ->
                runCatching { tts.isLanguageAvailable(Locale.US) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED) ==
                    TextToSpeech.LANG_MISSING_DATA
            }
            EnglishVoiceStatus(
                hasNativeVoice = false,
                dataMissing = missing
            )
        }

        _state.update {
            it.copy(
                englishStatus = status,
                availableEngines = engines.sortedByDescending { e -> e.isDefault },
                discoveredVoices = sortedVoices
            )
        }
    }

    private fun isEnglishLanguageAvailable(tts: TextToSpeech): Boolean {
        val availability = runCatching { tts.isLanguageAvailable(Locale.US) }
            .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        return availability >= TextToSpeech.LANG_AVAILABLE
    }

    private fun selectBestEnglishEngine(): Triple<String, TextToSpeech, Voice?>? {
        val preferred = preferredEnginePackage
        if (!preferred.isNullOrBlank()) {
            engineInstances[preferred]?.let { tts ->
                val voice = VoiceMatcher.matchBestEnglishVoice(runCatching { tts.voices }.getOrNull())
                if (voice != null || isEnglishLanguageAvailable(tts)) {
                    return Triple(preferred, tts, voice)
                }
            }
        }

        var bestOffline: Triple<String, TextToSpeech, Voice?>? = null
        var bestAny: Triple<String, TextToSpeech, Voice?>? = null
        val defaultPkg = runCatching { defaultTts?.defaultEngine }.getOrNull()

        // Prefer non-espeak natural system engines first when multiple engines offer English
        val orderedEntries = engineInstances.entries.sortedWith(
            compareByDescending<Map.Entry<String, TextToSpeech>> { it.key == defaultPkg }
                .thenBy { it.key.contains("espeak", ignoreCase = true) }
        )

        for ((pkg, tts) in orderedEntries) {
            val voice = VoiceMatcher.matchBestEnglishVoice(runCatching { tts.voices }.getOrNull())
            if (voice != null) {
                val candidate = Triple(pkg, tts, voice)
                if (!voice.isNetworkConnectionRequired) {
                    if (bestOffline == null) bestOffline = candidate
                } else if (bestAny == null) {
                    bestAny = candidate
                }
            } else if (bestAny == null && isEnglishLanguageAvailable(tts)) {
                bestAny = Triple(pkg, tts, null)
            }
        }
        return bestOffline ?: bestAny
    }

    fun speak(
        rawText: String,
        overrideRate: Float? = null,
        isDiagnosticTest: Boolean = false
    ) {
        val current = _state.value
        if (!current.soundEnabled && !isDiagnosticTest) return

        val cleaned = VoiceMatcher.prepareTextForSpeech(rawText)
        if (cleaned.isBlank()) return

        if (!current.voicesLoaded) {
            pendingSpeech = PendingSpeechRequest(cleaned, overrideRate, isDiagnosticTest)
            return
        }

        speakInternal(cleaned, overrideRate, isDiagnosticTest)
    }

    private fun speakInternal(cleaned: String, overrideRate: Float?, isDiagnosticTest: Boolean) {
        stopPlayback(clearPaused = true)
        val key = VoiceMatcher.normalizeAudioKey(cleaned)
        val selected = selectBestEnglishEngine()
        if (selected == null) {
            val missing = _state.value.englishStatus.dataMissing
            _state.update {
                it.copy(
                    activeKey = key,
                    activeState = AudioPlaybackState.UNAVAILABLE,
                    noticeMessage = if (missing) {
                        "English voice data is missing. Open Android TTS settings to download it."
                    } else {
                        "No English Text-to-Speech voice was found on this device."
                    },
                    noticeAction = if (missing) SpeechNoticeAction.INSTALL_TTS_DATA else SpeechNoticeAction.OPEN_TTS_SETTINGS,
                    playbackTest = if (isDiagnosticTest) {
                        PlaybackTestRecord(PlaybackTestStatus.UNAVAILABLE, "No English voice available")
                    } else it.playbackTest
                )
            }
            return
        }

        val (_, tts, voice) = selected
        pausedText = cleaned
        pausedOverrideRate = overrideRate
        activeTts = tts
        isTestUtterance = isDiagnosticTest
        val utteranceId = UUID.randomUUID().toString()
        activeUtteranceId = utteranceId

        requestAudioFocus()
        tts.setSpeechRate((overrideRate ?: _state.value.speechRate).coerceIn(0.6f, 1.3f))
        if (voice != null) {
            runCatching { tts.voice = voice }
        } else {
            runCatching { tts.language = Locale.US }
        }

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, _state.value.volume.coerceIn(0f, 1f))
        }

        _state.update {
            it.copy(
                activeKey = key,
                activeState = AudioPlaybackState.PLAYING,
                isPaused = false,
                pausedText = cleaned,
                noticeMessage = null,
                noticeAction = SpeechNoticeAction.NONE,
                playbackTest = if (isDiagnosticTest) {
                    PlaybackTestRecord(PlaybackTestStatus.PLAYING, "Speaking...")
                } else it.playbackTest
            )
        }

        val result = runCatching {
            tts.speak(cleaned, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        }.getOrDefault(TextToSpeech.ERROR)

        if (result == TextToSpeech.ERROR) {
            abandonAudioFocus()
            _state.update {
                it.copy(
                    activeKey = key,
                    activeState = AudioPlaybackState.ERROR,
                    noticeMessage = "English audio playback failed. Please try again.",
                    playbackTest = if (isDiagnosticTest) {
                        PlaybackTestRecord(PlaybackTestStatus.FAILED, "Engine returned ERROR")
                    } else it.playbackTest
                )
            }
        }
    }

    fun pausePlayback() {
        val text = pausedText ?: return
        activeTts?.stop()
        abandonAudioFocus()
        _state.update {
            it.copy(
                activeState = AudioPlaybackState.IDLE,
                isPaused = true,
                pausedText = text
            )
        }
    }

    fun resumePlayback() {
        val text = pausedText ?: return
        speakInternal(text, pausedOverrideRate, isDiagnosticTest = false)
    }

    fun stopPlayback(clearPaused: Boolean = true) {
        pendingSpeech = null
        activeUtteranceId = null
        activeTts?.stop()
        activeTts = null
        abandonAudioFocus()
        if (clearPaused) {
            pausedText = null
            pausedOverrideRate = null
        }
        _state.update {
            it.copy(
                activeKey = null,
                activeState = AudioPlaybackState.IDLE,
                isPaused = if (clearPaused) false else it.isPaused,
                pausedText = if (clearPaused) null else it.pausedText
            )
        }
    }

    fun dismissNotice() {
        _state.update { it.copy(noticeMessage = null, noticeAction = SpeechNoticeAction.NONE) }
    }

    fun openInstallTtsData() {
        try {
            val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            openTtsSettings()
        }
    }

    fun openTtsSettings() {
        try {
            val intent = Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        } catch (_: Exception) {
            runCatching {
                appContext.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    private fun attachListener(tts: TextToSpeech) {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                if (utteranceId != activeUtteranceId) return
                mainHandler.post {
                    _state.update { it.copy(activeState = AudioPlaybackState.PLAYING) }
                }
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId != activeUtteranceId) return
                val wasTest = isTestUtterance
                mainHandler.post {
                    abandonAudioFocus()
                    activeUtteranceId = null
                    _state.update {
                        it.copy(
                            activeKey = null,
                            activeState = AudioPlaybackState.IDLE,
                            isPaused = false,
                            pausedText = null,
                            playbackTest = if (wasTest) {
                                PlaybackTestRecord(
                                    PlaybackTestStatus.SUCCEEDED,
                                    it.englishStatus.matchedVoiceLocale ?: "en-US"
                                )
                            } else it.playbackTest
                        )
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handleError(utteranceId, "Speech playback error")
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                handleError(utteranceId, "Error code $errorCode")
            }

            private fun handleError(utteranceId: String?, detail: String) {
                if (utteranceId != activeUtteranceId) return
                val wasTest = isTestUtterance
                mainHandler.post {
                    abandonAudioFocus()
                    activeUtteranceId = null
                    _state.update {
                        it.copy(
                            activeKey = null,
                            activeState = AudioPlaybackState.ERROR,
                            noticeMessage = "English speech playback failed ($detail).",
                            playbackTest = if (wasTest) {
                                PlaybackTestRecord(PlaybackTestStatus.FAILED, detail)
                            } else it.playbackTest
                        )
                    }
                }
            }
        })
    }

    private fun requestAudioFocus() {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .build()
            focusRequest = req
            audioManager.requestAudioFocus(req)
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            focusRequest = null
        }
    }

    private fun releaseEngines() {
        stopPlayback(clearPaused = true)
        engineInstances.values.distinct().forEach { runCatching { it.shutdown() } }
        engineInstances.clear()
        engineLabels.clear()
        engineReady.clear()
        defaultTts = null
    }

    fun release() {
        releaseEngines()
    }
}
