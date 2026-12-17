package com.remindo.app.features.onboarding.presentation

import com.remindo.app.features.onboarding.domain.model.OnboardingPermissionStatus

data class OnboardingFeatureState(
    val permissionStatus: OnboardingPermissionStatus? = null,
    val isRefreshing: Boolean = true
)

enum class OnboardingPermissionAction {
    RequestNotifications,
    RequestPhoneState,
    OpenExactAlarmSettings,
    OpenCallingAccountSettings
}

sealed interface OnboardingFeatureEvent {
    data class PerformPermissionAction(val action: OnboardingPermissionAction) : OnboardingFeatureEvent
}
