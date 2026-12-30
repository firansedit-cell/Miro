package com.example.ads

import android.app.Activity

/**
 * Approved, non-intrusive placements where a parent/guardian may later enable real ads.
 *
 * Core learning rule: Never place ads inside an active lesson, phonics chart, AI Tutor
 * session, or mid-question inside a game.
 */
enum class AdPlacement(val placementId: String, val supportsBanner: Boolean, val supportsInterstitial: Boolean) {
    /** Optional transition only after a completed game round when moving to a new challenge. */
    BETWEEN_GAME_ROUNDS(
        placementId = "between_game_rounds",
        supportsBanner = false,
        supportsInterstitial = true
    ),

    /** Optional footer slot at the very bottom of the Progress & Stars screen. */
    PROGRESS_BANNER(
        placementId = "progress_banner",
        supportsBanner = true,
        supportsInterstitial = false
    ),

    /** Optional footer slot at the bottom of the Home screen below all learning cards. */
    HOME_FOOTER_OPTIONAL(
        placementId = "home_footer_optional",
        supportsBanner = true,
        supportsInterstitial = false
    )
}

/**
 * Outcome returned by [AdsController.maybeShowInterstitial].
 * Callers must always continue the user's learning flow regardless of outcome.
 */
sealed interface AdShowResult {
    data class Skipped(val reason: String) : AdShowResult
    data class Shown(val placement: AdPlacement) : AdShowResult
    data class Unavailable(val reason: String) : AdShowResult
}

/**
 * Family-safe guardrails kept separate from UI so a guardian can enforce compliant
 * frequency caps and child-directed treatment before enabling any real ad SDK.
 */
data class AdPolicy(
    val adsEnabled: Boolean = false,
    val childDirectedTreatment: Boolean = true,
    val minRoundsBetweenInterstitials: Int = 2,
    val minSecondsBetweenInterstitials: Long = 120L,
    val maxInterstitialsPerSession: Int = 3,
    val neverInterruptLessons: Boolean = true
)

/**
 * Clean abstraction keeping Miranol 100% free and ad-SDK-free by default while allowing
 * a parent/guardian to plug in a real SDK later (e.g., Google Mobile Ads / AdMob)
 * without refactoring any Compose screen.
 *
 * ### How a parent/guardian can plug in a real SDK later
 * 1. Add the chosen ad SDK dependency in `app/build.gradle.kts` (plus its manifest metadata).
 * 2. Configure child-directed / family-safe settings BEFORE loading ads:
 *    - Example (AdMob):
 *      `RequestConfiguration.Builder()`
 *      `.setTagForChildDirectedTreatment(TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)`
 *      `.setMaxAdContentRating(MAX_AD_CONTENT_RATING_G)`
 * 3. Create a class implementing `AdsController` that honors [policy] frequency caps and
 *    skips requests whenever the device is offline or parental consent is not granted.
 * 4. Pass that implementation into `MiranolApp(adsController = ...)`.
 *    Zero changes are required inside Games, Lessons, Progress, or Home screens.
 */
interface AdsController {
    val policy: AdPolicy

    /** Returns true only when a live ad SDK is configured and allowed to render a banner. */
    fun shouldShowBanner(placement: AdPlacement): Boolean

    /** Called once after a learner finishes a game round so frequency caps can advance. */
    fun recordRoundCompleted(placement: AdPlacement = AdPlacement.BETWEEN_GAME_ROUNDS)

    /**
     * Optional non-blocking interstitial hook invoked between rounds.
     * MUST always call [onComplete] so navigation is never stuck.
     */
    fun maybeShowInterstitial(
        placement: AdPlacement,
        activity: Activity?,
        onComplete: (AdShowResult) -> Unit
    )
}

/**
 * Default free, offline-safe, zero-network implementation used by Miranol.
 * Makes zero SDK calls, collects zero tracking data, and never shows fake ad banners.
 */
class NoOpAdsController(
    override val policy: AdPolicy = AdPolicy(adsEnabled = false)
) : AdsController {

    var roundsSinceLastCheck: Int = 0
        private set

    var interstitialChecks: Int = 0
        private set

    override fun shouldShowBanner(placement: AdPlacement): Boolean = false

    override fun recordRoundCompleted(placement: AdPlacement) {
        roundsSinceLastCheck += 1
    }

    override fun maybeShowInterstitial(
        placement: AdPlacement,
        activity: Activity?,
        onComplete: (AdShowResult) -> Unit
    ) {
        interstitialChecks += 1
        val reason = if (!policy.adsEnabled) {
            "Ads disabled (free no-op mode)"
        } else {
            "No ad SDK attached"
        }
        onComplete(AdShowResult.Skipped(reason))
    }
}
