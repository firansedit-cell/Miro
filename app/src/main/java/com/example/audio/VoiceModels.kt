package com.example.audio

enum class AudioPlaybackState {
    IDLE,
    PLAYING,
    UNAVAILABLE,
    ERROR
}

enum class SpeechNoticeAction {
    NONE,
    INSTALL_TTS_DATA,
    OPEN_TTS_SETTINGS
}

enum class PlaybackTestStatus {
    NOT_TESTED,
    PLAYING,
    SUCCEEDED,
    UNAVAILABLE,
    FAILED
}

data class EngineInfo(
    val packageName: String,
    val label: String,
    val isDefault: Boolean,
    val supportsEnglish: Boolean = false,
    val matchedVoiceName: String? = null
)

data class DiscoveredVoiceInfo(
    val name: String,
    val languageCode: String,
    val enginePackage: String,
    val engineLabel: String,
    val requiresNetwork: Boolean,
    val isInstalled: Boolean,
    val matchesEnglish: Boolean = false
)

data class PlaybackTestRecord(
    val status: PlaybackTestStatus = PlaybackTestStatus.NOT_TESTED,
    val detail: String = ""
)

data class EnglishVoiceStatus(
    val hasNativeVoice: Boolean = false,
    val matchedVoiceName: String? = null,
    val matchedVoiceLocale: String? = null,
    val matchedEnginePackage: String? = null,
    val matchedEngineLabel: String? = null,
    val requiresNetwork: Boolean = false,
    val dataMissing: Boolean = false
) {
    val canSpeak: Boolean
        get() = hasNativeVoice

    val badgeLabel: String
        get() = when {
            hasNativeVoice && !requiresNetwork -> "Ready · Offline"
            hasNativeVoice -> "Ready · Online"
            dataMissing -> "Install Voice Data"
            else -> "Voice Unavailable"
        }

    val summary: String
        get() = when {
            hasNativeVoice && !requiresNetwork ->
                "English voice ready (${matchedVoiceLocale ?: "en-US"})${matchedEngineLabel?.let { " via $it" }.orEmpty()}"
            hasNativeVoice ->
                "English network voice matched (${matchedVoiceLocale ?: "en-US"})${matchedEngineLabel?.let { " via $it" }.orEmpty()}"
            dataMissing ->
                "English voice data needs to be downloaded in Android TTS settings."
            else ->
                "No English voice detected on this device. Open Android TTS settings to enable one."
        }
}

data class SpeechUiState(
    val soundEnabled: Boolean = true,
    val volume: Float = 1.0f,
    val speechRate: Float = 0.92f,
    val autoSpeak: Boolean = true,
    val ttsInitialized: Boolean = false,
    val voicesLoaded: Boolean = false,
    val enginesTotal: Int = 0,
    val enginesReady: Int = 0,
    val isPaused: Boolean = false,
    val pausedText: String? = null,
    val activeKey: String? = null,
    val activeState: AudioPlaybackState = AudioPlaybackState.IDLE,
    val noticeMessage: String? = null,
    val noticeAction: SpeechNoticeAction = SpeechNoticeAction.NONE,
    val englishStatus: EnglishVoiceStatus = EnglishVoiceStatus(),
    val availableEngines: List<EngineInfo> = emptyList(),
    val discoveredVoices: List<DiscoveredVoiceInfo> = emptyList(),
    val playbackTest: PlaybackTestRecord = PlaybackTestRecord()
) {
    fun stateForKey(key: String): AudioPlaybackState =
        if (activeKey == key) activeState else AudioPlaybackState.IDLE
}
