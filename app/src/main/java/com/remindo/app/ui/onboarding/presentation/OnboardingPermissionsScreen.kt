package com.remindo.app.features.onboarding.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.domain.onboarding.model.OnboardingPermissionStatus
import com.remindo.app.common.designsystem.theme.RemindoFonts

private val SetupPeach = Color(0xFFFADFB6)
private val SetupInk = Color(0xFF171719)
private val SetupMuted = Color(0xFF77736F)
private val SetupSoft = Color(0xFFF8F5F0)
private val SetupGreen = Color(0xFF27804E)
private val SetupTrack = Color(0xFFD9CCB9)

private data class PermissionStep(
    val title: String,
    val description: String,
    val explanation: String,
    val button: String
)

private val permissionSteps = listOf(
    PermissionStep(
        title = "Notifications",
        description = "",
        explanation = "Required for Remindo to send notifications.",
        button = "Allow notifications"
    ),
    PermissionStep(
        title = "Alarms & Reminders",
        description = "",
        explanation = "Required for Remindo to schedule your reminders.",
        button = "Open alarm access"
    ),
    PermissionStep(
        title = "Phone Status Access",
        description = "",
        explanation = "Required for Remindo to check the status of its reminder-calling account.",
        button = "Allow phone status access"
    ),
    PermissionStep(
        title = "Reminder Calls",
        description = "",
        explanation = "Remindo uses Android Calling Accounts for incoming reminder calls.",
        button = "Open calling accounts"
    ),
    PermissionStep(
        title = "Display over other apps",
        description = "",
        explanation = "Allows Remindo to show its 75% post-call promotion card over the current app after a phone call ends. Android asks you to enable this special access in Settings.",
        button = "Enable display access"
    ),
    PermissionStep(
        title = "Usage Access",
        description = "",
        explanation = "Required for Digital Detox. It lets Remindo detect when you open selected apps and measure continuous foreground usage. App activity is processed on this device and is not uploaded to Firebase.",
        button = "Enable usage access"
    ),
    PermissionStep(
        title = "Accessibility Access",
        description = "",
        explanation = "Required for Doom Scroll Protection. With your permission, Remindo observes accessibility events and visible interface changes in supported apps to detect transitions between Reels and Shorts. This access is used for the scrolling detector.",
        button = "Enable accessibility access"
    ),
    PermissionStep(
        title = "Microphone Access",
        description = "",
        explanation = "Required for two-way conversations during Remindo reminder calls. Speech is processed on this device using Android on-device speech recognition. Remindo does not save microphone recordings.",
        button = "Allow microphone access"
    )
)

@Composable
fun OnboardingPermissionsScreen(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    showBack: Boolean = false
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val status = state.permissionStatus
    val granted = listOf(
        status?.notifications == true,
        status?.exactAlarms == true,
        status?.phoneState == true,
        status?.callingAccount == true,
        status?.overlay == true,
        status?.usageAccess == true,
        status?.accessibilityService == true,
        status?.microphone == true
    )
    val completedCount = granted.count { it }
    val stepIndex = granted.indexOfFirst { !it }.let { if (it == -1) permissionSteps.size else it }

    LaunchedEffect(status?.isComplete) {
        if (status?.isComplete == true) onContinue()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SetupPeach)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 105.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(20.dp))

            Text(
                text = "Required permissions",
                color = SetupInk,
                fontFamily = RemindoFonts.Fredoka,
                fontSize = 27.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(Modifier.height(29.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(permissionSteps.size) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (index < completedCount) SetupGreen else SetupTrack)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            if (stepIndex < permissionSteps.size) {
                val step = permissionSteps[stepIndex]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color.White)
                        .padding(horizontal = 20.dp, vertical = 19.dp)
                ) {
                    Spacer(Modifier.height(18.dp))

                    Text(
                        step.title,
                        modifier = Modifier.fillMaxWidth(),
                        color = SetupInk,
                        fontFamily = RemindoFonts.Fredoka,
                        fontSize = 20.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(10.dp))

                    if (step.description.isNotBlank()) {
                        Text(
                            step.description,
                            color = SetupMuted,
                            fontSize = 14.sp,
                            lineHeight = 23.sp
                        )
                        Spacer(Modifier.height(17.dp))
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(SetupSoft)
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Text(
                            step.explanation,
                            color = Color(0xFF625E59),
                            fontFamily = RemindoFonts.ComicNeue,
                            fontSize = 14.sp,
                            lineHeight = 23.sp
                        )
                    }

                    Spacer(Modifier.height(19.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .background(SetupInk)
                            .clickable {
                                when (stepIndex) {
                                    0 -> viewModel.request(OnboardingPermissionAction.RequestNotifications)
                                    1 -> viewModel.request(OnboardingPermissionAction.OpenExactAlarmSettings)
                                    2 -> viewModel.request(OnboardingPermissionAction.RequestPhoneState)
                                    3 -> viewModel.request(OnboardingPermissionAction.OpenCallingAccountSettings)
                                    4 -> viewModel.request(OnboardingPermissionAction.OpenOverlaySettings)
                                    5 -> viewModel.request(OnboardingPermissionAction.OpenUsageAccessSettings)
                                    6 -> viewModel.request(OnboardingPermissionAction.OpenAccessibilitySettings)
                                    7 -> viewModel.request(OnboardingPermissionAction.RequestMicrophone)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            step.button,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Text(
                    "All required permissions are enabled.",
                    color = SetupInk,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
