package com.remindo.app.features.weather.presentation

import androidx.compose.ui.unit.sp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.common.designsystem.components.BrushStrokeRow
import com.remindo.app.common.designsystem.components.RemindoButton
import com.remindo.app.common.designsystem.components.RemindoButtonStyle
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.features.automation.presentation.AutomationViewModel
import com.remindo.app.domain.weather.model.DetailedWeather
import com.remindo.app.domain.weather.model.WeatherSettings
import java.text.DateFormat
import java.util.Calendar

/** Weather automation screen and its scheduled report row model. */
data class WeatherScheduledReport(
    val id: String,
    val city: String,
    val hour: Int,
    val minute: Int,
    val days: List<String>,
    val enabled: Boolean,
    val startAt: Long?,
    val followUpMinutes: List<Int>
)

@Composable
fun WeatherScreen(
    viewModel: AutomationViewModel,
    scheduledReports: List<WeatherScheduledReport>,
    onBack: () -> Unit,
    onAddWeatherReport: () -> Unit,
    onOpenWeatherReportDetails: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = (state.settings as? RemindoUiState.Success)?.data
    var cityDialogOpen by remember { mutableStateOf(false) }
    var cityDialogInput by remember(settings) { mutableStateOf(settings?.city.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFADFB6))
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, top = 9.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxWidth().height(56.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Text("←", color = Color(0xFF263B32), fontFamily = RemindoFonts.App, fontSize = 28.sp)
            }
            Text("Weather", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF263B32), fontFamily = RemindoFonts.Fredoka)
            val isRefreshing = state.forecast is RemindoUiState.Loading ||
                state.settings is RemindoUiState.Loading
            IconButton(
                onClick = viewModel::retryForecast,
                enabled = !isRefreshing,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.width(22.dp).height(22.dp),
                        color = Color(0xFF263B32),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh current weather",
                        tint = Color(0xFF263B32)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Current city: ${settings?.city?.takeIf { it.isNotBlank() } ?: "Bengaluru"}",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = RemindoFonts.Sniglet
            )
            TextButton(onClick = {
                cityDialogInput = settings?.city.orEmpty()
                cityDialogOpen = true
            }) { Text("Change city") }
        }
        Button(
            onClick = onAddWeatherReport,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF23865C),
                contentColor = Color.White
            )
        ) {
            Text(
                "Add Weather Report",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = RemindoFonts.Sniglet
            )
        }

        if (scheduledReports.isNotEmpty()) {
            scheduledReports.forEachIndexed { index, item ->
                val time = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, item.hour)
                    set(Calendar.MINUTE, item.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time
                val timeLabel = DateFormat.getTimeInstance(DateFormat.SHORT).format(time)
                val dayLabel = item.days.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "Every day"
                BrushStrokeRow(
                    index = index,
                    title = "Weather Report ${item.city}",
                    subtitle = "$dayLabel\n$timeLabel",
                    showSerialNumber = false,
                    topRightLabel = if (item.enabled) null else "Paused",
                    onClick = { onOpenWeatherReportDetails(item.id) }
                )
            }
        }
        Text(
            text = "Weather data by WeatherAPI.com",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF263B32),
            fontFamily = RemindoFonts.Sniglet
        )
        Text(
            text = "Weather information is for general informational purposes only. Forecasts and conditions may not be accurate for your exact location or time. Do not use this information as the sole basis for personal safety, emergency, aviation, marine, or other safety-critical decisions.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF263B32),
            fontFamily = RemindoFonts.Sniglet
        )
    }

    if (cityDialogOpen) {
        AlertDialog(
            onDismissRequest = { cityDialogOpen = false },
            title = { Text("Change city") },
            text = {
                OutlinedTextField(
                    value = cityDialogInput,
                    onValueChange = { cityDialogInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("City") },
                    placeholder = { Text("Enter city (e.g. Bengaluru)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = cityDialogInput.trim().isNotEmpty() && !state.isSaving,
                    onClick = {
                        val nextCity = cityDialogInput.trim()
                        viewModel.saveWeatherSettings(
                            city = nextCity,
                            language = settings?.language ?: "en",
                            enabled = settings?.enabled ?: false
                        )
                        cityDialogOpen = false
                    }
                ) { Text("Save city") }
            },
            dismissButton = {
                TextButton(onClick = { cityDialogOpen = false }) { Text("Cancel") }
            }
        )
    }

}
