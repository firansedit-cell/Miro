package com.example.audio

import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale

object VoiceMatcher {

    /**
     * Generates a stable lowercase lookup key for tracking active playback button states.
     */
    fun normalizeAudioKey(text: String): String {
        val cleaned = text
            .trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("[«»\"“”'’‘`!?.,·—–()\\[\\]{}]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return cleaned.ifEmpty { text.trim() }
    }

    /**
     * Cleans decorative symbols and numeric prefixes so English TTS reads cleanly.
     */
    fun prepareTextForSpeech(text: String): String {
        return text.trim()
            .replace(Regex("^\\d+\\s*[·\\-–—:]\\s*"), "")
            .replace("«", "")
            .replace("»", "")
            .replace("·", ", ")
            .replace("—", ", ")
            .replace("–", ", ")
            .replace("→", " ")
            .replace("=", " ")
            .replace(Regex("\\s+,"), ",")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    /**
     * Verifies whether a Locale represents English (`en`, `eng`, `en-*`).
     */
    fun isEnglishLocale(locale: Locale?): Boolean {
        if (locale == null) return false
        val lang = locale.language.orEmpty().lowercase(Locale.ROOT)
        val tag = locale.toLanguageTag().orEmpty().lowercase(Locale.ROOT)
        return lang == "en" || lang == "eng" || tag.startsWith("en-")
    }

    /**
     * Verifies whether an Android TTS [Voice] genuinely represents English.
     */
    fun isEnglishVoice(voice: Voice?): Boolean {
        if (voice == null) return false
        if (isEnglishLocale(voice.locale)) return true
        val lowerName = voice.name.orEmpty().lowercase(Locale.ROOT)
        return lowerName == "en" ||
            lowerName == "eng" ||
            lowerName.startsWith("en-") ||
            lowerName.startsWith("en_") ||
            lowerName.contains("-en-") ||
            lowerName.contains("_en_")
    }

    fun isVoiceNotInstalled(voice: Voice): Boolean {
        val features = voice.features ?: return false
        return features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
    }

    /**
     * Selects the highest-quality authentic English voice from [voices].
     * Strongly prefers offline natural voices (en-US / en-GB / other en-*).
     */
    fun matchBestEnglishVoice(
        voices: Collection<Voice>?,
        allowNetworkVoices: Boolean = true
    ): Voice? {
        if (voices.isNullOrEmpty()) return null
        val candidates = voices.filter { voice ->
            isEnglishVoice(voice) &&
                !isVoiceNotInstalled(voice) &&
                (allowNetworkVoices || !voice.isNetworkConnectionRequired)
        }
        if (candidates.isEmpty()) return null

        return candidates.maxByOrNull { voice ->
            var score = 0
            if (!voice.isNetworkConnectionRequired) score += 200
            val country = voice.locale?.country.orEmpty().uppercase(Locale.ROOT)
            when (country) {
                "US" -> score += 60
                "GB" -> score += 50
                "AU", "CA", "NZ", "IE" -> score += 40
                else -> score += 25
            }
            score += voice.quality.coerceIn(0, 500) / 10
            val name = voice.name.orEmpty().lowercase(Locale.ROOT)
            if (name.contains("local") || name.contains("enhanced") || name.contains("neural")) {
                score += 25
            }
            score
        }
    }

    fun shouldOfferInstallData(status: EnglishVoiceStatus): Boolean =
        !status.hasNativeVoice && status.dataMissing
}
