package com.example

import com.example.audio.AudioPlaybackState
import com.example.audio.DiscoveredVoiceInfo
import com.example.audio.EnglishVoiceStatus
import com.example.audio.PlaybackTestRecord
import com.example.audio.PlaybackTestStatus
import com.example.audio.SpeechUiState
import com.example.audio.VoiceMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class VoiceMatcherTest {

    @Test
    fun normalizeAudioKey_lowercasesAndStripsPunctuation() {
        assertEquals("good morning", VoiceMatcher.normalizeAudioKey("  Good morning!  "))
        assertEquals("thank you very much", VoiceMatcher.normalizeAudioKey("«Thank you, very much?»"))
        assertEquals("cat", VoiceMatcher.normalizeAudioKey("cat..."))
    }

    @Test
    fun prepareTextForSpeech_cleansNumericPrefixesAndSymbols() {
        assertEquals("Apple", VoiceMatcher.prepareTextForSpeech("1 · Apple"))
        assertEquals("Hello, world", VoiceMatcher.prepareTextForSpeech("«Hello — world»"))
        assertEquals("A, Apple", VoiceMatcher.prepareTextForSpeech("A · Apple"))
    }

    @Test
    fun isEnglishLocale_acceptsOnlyEnglishVariants() {
        assertTrue(VoiceMatcher.isEnglishLocale(Locale.US))
        assertTrue(VoiceMatcher.isEnglishLocale(Locale.UK))
        assertTrue(VoiceMatcher.isEnglishLocale(Locale.forLanguageTag("en-AU")))
        assertTrue(VoiceMatcher.isEnglishLocale(Locale.forLanguageTag("en")))
        assertFalse(VoiceMatcher.isEnglishLocale(Locale.FRENCH))
        assertFalse(VoiceMatcher.isEnglishLocale(Locale.GERMAN))
        assertFalse(VoiceMatcher.isEnglishLocale(Locale.forLanguageTag("es-ES")))
        assertFalse(VoiceMatcher.isEnglishLocale(null))
    }

    @Test
    fun englishVoiceStatus_reportsAccurateBadges() {
        val offline = EnglishVoiceStatus(
            hasNativeVoice = true,
            matchedVoiceLocale = "en-US",
            matchedEngineLabel = "Speech Services",
            requiresNetwork = false
        )
        assertTrue(offline.canSpeak)
        assertEquals("Ready · Offline", offline.badgeLabel)
        assertTrue(offline.summary.contains("en-US"))

        val online = EnglishVoiceStatus(
            hasNativeVoice = true,
            matchedVoiceLocale = "en-GB",
            requiresNetwork = true
        )
        assertEquals("Ready · Online", online.badgeLabel)

        val missing = EnglishVoiceStatus(hasNativeVoice = false, dataMissing = true)
        assertFalse(missing.canSpeak)
        assertEquals("Install Voice Data", missing.badgeLabel)
        assertTrue(VoiceMatcher.shouldOfferInstallData(missing))

        val unavailable = EnglishVoiceStatus(hasNativeVoice = false, dataMissing = false)
        assertEquals("Voice Unavailable", unavailable.badgeLabel)
        assertFalse(VoiceMatcher.shouldOfferInstallData(unavailable))
    }

    @Test
    fun speechUiState_tracksActiveKeyAndDefaultsHonestly() {
        val initial = SpeechUiState()
        assertFalse(initial.ttsInitialized)
        assertFalse(initial.voicesLoaded)
        assertFalse(initial.isPaused)
        assertEquals(AudioPlaybackState.IDLE, initial.stateForKey("hello"))
        assertEquals(PlaybackTestStatus.NOT_TESTED, initial.playbackTest.status)

        val active = initial.copy(
            activeKey = "hello",
            activeState = AudioPlaybackState.PLAYING,
            playbackTest = PlaybackTestRecord(PlaybackTestStatus.PLAYING, "Testing"),
            discoveredVoices = listOf(
                DiscoveredVoiceInfo(
                    name = "en-us-x-sfg-local",
                    languageCode = "en-US",
                    enginePackage = "com.google.android.tts",
                    engineLabel = "Speech Services",
                    requiresNetwork = false,
                    isInstalled = true,
                    matchesEnglish = true
                )
            )
        )
        assertEquals(AudioPlaybackState.PLAYING, active.stateForKey("hello"))
        assertEquals(AudioPlaybackState.IDLE, active.stateForKey("world"))
        assertEquals(1, active.discoveredVoices.size)
        assertTrue(active.discoveredVoices.first().matchesEnglish)
    }
}
