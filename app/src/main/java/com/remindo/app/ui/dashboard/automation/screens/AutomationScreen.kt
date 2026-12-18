package com.remindo.app.features.automation.presentation

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.features.weather.presentation.WeatherViewModel
import com.remindo.app.features.profile.presentation.ProfileViewModel
import com.remindo.app.features.automation.presentation.auto.AutoReminderIllustration
import com.remindo.app.features.automation.presentation.hydration.HydrationIllustration
import com.remindo.app.features.automation.presentation.tablets.TabletIllustration
import com.remindo.app.features.automation.presentation.weather.WeatherIllustration

@Composable
internal fun AutomationScreen(
    viewModel: AutomationViewModel,
    weatherViewModel: WeatherViewModel,
    profileViewModel: ProfileViewModel,
    onOpenCategory: (String) -> Unit
) {
    val weatherState by weatherViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val profile = (profileState.profile as? RemindoUiState.Success)?.data
    val weather = (weatherState.forecast as? RemindoUiState.Success)?.data
    Column(
        modifier = Modifier.fillMaxSize().background(AutomationPaper)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 0.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().height(102.dp).automationCardShadow(24.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = AutomationCard),
            border = BorderStroke(1.5.dp, AutomationBrown),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            AutomationDotClock(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 3.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth().height(149.dp).automationDimensionalShadow(20.dp).clickable { onOpenCategory("weather") },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AutomationCard),
            border = BorderStroke(1.5.dp, AutomationBrown),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 13.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Call Weather Report",
                        modifier = Modifier.weight(1f),
                        color = AutomationBrown,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Account email",
                        tint = Color(0xFFE53935),
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        profile?.email?.takeIf { it.isNotBlank() } ?: "Add your email address",
                        color = AutomationInk,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.width(150.dp)
                    )
                }
                Text(
                    "Every Day",
                    color = AutomationBrown.copy(alpha = 0.75f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WeatherIllustration(Modifier.size(width = 82.dp, height = 76.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            weather?.let { "${it.temperatureC}°C" } ?: "--° C",
                            color = AutomationInk,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            weather?.condition?.replaceFirstChar { it.uppercase() } ?: "Partly Cloudy",
                            color = AutomationInk,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().height(238.dp).automationDimensionalShadow(22.dp).clickable { onOpenCategory("tablets") },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = AutomationCard),
                    border = BorderStroke(1.5.dp, AutomationBrown),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 17.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Tablets Reminder", color = AutomationInk, fontSize = 15.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(19.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TabletIllustration(Modifier.size(width = 150.dp, height = 112.dp))
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Set once your Tablet\nReminder,\nIts auto Remind you\nevery day",
                            color = AutomationInk,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(5.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "ReminDO",
                        color = AutomationBrown,
                        fontFamily = FontFamily.Serif,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth().height(68.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFD6D5C9)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = java.text.SimpleDateFormat("dd / MM", java.util.Locale.getDefault()).format(java.util.Date()),
                            color = Color(0xFF3C3C3A),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 32.sp,
                            letterSpacing = 3.sp
                        )
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth().height(238.dp).automationDimensionalShadow(22.dp).clickable { onOpenCategory("auto") },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = AutomationCard),
                    border = BorderStroke(1.5.dp, AutomationBrown),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 15.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Auto Reminder", color = AutomationInk, fontSize = 15.sp)
                        Spacer(Modifier.height(12.dp))
                        AutoReminderIllustration(Modifier.size(width = 160.dp, height = 145.dp))
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Set Daily Task Reminder\nOnce,\nIts auto Remind you\nevery day",
                            color = AutomationInk,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().height(114.dp).automationDimensionalShadow(21.dp).clickable { onOpenCategory("hydration") },
            shape = RoundedCornerShape(21.dp),
            colors = CardDefaults.cardColors(containerColor = AutomationCard),
            border = BorderStroke(1.5.dp, AutomationBrown),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HydrationIllustration(Modifier.size(width = 72.dp, height = 96.dp))
                Spacer(Modifier.width(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Hydration", color = AutomationInk, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                    Text(
                        "Set your Hydration Reminder Once,\nIts auto Remind you every day",
                        color = AutomationInk,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}


/**
 * Reference-matched hard offset shadow for the Automation dashboard cards.
 * Kept in this screen file so the page geometry and its card treatment stay together.
 */
private fun Modifier.automationCardShadow(cornerRadius: androidx.compose.ui.unit.Dp): Modifier =
    androidx.compose.ui.draw.drawBehind {
        val offsetX = 3.dp.toPx()
        val offsetY = 5.dp.toPx()
        drawRoundRect(
            color = AutomationBrown,
            topLeft = androidx.compose.ui.geometry.Offset(offsetX, offsetY),
            size = androidx.compose.ui.geometry.Size(size.width, size.height),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                cornerRadius.toPx(),
                cornerRadius.toPx()
            )
        )
    }

private fun weatherEmoji(condition: String?): String {
    val value = condition.orEmpty().lowercase()
    return when {
        "rain" in value || "drizzle" in value -> "🌧️"
        "thunder" in value || "storm" in value -> "⛈️"
        "snow" in value -> "❄️"
        "cloud" in value || "overcast" in value -> "🌤️"
        "clear" in value || "sun" in value -> "☀️"
        else -> "🌤️"
    }
}
