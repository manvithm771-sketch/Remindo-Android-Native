package com.remindo.app.domain.onboarding.model

/** Snapshot of Android capabilities Remindo needs for onboarding and post-call promotion. */
data class OnboardingPermissionStatus(
    val notifications: Boolean,
    val exactAlarms: Boolean,
    val phoneState: Boolean,
    val callingAccount: Boolean,
    val overlay: Boolean,
    val usageAccess: Boolean,
    val accessibilityService: Boolean,
    val microphone: Boolean
) {
    val isComplete: Boolean
        get() = notifications && exactAlarms && phoneState && callingAccount &&
            overlay && usageAccess && accessibilityService && microphone
}
