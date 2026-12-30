package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LiveConversationUiState
import com.example.audio.SpeechNoticeAction
import com.example.audio.SpeechUiState
import com.example.data.local.DailyStreakEntity
import com.example.data.local.GameHighScoreEntity
import com.example.data.local.GameHistoryEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.MiranolRepository
import com.example.data.local.UserSettings
import com.example.data.model.AchievementBadge
import com.example.data.model.Difficulty
import com.example.data.model.GameType
import com.example.data.model.LearnerLevel
import com.example.data.model.MiranolRewards
import com.example.di.AppContainer
import com.example.ui.theme.AppThemeMode
import com.example.util.StreakCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MiranolAppUiState(
    val settings: UserSettings = UserSettings(),
    val lessonProgress: List<LessonProgressEntity> = emptyList(),
    val gameHistory: List<GameHistoryEntity> = emptyList(),
    val gameStars: Int = 0,
    val masteredCount: Int = 0,
    val streaks: List<DailyStreakEntity> = emptyList(),
    val highScores: List<GameHighScoreEntity> = emptyList(),
    val isOnline: Boolean = true
) {
    val totalStars: Int
        get() = gameStars + masteredCount

    val activeStreakDays: Int
        get() = StreakCalculator.computeConsecutiveStreak(streaks)

    val longestStreakDays: Int
        get() = StreakCalculator.computeLongestStreak(streaks)

    val todayActivities: Int
        get() {
            val todayKey = MiranolRepository.todayDateKey()
            return streaks.firstOrNull { it.dateKey == todayKey }?.activitiesCompleted ?: 0
        }

    val masteredIds: Set<String>
        get() = lessonProgress.filter { it.mastered }.map { it.itemId }.toSet()

    val bestOverallStreak: Int
        get() = highScores.maxOfOrNull { it.bestStreak } ?: 0

    val learnerLevel: LearnerLevel
        get() = MiranolRewards.levelForStars(totalStars)

    val achievements: List<AchievementBadge>
        get() = MiranolRewards.computeBadges(
            totalStars = totalStars,
            masteredCount = masteredCount,
            consecutiveStreakDays = activeStreakDays,
            bestOverallCombo = bestOverallStreak,
            lessonProgress = lessonProgress,
            gameHistory = gameHistory,
            highScores = highScores
        )

    fun highScoreFor(gameId: String, difficultyId: String): GameHighScoreEntity? {
        val key = GameHighScoreEntity.keyFor(gameId, "en", difficultyId)
        return highScores.firstOrNull { it.scoreKey == key }
    }
}

private data class ProgressSnapshot(
    val lessonProgress: List<LessonProgressEntity>,
    val gameHistory: List<GameHistoryEntity>,
    val gameStars: Int,
    val masteredCount: Int
)

private data class EngagementSnapshot(
    val streaks: List<DailyStreakEntity>,
    val highScores: List<GameHighScoreEntity>,
    val isOnline: Boolean
)

class MiranolViewModel(application: Application) : AndroidViewModel(application) {
    private val container = AppContainer(application)
    private val repository = container.repository
    private val settingsStore = container.settingsStore

    val speechEngine = container.speechEngine
    val liveConversation = container.liveConversation

    val speechState: StateFlow<SpeechUiState> = speechEngine.state
    val liveState: StateFlow<LiveConversationUiState> = liveConversation.state

    private val progressFlow = combine(
        repository.allLessonProgress,
        repository.gameHistory,
        repository.gameStars,
        repository.masteredCount
    ) { lessons, history, stars, mastered ->
        ProgressSnapshot(lessons, history, stars, mastered)
    }

    private val engagementFlow = combine(
        repository.dailyStreaks,
        repository.highScores,
        container.networkMonitor.isOnline
    ) { streaks, scores, online ->
        EngagementSnapshot(streaks, scores, online)
    }

    val appState: StateFlow<MiranolAppUiState> = combine(
        repository.settings,
        progressFlow,
        engagementFlow
    ) { settings, progress, engagement ->
        MiranolAppUiState(
            settings = settings,
            lessonProgress = progress.lessonProgress,
            gameHistory = progress.gameHistory,
            gameStars = progress.gameStars,
            masteredCount = progress.masteredCount,
            streaks = engagement.streaks,
            highScores = engagement.highScores,
            isOnline = engagement.isOnline
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MiranolAppUiState()
    )

    init {
        viewModelScope.launch {
            repository.settings.collect { settings ->
                speechEngine.updatePreferences(
                    soundEnabled = settings.soundEnabled,
                    volume = settings.volume,
                    speechRate = settings.speechRate,
                    autoSpeak = settings.autoSpeak,
                    preferredEnglishEngine = settings.preferredEnglishEngine
                )
            }
        }
    }

    fun speak(text: String, overrideRate: Float? = null, isDiagnosticTest: Boolean = false) {
        speechEngine.speak(text, overrideRate = overrideRate, isDiagnosticTest = isDiagnosticTest)
    }

    fun pauseSpeaking() = speechEngine.pausePlayback()

    fun resumeSpeaking() = speechEngine.resumePlayback()

    fun stopSpeaking() = speechEngine.stopPlayback()

    fun dismissSpeechNotice() = speechEngine.dismissNotice()

    fun handleSpeechNoticeAction(action: SpeechNoticeAction) {
        when (action) {
            SpeechNoticeAction.INSTALL_TTS_DATA -> speechEngine.openInstallTtsData()
            SpeechNoticeAction.OPEN_TTS_SETTINGS -> speechEngine.openTtsSettings()
            SpeechNoticeAction.NONE -> Unit
        }
    }

    fun refreshTtsEngines() = speechEngine.refreshEngines()

    fun startLiveConversation() {
        stopSpeaking()
        liveConversation.startSession()
    }

    fun stopLiveConversation() = liveConversation.stopSession()

    fun toggleLiveMute() = liveConversation.toggleMute()

    fun sendLiveText(text: String) = liveConversation.sendTextMessage(text)

    fun clearLiveTranscript() = liveConversation.clearTranscript()

    fun recordLessonPractice(itemId: String, categoryId: String, markMastered: Boolean = false) {
        viewModelScope.launch {
            repository.recordLessonPractice(itemId, categoryId, markMastered)
        }
    }

    fun recordGameComplete(
        gameType: GameType,
        difficulty: Difficulty,
        score: Int,
        maxScore: Int,
        bestStreak: Int = 0,
        onStarsCalculated: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val earned = repository.recordGameComplete(gameType, difficulty, score, maxScore, bestStreak)
            onStarsCalculated(earned)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    fun setDailyGoalTarget(target: Int) {
        viewModelScope.launch { settingsStore.setDailyGoalTarget(target) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setSoundEnabled(enabled)
            if (!enabled) stopSpeaking()
        }
    }

    fun setVolume(volume: Float) {
        viewModelScope.launch { settingsStore.setVolume(volume) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { settingsStore.setSpeechRate(rate) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setAutoSpeak(enabled) }
    }

    fun setShowPhonetics(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setShowPhonetics(enabled) }
    }

    fun setPreferredEnglishEngine(packageName: String?) {
        viewModelScope.launch { settingsStore.setPreferredEnglishEngine(packageName) }
    }

    fun setLearnerName(name: String) {
        viewModelScope.launch { settingsStore.setLearnerName(name) }
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
    }

    override fun onCleared() {
        super.onCleared()
        speechEngine.release()
        liveConversation.release()
    }
}
