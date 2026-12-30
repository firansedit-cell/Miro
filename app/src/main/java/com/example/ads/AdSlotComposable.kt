package com.example.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Isolated Compose hook for optional banner ad placements.
 *
 * Under the default [NoOpAdsController], this composable renders NOTHING so Miranol stays
 * completely clean, uncluttered, and ad-free for learners.
 *
 * When a parent/guardian wires a real SDK implementation of [AdsController], replace the
 * commented branch inside this single composable with the SDK's `AndroidView` banner.
 */
@Composable
fun OptionalAdBanner(
    controller: AdsController,
    placement: AdPlacement,
    modifier: Modifier = Modifier
) {
    if (!placement.supportsBanner || !controller.shouldShowBanner(placement)) {
        return
    }
    // Guardian integration point:
    // Mount your real SDK banner view here (using modifier) only when
    // controller.shouldShowBanner(placement) returns true and parental consent is recorded.
    // Example (AdMob):
    // AndroidView(
    //     modifier = modifier.fillMaxWidth(),
    //     factory = { ctx -> AdView(ctx).apply { adUnitId = ...; loadAd(AdRequest.Builder().build()) } }
    // )
}
