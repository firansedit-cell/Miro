package com.example.di

import android.content.Context
import com.example.audio.LiveConversationManager
import com.example.audio.MiranolSpeechEngine
import com.example.data.local.MiranolDatabase
import com.example.data.local.MiranolRepository
import com.example.data.local.SettingsDataStore
import com.example.util.NetworkMonitor

/**
 * Lightweight manual dependency container keeping MIRO ViewModels decoupled
 * and making future Phase 2–6 services (Auth, Sync, Billing, Analytics) easy to inject.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: MiranolDatabase by lazy { MiranolDatabase.getInstance(appContext) }
    val settingsStore: SettingsDataStore by lazy { SettingsDataStore(appContext) }
    val repository: MiranolRepository by lazy { MiranolRepository(database.miranolDao(), settingsStore) }
    val networkMonitor: NetworkMonitor by lazy { NetworkMonitor(appContext) }
    val speechEngine: MiranolSpeechEngine by lazy { MiranolSpeechEngine(appContext) }
    val liveConversation: LiveConversationManager by lazy { LiveConversationManager(appContext) }
}
