package com.remindo.app.platform.telecom.connection

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.util.Log
import android.view.ViewGroup

/**
 * Lightweight system-window promotion shown after a Remindo reminder call has been answered
 * and then disconnected. The window occupies 75% of display height: 50% for promotion and
 * 25% for About Remindo, leaving the top quarter of the underlying app visible.
 */
internal object PostCallPromotionOverlay {
    private const val TAG = "RemindoPostCallAd"

    @Volatile
    private var attachedView: View? = null

    @Volatile
    private var attachedWindowManager: WindowManager? = null

    fun show(context: Context) {
        val appContext = context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(appContext)) {
            Log.w(TAG, "Overlay not shown: display-over-other-apps access is not granted")
            return
        }

        val windowManager = appContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            ?: return

        dismiss()

        val density = appContext.resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        val adSection = LinearLayout(appContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(18), dp(24), dp(22))
            background = GradientDrawable().apply {
                setColor(Color.rgb(250, 223, 182))
                cornerRadii = floatArrayOf(
                    dp(26).toFloat(), dp(26).toFloat(),
                    dp(26).toFloat(), dp(26).toFloat(),
                    0f, 0f, 0f, 0f
                )
            }
        }

        val topBar = LinearLayout(appContext).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val promotionLabel = TextView(appContext).apply {
            text = "PROMOTION"
            setTextColor(Color.rgb(93, 69, 42))
            textSize = 12f
            letterSpacing = 0.12f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        topBar.addView(
            promotionLabel,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        val closeButton = TextView(appContext).apply {
            text = "✕"
            textSize = 22f
            setTextColor(Color.rgb(64, 55, 45))
            gravity = Gravity.CENTER
            contentDescription = "Close promotion"
            setPadding(dp(12), dp(4), dp(4), dp(4))
            isClickable = true
            isFocusable = true
        }
        topBar.addView(closeButton)
        adSection.addView(topBar)

        val adContent = LinearLayout(appContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(20), dp(18), dp(20))
        }
        val adTitle = TextView(appContext).apply {
            text = "Advertisement"
            setTextColor(Color.rgb(55, 48, 39))
            textSize = 25f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }
        val adDescription = TextView(appContext).apply {
            text = "Promotional content will appear here."
            setTextColor(Color.rgb(105, 87, 65))
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, 0)
        }
        adContent.addView(adTitle)
        adContent.addView(adDescription)
        adSection.addView(
            adContent,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val aboutSection = LinearLayout(appContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(26), dp(18), dp(26), dp(22))
            background = GradientDrawable().apply {
                setColor(Color.rgb(225, 241, 222))
                cornerRadii = floatArrayOf(
                    0f, 0f, 0f, 0f,
                    dp(26).toFloat(), dp(26).toFloat(),
                    dp(26).toFloat(), dp(26).toFloat()
                )
            }
        }
        val aboutTitle = TextView(appContext).apply {
            text = "About Remindo"
            setTextColor(Color.rgb(35, 65, 43))
            textSize = 20f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        val aboutDescription = TextView(appContext).apply {
            text = "Never miss what matters. Remindo helps you keep track of reminders, tasks and the things that matter every day."
            setTextColor(Color.rgb(58, 78, 61))
            textSize = 14f
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(0, dp(8), 0, 0)
        }
        aboutSection.addView(aboutTitle)
        aboutSection.addView(aboutDescription)

        val card = LinearLayout(appContext).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                cornerRadius = dp(26).toFloat()
            }
            clipToOutline = true
            elevation = dp(12).toFloat()
        }
        card.addView(
            adSection,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                2f
            )
        )
        card.addView(
            aboutSection,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
        closeButton.setOnClickListener { dismiss() }

        val displayHeight = appContext.resources.displayMetrics.heightPixels
        val popupHeight = (displayHeight * 0.75f).toInt()
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            popupHeight,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            windowAnimations = android.R.style.Animation_Dialog
        }

        try {
            windowManager.addView(card, params)
            attachedWindowManager = windowManager
            attachedView = card
            Log.i(TAG, "Post-call promotion displayed at 75% of display height")
        } catch (error: Exception) {
            Log.e(TAG, "Unable to attach post-call promotion overlay", error)
        }
    }

    fun dismiss() {
        val view = attachedView ?: return
        val manager = attachedWindowManager
        attachedView = null
        attachedWindowManager = null
        try {
            manager?.removeView(view)
        } catch (error: Exception) {
            Log.w(TAG, "Promotion overlay was already detached", error)
        }
    }
}
