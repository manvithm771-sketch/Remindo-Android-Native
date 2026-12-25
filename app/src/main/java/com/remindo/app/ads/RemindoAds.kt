package com.remindo.app.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdPreloader
import com.google.android.libraries.ads.mobile.sdk.interstitial.PreloadConfiguration
import com.remindo.app.BuildConfig
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Central AdMob entry point. Debug builds use Google's sample app/ad units;
 * release builds use the publisher's production IDs.
 */
object RemindoAds {
    private val initializationStarted = AtomicBoolean(false)
    private val interstitialPreloadStarted = AtomicBoolean(false)

    fun initialize(context: Context) {
        if (!initializationStarted.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        Thread {
            MobileAds.initialize(
                appContext,
                InitializationConfig.Builder(BuildConfig.ADMOB_APP_ID).build()
            ) {
                preloadInterstitial()
            }
        }.start()
    }

    private fun preloadInterstitial() {
        if (!interstitialPreloadStarted.compareAndSet(false, true)) return
        val adUnitId = BuildConfig.ADMOB_INTERSTITIAL_UNIT_ID
        val request = AdRequest.Builder(adUnitId).build()
        InterstitialAdPreloader.start(adUnitId, PreloadConfiguration(request))
    }

    /** Shows an available ad only; saving/navigation never waits for an ad to load. */
    fun showInterstitial(context: Context) {
        val activity = context.findActivity() ?: return
        val ad = InterstitialAdPreloader.pollAd(BuildConfig.ADMOB_INTERSTITIAL_UNIT_ID) ?: return
        ad.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdShowedFullScreenContent() = Unit
            override fun onAdDismissedFullScreenContent() = Unit
            override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) = Unit
            override fun onAdImpression() = Unit
            override fun onAdClicked() = Unit
        }
        ad.show(activity)
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
