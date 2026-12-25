package com.remindo.app.features.todo.presentation

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import com.remindo.app.BuildConfig
import java.util.concurrent.atomic.AtomicBoolean

/** Loads one native ad for the To-do List and renders it inside the SDK's NativeAdView. */
@Composable
internal fun TodoNativeAdCard() {
    val context = LocalContext.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(context) {
        val active = AtomicBoolean(true)
        val request = NativeAdRequest.Builder(
            BuildConfig.ADMOB_NATIVE_UNIT_ID,
            listOf(NativeAd.NativeAdType.NATIVE)
        ).build()

        NativeAdLoader.load(request, object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(loadedAd: NativeAd) {
                Handler(Looper.getMainLooper()).post {
                    if (active.get()) {
                        nativeAd = loadedAd
                    } else {
                        loadedAd.destroy()
                    }
                }
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                // Keep the list unobstructed when an ad is unavailable.
            }
        })

        onDispose {
            active.set(false)
            nativeAd?.destroy()
            nativeAd = null
        }
    }

    nativeAd?.let { loadedAd ->
        AndroidView(
            modifier = Modifier.fillMaxWidth().heightIn(min = 132.dp),
            factory = { viewContext -> createTodoNativeAdView(viewContext, loadedAd) },
            update = { }
        )
    }
}

private fun createTodoNativeAdView(context: Context, ad: NativeAd): NativeAdView {
    val adView = NativeAdView(context)
    adView.background = GradientDrawable().apply {
        setColor(AndroidColor.rgb(255, 247, 231))
        cornerRadius = 22f * context.resources.displayMetrics.density
        setStroke(
            (1f * context.resources.displayMetrics.density).toInt().coerceAtLeast(1),
            AndroidColor.rgb(192, 157, 113)
        )
    }

    val density = context.resources.displayMetrics.density
    fun dp(value: Int) = (value * density).toInt()
    adView.clipToOutline = true
    fun textView(size: Float, color: Int, bold: Boolean = false) = TextView(context).apply {
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        setPadding(0, dp(2), 0, dp(2))
    }

    val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22), dp(16), dp(22), dp(16))
    }

    val attribution = textView(11f, AndroidColor.rgb(94, 76, 56), true).apply {
        text = "Ad"
        contentDescription = "Advertisement"
    }
    content.addView(attribution, LinearLayout.LayoutParams(-2, -2))

    val headline = textView(17f, AndroidColor.rgb(35, 24, 14), true).apply {
        text = ad.headline.orEmpty()
    }
    content.addView(headline, LinearLayout.LayoutParams(-1, -2))

    val advertiser = textView(12f, AndroidColor.rgb(103, 82, 59)).apply {
        text = ad.advertiser.orEmpty()
    }
    content.addView(advertiser, LinearLayout.LayoutParams(-1, -2))

    ad.icon?.drawable?.let { drawable ->
        val icon = ImageView(context).apply {
            setImageDrawable(drawable)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Advertiser icon"
        }
        content.addView(icon, LinearLayout.LayoutParams(dp(52), dp(52)).apply {
            topMargin = dp(6)
        })
        adView.iconView = icon
    }

    val body = textView(14f, AndroidColor.rgb(65, 52, 39)).apply {
        text = ad.body.orEmpty()
        maxLines = 3
    }
    content.addView(body, LinearLayout.LayoutParams(-1, -2).apply {
        topMargin = dp(5)
    })

    val callToAction = Button(context).apply {
        text = ad.callToAction.orEmpty()
        isAllCaps = false
        gravity = Gravity.CENTER
        minHeight = dp(44)
        setTextColor(AndroidColor.rgb(35, 30, 24))
        setBackgroundColor(AndroidColor.rgb(216, 218, 218))
        visibility = if (ad.callToAction.isNullOrBlank()) View.GONE else View.VISIBLE
    }
    content.addView(callToAction, LinearLayout.LayoutParams(-1, -2).apply {
        topMargin = dp(8)
    })

    adView.addView(content, ViewGroup.LayoutParams(-1, -2))
    adView.headlineView = headline
    adView.advertiserView = advertiser
    adView.bodyView = body
    adView.callToActionView = callToAction
    adView.registerNativeAd(ad, null)
    return adView
}
