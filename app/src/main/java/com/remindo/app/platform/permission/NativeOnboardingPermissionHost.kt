package com.remindo.app.platform.permission

import android.content.Context
import android.content.ContextWrapper
import com.remindo.app.domain.onboarding.model.OnboardingPermissionStatus

/**
 * Typed boundary between native Compose onboarding and the Android Activity.
 *
 * Compose depends on this contract rather than holding an Activity reference or
 * constructing Activity-scoped permission/Telecom coordinators itself.
 */
internal interface NativeOnboardingPermissionHost {
    fun readPermissionStatus(): OnboardingPermissionStatus
    fun requestNotifications()
    fun requestPhoneState()\n    fun requestMicrophone()
    fun openExactAlarmSettings()
    fun openCallingAccountSettings()
    fun openOverlaySettings()
    fun openUsageAccessSettings()
    fun openAccessibilitySettings()

    companion object {
        fun find(context: Context): NativeOnboardingPermissionHost? {
            var current: Context = context
            while (current is ContextWrapper) {
                if (current is NativeOnboardingPermissionHost) return current
                current = current.baseContext
            }
            return current as? NativeOnboardingPermissionHost
        }
    }
}
