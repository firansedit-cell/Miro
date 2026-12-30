package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.miroPrefs: DataStore<Preferences> by preferencesDataStore(name = "miranol_settings")

data class UserSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val dailyGoalTarget: Int = 5,
    val soundEnabled: Boolean = true,
    val volume: Float = 1.0f,
    val speechRate: Float = 0.92f,
    val autoSpeak: Boolean = true,
    val showPhoneticGuides: Boolean = true,
    val preferredEnglishEngine: String? = null,
    val learnerName: String = "Learner"
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DAILY_GOAL_TARGET = intPreferencesKey("daily_goal_target")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOLUME = floatPreferencesKey("volume")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val SHOW_PHONETICS = booleanPreferencesKey("show_phonetic_guides")
        val PREF_EN_ENGINE = stringPreferencesKey("preferred_english_engine")
        val LEARNER_NAME = stringPreferencesKey("learner_name")
    }

    val settingsFlow: Flow<UserSettings> = context.miroPrefs.data.map { prefs ->
        UserSettings(
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE]),
            dailyGoalTarget = (prefs[Keys.DAILY_GOAL_TARGET] ?: 5).coerceIn(3, 20),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            volume = (prefs[Keys.VOLUME] ?: 1.0f).coerceIn(0f, 1f),
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 0.92f).coerceIn(0.6f, 1.3f),
            autoSpeak = prefs[Keys.AUTO_SPEAK] ?: true,
            showPhoneticGuides = prefs[Keys.SHOW_PHONETICS] ?: true,
            preferredEnglishEngine = prefs[Keys.PREF_EN_ENGINE]?.takeIf { it.isNotBlank() },
            learnerName = prefs[Keys.LEARNER_NAME]?.ifBlank { "Learner" } ?: "Learner"
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.miroPrefs.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setDailyGoalTarget(target: Int) {
        context.miroPrefs.edit { it[Keys.DAILY_GOAL_TARGET] = target.coerceIn(3, 20) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.miroPrefs.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVolume(volume: Float) {
        context.miroPrefs.edit { it[Keys.VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.miroPrefs.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.3f) }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.miroPrefs.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun setShowPhonetics(enabled: Boolean) {
        context.miroPrefs.edit { it[Keys.SHOW_PHONETICS] = enabled }
    }

    suspend fun setPreferredEnglishEngine(packageName: String?) {
        context.miroPrefs.edit {
            if (packageName.isNullOrBlank()) it.remove(Keys.PREF_EN_ENGINE)
            else it[Keys.PREF_EN_ENGINE] = packageName
        }
    }

    suspend fun setLearnerName(name: String) {
        context.miroPrefs.edit { it[Keys.LEARNER_NAME] = name.trim().take(28) }
    }
}
