package com.remindo.app.platform.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.remindo.app.platform.telecom.gateway.ReminderTelecomGateway
import java.security.MessageDigest

/**
 * Detects distinct short-form video pages locally through app-specific accessibility
 * surfaces. A video is counted only after a scroll settles and its visible content
 * fingerprint differs from the previous page.
 */
class RemindoAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var pendingCheck: Runnable? = null
    private var activePackage: String? = null
    private var lastCountedFingerprint: String? = null
    private var lastCountedAt = 0L
    private var lastCallAt = 0L
    private var videoCount = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        val preferences = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        videoCount = preferences.getInt(COUNT_KEY, 0).coerceIn(0, TARGET_VIDEOS)
        lastCallAt = preferences.getLong(LAST_CALL_KEY, 0L)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (!getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, false)) {
            resetSession()
            return
        }

        val packageName = event.packageName?.toString() ?: return
        if (packageName !in SUPPORTED_PACKAGES) {
            activePackage = null
            lastCountedFingerprint = null
            cancelPendingCheck()
            return
        }

        // Count only in response to a real scroll event. Content-change events
        // alone (likes, comments, counters, playback UI) must never add a video.
        if (event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return

        val now = System.currentTimeMillis()
        if (now - lastCountedAt < SCROLL_DEBOUNCE_MS) return
        activePackage = packageName
        scheduleSettledPageCheck(
            packageName,
            event.fromIndex,
            event.toIndex,
            event.scrollY,
            event.maxScrollY
        )
    }

    private fun scheduleSettledPageCheck(
        packageName: String,
        fromIndex: Int,
        toIndex: Int,
        scrollY: Int,
        maxScrollY: Int
    ) {
        cancelPendingCheck()
        val check = Runnable {
            pendingCheck = null
            if (!getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean(KEY_ENABLED, false)
            ) return@Runnable

            val root = rootInActiveWindow ?: return@Runnable
            try {
                if (root.packageName?.toString() != packageName ||
                    !isShortVideoSurface(root, packageName)
                ) return@Runnable

                val fingerprint = buildVideoFingerprint(root, fromIndex, toIndex, scrollY, maxScrollY)
                // Some YouTube Shorts versions expose no changing accessibility text
                // or useful scroll indices. A verified Shorts scroll event is still a
                // navigation signal; the debounce prevents event bursts counting twice.
                val effectiveFingerprint = when {
                    fingerprint.isNotBlank() && fingerprint != lastCountedFingerprint -> fingerprint
                    packageName == YOUTUBE && fingerprint.isBlank() ->
                        "youtube-scroll:" + (SystemClock.uptimeMillis() / SCROLL_DEBOUNCE_MS)
                    else -> return@Runnable
                }
                if (effectiveFingerprint == lastCountedFingerprint) return@Runnable

                val now = System.currentTimeMillis()
                if (now - lastCountedAt < SCROLL_DEBOUNCE_MS) return@Runnable

                lastCountedFingerprint = effectiveFingerprint
                lastCountedAt = now
                videoCount = (videoCount + 1).coerceAtMost(TARGET_VIDEOS)
                getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putInt(COUNT_KEY, videoCount)
                    .apply()
                Log.d(TAG, "Distinct short video: $videoCount/$TARGET_VIDEOS ($packageName)")

                if (videoCount >= TARGET_VIDEOS &&
                    now - lastCallAt >= CALL_COOLDOWN_MS
                ) {
                    val requested = ReminderTelecomGateway.requestIncomingCall(
                        context = this,
                        title = "Doom Scrolling Alert",
                        callerName = "Remindo",
                        spokenMessage = "You have watched ten short videos. Take a mindful break.",
                        speechLanguage = "en"
                    )
                    if (requested) {
                        lastCallAt = now
                        videoCount = 0
                        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                            .putLong(LAST_CALL_KEY, lastCallAt)
                            .putInt(COUNT_KEY, 0)
                            .apply()
                        lastCountedFingerprint = null
                    } else {
                        // Keep the threshold reached and retry on a later new video.
                        videoCount = TARGET_VIDEOS
                        Log.w(TAG, "Could not request the Doom Scrolling awareness call")
                    }
                }
            } finally {
                root.recycle()
            }
        }
        pendingCheck = check
        handler.postDelayed(check, PAGE_SETTLE_MS)
    }

    private fun isShortVideoSurface(root: AccessibilityNodeInfo, packageName: String): Boolean {
        val ids = PLAYER_VIEW_IDS[packageName].orEmpty()
        if (containsKnownPlayerId(root, ids, 0)) return true

        val screenHeight = resources.displayMetrics.heightPixels
        val screenWidth = resources.displayMetrics.widthPixels
        val labels = collectVisibleLabels(root, 0).joinToString(" ").lowercase()
        val hasSurfaceMarker = SURFACE_MARKERS[packageName].orEmpty()
            .any { labels.contains(it) }
        if (!hasSurfaceMarker) {
            if (packageName == YOUTUBE) Log.d(TAG, "YouTube scroll ignored: no Shorts marker")
            return false
        }

        val controls = PLAYER_CONTROL_MARKERS.count { marker -> labels.contains(marker) }
        if (controls < MIN_PLAYER_CONTROLS) {
            if (packageName == YOUTUBE) {
                Log.d(TAG, "YouTube scroll ignored: only $controls Shorts controls found")
            }
            return false
        }

        // YouTube Shorts may dispatch scroll events from a pager that is not marked
        // scrollable in its accessibility node. Instagram retains the strict check.
        val hasLargeSurface = hasLargePlayerSurface(
            root, screenWidth, screenHeight, packageName == YOUTUBE, 0
        )
        if (!hasLargeSurface) {
            if (packageName == YOUTUBE) {
                Log.d(TAG, "YouTube scroll ignored: no full-height Shorts player surface")
            }
            return false
        }
        return true
    }

    private fun containsKnownPlayerId(
        node: AccessibilityNodeInfo,
        ids: Set<String>,
        depth: Int
    ): Boolean {
        if (depth > MAX_NODE_DEPTH) return false
        val viewId = node.viewIdResourceName?.lowercase().orEmpty()
        if (node.isVisibleToUser && ids.any { viewId.contains(it) }) return true
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            val found = containsKnownPlayerId(child, ids, depth + 1)
            child.recycle()
            if (found) return true
        }
        return false
    }

    private fun hasLargePlayerSurface(
        node: AccessibilityNodeInfo,
        screenWidth: Int,
        screenHeight: Int,
        allowNonScrollablePager: Boolean,
        depth: Int
    ): Boolean {
        if (depth > MAX_NODE_DEPTH) return false
        if (node.isVisibleToUser && (node.isScrollable || allowNonScrollablePager)) {
            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            val largeEnough = bounds.width() >= screenWidth * MIN_SURFACE_WIDTH_RATIO &&
                bounds.height() >= screenHeight * MIN_SURFACE_HEIGHT_RATIO
            val portraitSurface = bounds.height() >= bounds.width() * MIN_PORTRAIT_SURFACE_RATIO
            if (largeEnough && portraitSurface) return true
        }
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            val found = hasLargePlayerSurface(
                child, screenWidth, screenHeight, allowNonScrollablePager, depth + 1
            )
            child.recycle()
            if (found) return true
        }
        return false
    }

    private fun collectVisibleLabels(
        node: AccessibilityNodeInfo,
        depth: Int
    ): List<String> {
        if (depth > MAX_NODE_DEPTH || !node.isVisibleToUser) return emptyList()
        val labels = ArrayList<String>()
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let(labels::add)
        node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let(labels::add)
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            labels.addAll(collectVisibleLabels(child, depth + 1))
            child.recycle()
        }
        return labels
    }

    private fun buildVideoFingerprint(
        root: AccessibilityNodeInfo,
        fromIndex: Int,
        toIndex: Int,
        scrollY: Int,
        maxScrollY: Int
    ): String {
        val screenHeight = resources.displayMetrics.heightPixels
        val screenWidth = resources.displayMetrics.widthPixels
        val parts = ArrayList<String>()
        collectFingerprintParts(root, parts, screenWidth, screenHeight, 0)
        val textFingerprint = parts
            .map { it.trim().lowercase().replace(Regex("\\s+"), " ") }
            .filter { it.length >= MIN_FINGERPRINT_TEXT_LENGTH }
            .filterNot { text -> CHROME_LABELS.any { text == it } }
            .distinct()
            .take(MAX_FINGERPRINT_PARTS)
            .joinToString("|")
        val positionFingerprint = when {
            fromIndex >= 0 || toIndex >= 0 -> "index:$fromIndex:$toIndex"
            maxScrollY > 0 -> "position:$scrollY:$maxScrollY"
            else -> ""
        }
        val normalized = listOf(textFingerprint, positionFingerprint)
            .filter { it.isNotBlank() }
            .joinToString("|")
        if (normalized.isBlank()) return ""
        return MessageDigest.getInstance("SHA-256")
            .digest(normalized.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    private fun collectFingerprintParts(
        node: AccessibilityNodeInfo,
        output: MutableList<String>,
        screenWidth: Int,
        screenHeight: Int,
        depth: Int
    ) {
        if (depth > MAX_NODE_DEPTH || !node.isVisibleToUser) return
        val bounds = Rect()
        node.getBoundsInScreen(bounds)
        val centerY = bounds.centerY()
        val centerX = bounds.centerX()
        if (bounds.width() > 0 && bounds.height() > 0 &&
            centerY in (screenHeight * FINGERPRINT_TOP_RATIO).toInt()..
                (screenHeight * FINGERPRINT_BOTTOM_RATIO).toInt() &&
            centerX in 0..screenWidth
        ) {
            node.text?.toString()?.takeIf { it.isNotBlank() }?.let(output::add)
            node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let(output::add)
        }
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            collectFingerprintParts(child, output, screenWidth, screenHeight, depth + 1)
            child.recycle()
        }
    }

    private fun cancelPendingCheck() {
        pendingCheck?.let(handler::removeCallbacks)
        pendingCheck = null
    }

    private fun resetSession() {
        cancelPendingCheck()
        videoCount = 0
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(COUNT_KEY, 0)
            .apply()
        activePackage = null
        lastCountedFingerprint = null
        lastCountedAt = 0L
    }

    override fun onInterrupt() {
        cancelPendingCheck()
    }

    companion object {
        private const val TAG = "RemindoDoomScroll"
        private const val PREFS = "remindo_doom_scroll"
        private const val KEY_ENABLED = "enabled"
        private const val COUNT_KEY = "count"
        private const val LAST_CALL_KEY = "last_call_at"
        private const val TARGET_VIDEOS = 10
        private const val PAGE_SETTLE_MS = 2_000L
        private const val SCROLL_DEBOUNCE_MS = 1_000L
        private const val CALL_COOLDOWN_MS = 60_000L
        private const val MAX_NODE_DEPTH = 22
        private const val MIN_PLAYER_CONTROLS = 2
        private const val MIN_SURFACE_WIDTH_RATIO = 0.72f
        private const val MIN_SURFACE_HEIGHT_RATIO = 0.62f
        private const val MIN_PORTRAIT_SURFACE_RATIO = 0.90f
        private const val FINGERPRINT_TOP_RATIO = 0.08f
        private const val FINGERPRINT_BOTTOM_RATIO = 0.92f
        private const val MIN_FINGERPRINT_TEXT_LENGTH = 3
        private const val MAX_FINGERPRINT_PARTS = 24

        private const val YOUTUBE = "com.google.android.youtube"
        private const val INSTAGRAM = "com.instagram.android"
        private const val SNAPCHAT = "com.snapchat.android"
        private val SUPPORTED_PACKAGES = setOf(YOUTUBE, INSTAGRAM, SNAPCHAT)

        private val PLAYER_VIEW_IDS = mapOf(
            YOUTUBE to setOf("reel_watch_fragment_root", "reel_recycler", "shorts_container", "reel_player_page"),
            INSTAGRAM to setOf("clips_viewer_container", "reel_viewer_fragment", "clips_recycler_view"),
            SNAPCHAT to setOf("spotlight_container", "spotlight_viewpager")
        )
        private val SURFACE_MARKERS = mapOf(
            YOUTUBE to setOf("shorts"),
            INSTAGRAM to setOf("reels", "reel"),
            SNAPCHAT to setOf("spotlight")
        )
        private val PLAYER_CONTROL_MARKERS = setOf(
            "like", "likes", "comment", "comments", "share", "send", "dislike"
        )
        private val CHROME_LABELS = setOf(
            "shorts", "reels", "reel", "spotlight", "like", "likes",
            "comment", "comments", "share", "send", "dislike", "home",
            "search", "create", "inbox", "profile", "subscribe"
        )
    }
}
