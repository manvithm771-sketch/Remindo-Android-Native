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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.features.weather.presentation.WeatherViewModel
import com.remindo.app.domain.weather.model.DetailedWeather
import com.remindo.app.domain.weather.model.WeatherSettings
import com.remindo.app.features.profile.presentation.ProfileViewModel

@Composable
internal fun AutomationScreen(
    viewModel: AutomationViewModel,
    weatherViewModel: WeatherViewModel,
    profileViewModel: ProfileViewModel,
    onOpenCategory: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val weatherState by weatherViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val profile = (profileState.profile as? RemindoUiState.Success)?.data
    val weather = (weatherState.forecast as? RemindoUiState.Success)?.data
    val weatherSettings = (weatherState.settings as? RemindoUiState.Success)?.data
    Column(
        modifier = Modifier.fillMaxSize().background(AutomationPaper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 15.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().height(107.dp).graphicsLayer {
                            shadowElevation = 8.dp.toPx()
                            this.shape = RoundedCornerShape(24.dp)
                            clip = false
                            spotShadowColor = AutomationBrown
                            ambientShadowColor = AutomationBrown
                        },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = AutomationCard),
            border = BorderStroke(1.5.dp, AutomationBrown),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            AutomationDotClock(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 3.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth().height(155.dp).clickable { onOpenCategory("weather") }.graphicsLayer {
                            shadowElevation = 8.dp.toPx()
                            this.shape = RoundedCornerShape(20.dp)
                            clip = false
                            spotShadowColor = AutomationBrown
                            ambientShadowColor = AutomationBrown
                        },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AutomationCard),
            border = BorderStroke(1.5.dp, AutomationBrown),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Call Weather Report", color = AutomationBrown, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Every Day", color = AutomationBrown.copy(alpha = 0.75f), fontSize = 13.sp)
                    }
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Account email",
                        tint = Color(0xFFE53935),
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        profile?.email?.takeIf { it.isNotBlank() } ?: "Add your email address",
                        color = AutomationInk,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(weatherEmoji(weather?.condition), fontSize = 60.sp)
                    Spacer(Modifier.width(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            weather?.let { "${it.temperatureC}°C" } ?: "--°C",
                            color = AutomationInk,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            weather?.condition?.replaceFirstChar { it.uppercase() } ?: "Weather report",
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
                    modifier = Modifier.fillMaxWidth().height(236.dp).clickable { onOpenCategory("tablets") }.graphicsLayer {
                            shadowElevation = 8.dp.toPx()
                            this.shape = RoundedCornerShape(22.dp)
                            clip = false
                            spotShadowColor = AutomationBrown
                            ambientShadowColor = AutomationBrown
                        },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = AutomationCard),
                    border = BorderStroke(1.5.dp, AutomationBrown),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 17.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Tablets Reminder", color = AutomationInk, fontSize = 15.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(19.dp))
                        Text("💊", fontSize = 72.sp)
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Set once your Tablet Reminder,\nIts auto Remind you every day",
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
                    modifier = Modifier.fillMaxWidth().height(236.dp).clickable { onOpenCategory("auto") }.graphicsLayer {
                            shadowElevation = 8.dp.toPx()
                            this.shape = RoundedCornerShape(22.dp)
                            clip = false
                            spotShadowColor = AutomationBrown
                            ambientShadowColor = AutomationBrown
                        },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = AutomationCard),
                    border = BorderStroke(1.5.dp, AutomationBrown),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 15.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Auto Reminder", color = AutomationInk, fontSize = 15.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("⚙️", fontSize = 80.sp)
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Set Daily Task Reminder Once,\nIts auto Remind you every day",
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
            modifier = Modifier.fillMaxWidth().height(112.dp).clickable { onOpenCategory("hydration") }.graphicsLayer {
                            shadowElevation = 8.dp.toPx()
                            this.shape = RoundedCornerShape(21.dp)
                            clip = false
                            spotShadowColor = AutomationBrown
                            ambientShadowColor = AutomationBrown
                        },
            shape = RoundedCornerShape(21.dp),
            colors = CardDefaults.cardColors(containerColor = AutomationCard),
            border = BorderStroke(1.5.dp, AutomationBrown),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("💧🥤", fontSize = 32.sp)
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
