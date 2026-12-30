package com.example.util

import kotlin.math.max
import kotlin.math.min

data class PronunciationResult(
    val spokenText: String,
    val targetText: String,
    val scorePercent: Int,
    val verdict: Verdict
) {
    enum class Verdict {
        EXCELLENT,
        GOOD,
        KEEP_TRYING
    }
}

/**
 * Pure Kotlin similarity scorer comparing recognized speech against a target word or phrase.
 */
object PronunciationScorer {

    fun normalize(text: String): String =
        text.lowercase()
            .replace(Regex("[\\p{Punct}«»“”‘’።፣፤፥፦፧]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    fun score(spoken: String, target: String): PronunciationResult {
        val normSpoken = normalize(spoken)
        val normTarget = normalize(target)
        if (normSpoken.isEmpty() || normTarget.isEmpty()) {
            return PronunciationResult(spoken, target, 0, PronunciationResult.Verdict.KEEP_TRYING)
        }
        val dist = levenshtein(normSpoken, normTarget)
        val maxLen = max(normSpoken.length, normTarget.length).coerceAtLeast(1)
        val pct = (((maxLen - dist).toFloat() / maxLen) * 100f).toInt().coerceIn(0, 100)
        val verdict = when {
            pct >= 80 -> PronunciationResult.Verdict.EXCELLENT
            pct >= 55 -> PronunciationResult.Verdict.GOOD
            else -> PronunciationResult.Verdict.KEEP_TRYING
        }
        return PronunciationResult(spoken, target, pct, verdict)
    }

    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
            }
            System.arraycopy(curr, 0, prev, 0, prev.size)
        }
        return prev[b.length]
    }
}
