package com.remindo.app.features.onboarding.presentation

import com.remindo.app.domain.onboarding.model.OnboardingPermissionStatus

data class OnboardingFeatureState(
    val permissionStatus: OnboardingPermissionStatus? = null,
    val isRefreshing: Boolean = true
)

enum class OnboardingPermissionAction {
    RequestNotifications,
    RequestPhoneState,\n    RequestMicrophone,
    OpenExactAlarmSettings,
    OpenCallingAccountSettings,
    OpenOverlaySettings,
    OpenUsageAccessSettings,
    OpenAccessibilitySettings
}

sealed interface OnboardingFeatureEvent {
    data class PerformPermissionAction(val action: OnboardingPermissionAction) : OnboardingFeatureEvent
}
