package com.remindo.app.platform.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.remindo.app.platform.telecom.gateway.ReminderTelecomGateway

/**
 * Counts distinct vertical feed-scroll gestures on supported short-video surfaces.
 * Accessibility must be explicitly enabled by the device owner.
 */
class RemindoAccessibilityService : AccessibilityService() {
    private var lastCountedScrollAt = 0L
    private var reelSwipeCount = 0
    private var lastCallAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (!getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, false)) {
            reelSwipeCount = 0
            return
        }

        val packageName = event.packageName?.toString() ?: return
        if (packageName !in SUPPORTED_PACKAGES) return
        if (event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return

        val now = System.currentTimeMillis()
        if (now - lastCountedScrollAt < SCROLL_DEBOUNCE_MS) return
        if (!isShortVideoSurface(rootInActiveWindow, packageName)) return

        lastCountedScrollAt = now
        reelSwipeCount += 1
        Log.d(TAG, "Short-video swipe counted: $reelSwipeCount/10 ($packageName)")

        if (reelSwipeCount >= TARGET_SWIPES && now - lastCallAt >= CALL_COOLDOWN_MS) {
            val requested = ReminderTelecomGateway.requestIncomingCall(
                context = this,
                title = "Doom Scrolling Alert",
                callerName = "Remindo",
                spokenMessage = "You have watched ten short videos. Take a mindful break.",
                speechLanguage = "en"
            )
            if (requested) {
                lastCallAt = now
                reelSwipeCount = 0
            } else {
                // Keep the threshold reached and retry on a later eligible swipe.
                reelSwipeCount = TARGET_SWIPES
                Log.w(TAG, "Could not request the Doom Scrolling awareness call")
            }
        }
    }

    private fun isShortVideoSurface(root: AccessibilityNodeInfo?, packageName: String): Boolean {
        if (root == null) return false
        val markers = when (packageName) {
            YOUTUBE -> listOf("shorts")
            INSTAGRAM -> listOf("reels", "reel")
            SNAPCHAT -> listOf("spotlight")
            else -> emptyList()
        }
        return containsMarker(root, markers, 0)
    }

    private fun containsMarker(
        node: AccessibilityNodeInfo,
        markers: List<String>,
        depth: Int
    ): Boolean {
        if (depth > MAX_NODE_DEPTH) return false
        val text = buildString {
            node.text?.let { append(it).append(' ') }
            node.contentDescription?.let { append(it) }
        }.lowercase()
        if (markers.any { marker -> text.contains(marker) }) return true
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            val found = containsMarker(child, markers, depth + 1)
            child.recycle()
            if (found) return true
        }
        return false
    }

    override fun onInterrupt() = Unit

    companion object {
        private const val TAG = "RemindoDoomScroll"
        private const val PREFS = "remindo_doom_scroll"
        private const val KEY_ENABLED = "enabled"
        private const val TARGET_SWIPES = 10
        private const val SCROLL_DEBOUNCE_MS = 900L
        private const val CALL_COOLDOWN_MS = 60_000L
        private const val MAX_NODE_DEPTH = 18
        private const val YOUTUBE = "com.google.android.youtube"
        private const val INSTAGRAM = "com.instagram.android"
        private const val SNAPCHAT = "com.snapchat.android"
        private val SUPPORTED_PACKAGES = setOf(YOUTUBE, INSTAGRAM, SNAPCHAT)
    }
}
