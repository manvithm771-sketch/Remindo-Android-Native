package com.remindo.app.features.onboarding.presentation

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.domain.onboarding.model.OnboardingPermissionStatus
import com.remindo.app.R

private val SetupPeach = Color(0xFFFADFB6)
private val SetupInk = Color(0xFF171719)
private val SetupMuted = Color(0xFF77736F)
private val SetupSoft = Color(0xFFF8F5F0)
private val SetupPill = Color(0xFFF3F0E9)
private val SetupGold = Color(0xFF92743A)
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
        title = "Allow notifications",
        description = "Remindo shows an alert before a scheduled reminder call.",
        explanation = "Allow notifications so reminder alerts can appear when the app is not open.",
        button = "Allow notifications"
    ),
    PermissionStep(
        title = "Allow alarms & reminders",
        description = "Remindo needs permission to schedule reminders at the times you select.",
        explanation = "Android will open Alarms & reminders. Enable Allow setting alarms and reminders, then return to Remindo.",
        button = "Open alarm access"
    ),
    PermissionStep(
        title = "Allow phone status access",
        description = "Android requires this permission for Remindo to verify that its Calling Account is enabled.",
        explanation = "Allow phone status access. Remindo uses it only to check the enabled state of its own reminder-calling account.",
        button = "Allow phone status access"
    ),
    PermissionStep(
        title = "Enable reminder calls",
        description = "Remindo uses Android Calling Accounts to show scheduled reminders as incoming reminder calls.",
        explanation = "Enable Remindo in the Calling Accounts settings, then return to this page.",
        button = "Open calling accounts"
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
        status?.callingAccount == true
    )
    val completedCount = granted.count { it }
    val stepIndex = granted.indexOfFirst { !it }.let { if (it == -1) 4 else it }

    LaunchedEffect(status?.isComplete) {
        if (status?.isComplete == true) onContinue()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.universe_dust),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 105.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(SetupInk),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "R",
                color = SetupPeach,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Required permissions",
            color = SetupInk,
            fontSize = 27.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )

        Spacer(Modifier.height(29.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(43.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFFFF7ED))
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Setup progress",
                color = SetupInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                "$completedCount of 4 complete",
                color = SetupInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(4) { index ->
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(SetupPill)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            "STEP ${stepIndex + 1} OF 4",
                            color = SetupMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        "Required",
                        color = SetupGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    step.title,
                    color = SetupInk,
                    fontSize = 20.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    step.description,
                    color = SetupMuted,
                    fontSize = 14.sp,
                    lineHeight = 23.sp
                )

                Spacer(Modifier.height(17.dp))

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