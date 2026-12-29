package com.remindo.app.platform.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * User-enabled accessibility entry point for Remindo's short-video feed detector.
 * Feed recognition and reel/Shorts counting are implemented separately.
 */
class RemindoAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Detection logic will be added in the Doom Scroll feature implementation.
    }

    override fun onInterrupt() = Unit
}
