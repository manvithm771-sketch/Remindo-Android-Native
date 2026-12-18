package com.remindo.app.features.weather.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.common.designsystem.components.BrushStrokeRow
import com.remindo.app.common.designsystem.components.RemindoButton
import com.remindo.app.common.designsystem.components.RemindoButtonStyle
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.domain.weather.model.DetailedWeather
import com.remindo.app.domain.weather.model.WeatherSettings
import java.text.DateFormat
import java.util.Calendar
import java.util.UUID

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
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
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.weather.model.DetailedWeather
import com.remindo.app.domain.weather.model.WeatherSettings
import java.text.DateFormat
import java.util.Calendar

/** Native Weather settings and forecast screen. */
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    scheduledReports: List<WeatherScheduledReport>,
    onBack: () -> Unit,
    onAddWeatherReport: () -> Unit,
    onEditWeatherReport: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = (state.settings as? RemindoUiState.Success)?.data
    var city by remember(settings) { mutableStateOf(settings?.city.orEmpty()) }
    var language by remember(settings) { mutableStateOf(settings?.language ?: "en") }
    var enabled by remember(settings) { mutableStateOf(settings?.enabled ?: false) }
    var cityDialogOpen by remember { mutableStateOf(false) }
    var cityDialogInput by remember(settings) { mutableStateOf(settings?.city.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFD9F0E5))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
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
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF263B32))
            }
            Text("Weather", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF263B32))
            TextButton(
                onClick = viewModel::retryForecast,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) { Text("Refresh", color = Color(0xFF263B32)) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Current city: ${settings?.city?.takeIf { it.isNotBlank() } ?: "Bengaluru"}",
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(onClick = {
                cityDialogInput = settings?.city.orEmpty()
                cityDialogOpen = true
            }) { Text("Change city") }
        }
        Text(
            "Set your city and weather reminder preferences.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Weather settings", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Speech language code") },
                    placeholder = { Text("en") },
                    supportingText = { Text("Keep the language code used by your existing weather voice settings.") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily weather reminder", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Schedule the existing daily weather call.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                RemindoButton(
                    label = if (state.isSaving) "Saving…" else "Save settings",
                    onClick = { viewModel.saveSettings(city, language, enabled) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving
                )
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }

        Button(
            onClick = onAddWeatherReport,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF28C28),
                contentColor = Color.White
            )
        ) {
            Text("Add Weather Report", style = MaterialTheme.typography.titleMedium)
        }

        if (scheduledReports.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text("Scheduled Weather Reports", style = MaterialTheme.typography.titleLarge)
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
                    onClick = { onEditWeatherReport(item.id) }
                )
            }
        }
        when (val forecast = state.forecast) {
            RemindoUiState.Loading -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.width(14.dp))
                        Text("Loading weather forecast…")
                    }
                }
            }
            is RemindoUiState.Error -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Forecast unavailable", style = MaterialTheme.typography.titleMedium)
                        Text(forecast.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        RemindoButton(
                            label = "Retry",
                            onClick = viewModel::retryForecast,
                            style = RemindoButtonStyle.Secondary
                        )
                    }
                }
            }
            is RemindoUiState.Success -> WeatherForecastCard(forecast.data)
        }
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
                        city = nextCity
                        viewModel.saveSettings(
                            city = nextCity,
                            language = settings?.language ?: language,
                            enabled = settings?.enabled ?: enabled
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

@Composable
private fun WeatherForecastCard(weather: DetailedWeather) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = listOf(weather.city, weather.country).filter { it.isNotBlank() }.joinToString(", "),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "${weather.temperatureC}°C",
                style = MaterialTheme.typography.displayMedium
            )
            Text(weather.condition.replaceFirstChar { it.uppercase() })
            Text(
                "Feels like ${weather.feelsLikeC}°C",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                WeatherMetric("High", "${weather.highC}°C")
                WeatherMetric("Low", "${weather.lowC}°C")
                WeatherMetric("Rain", "${weather.rainChancePercent}%")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                WeatherMetric("Humidity", "${weather.humidityPercent}%")
                WeatherMetric("Wind", "${weather.windKmh} km/h")
            }
            Text("Sunrise  ${weather.sunrise}     Sunset  ${weather.sunset}")
            if (weather.hourlySummary.isNotBlank()) {
                Text(weather.hourlySummary, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (weather.hourlySlots.isNotEmpty()) {
                Text("Hourly forecast", style = MaterialTheme.typography.titleMedium)
                weather.hourlySlots.forEach { slot ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(slot.timeLabel)
                        Text(
                            when (slot.kind) {
                                "sunrise" -> "Sunrise"
                                "sunset" -> "Sunset"
                                else -> slot.temperatureC?.let { "${it}°C" } ?: "—"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.domain.automation.model.AutomationItem
import java.util.Calendar
import java.util.UUID

private val WeatherAddBg=Color(0xFFD9F0E5)
private val WeatherAddInk=Color(0xFF263B32)

@Composable
fun AddWeatherReportScreen(item:AutomationItem?,defaultCity:String,onBack:()->Unit,onSave:(AutomationItem)->Unit,onDelete:(String)->Unit){
    var city by remember(item?.id,defaultCity){mutableStateOf(item?.city?.ifBlank{null}?:defaultCity)}
    var hour by remember(item?.id){mutableStateOf(item?.hour?:7)}
    var minute by remember(item?.id){mutableStateOf(item?.minute?:0)}
    var hasTime by remember(item?.id){mutableStateOf(item!=null)}
    var error by remember(item?.id){mutableStateOf<String?>(null)}
    var pending by remember(item?.id){mutableStateOf<AutomationItem?>(null)}
    Column(Modifier.fillMaxSize().background(WeatherAddBg).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
        Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()){
            IconButton(onClick=onBack){Icon(Icons.Default.ArrowBack,null,tint=WeatherAddInk)}
            Text(if(item==null)"Add Weather Report" else "Edit Weather Report",color=WeatherAddInk,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        }
        Text("City",color=WeatherAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
        OutlinedTextField(value=city,onValueChange={city=it;error=null},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Enter city name")})
        Text("Daily report time",color=WeatherAddInk,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
        Timewheel(hour24=hour,minute=minute,isEmpty=!hasTime,onChange={h,m->hour=h;minute=m;hasTime=true;error=null})
        Text("Remindo will speak the weather report for this city every day.",color=WeatherAddInk.copy(alpha=.72f),style=MaterialTheme.typography.bodySmall)
        error?.let{Text(it,color=Color(0xFFB3261E))}
        SwipeActionButton(label=if(item==null)"Add Weather Report" else "Save Changes",activeLabel="Saving...",doneLabel="Saved",trackColor=Color(0xFF23865C),knobContentColor=Color(0xFF23865C),delayMillis=1000L,onBegin={
            val now=Calendar.getInstance();val chosen=(now.clone() as Calendar).apply{set(Calendar.HOUR_OF_DAY,hour);set(Calendar.MINUTE,minute);set(Calendar.SECOND,0);set(Calendar.MILLISECOND,0)}
            error=when{city.isBlank()->"Enter a city.";!hasTime->"Choose a report time.";chosen.timeInMillis<now.timeInMillis->"Choose a future time.";else->null}
            if(error==null){pending=AutomationItem(id=item?.id?:UUID.randomUUID().toString(),type="WEATHER",title="Weather - ${city.trim()}",city=city.trim(),hour=hour,minute=minute,language=item?.language?:"en",enabled=item?.enabled?:true,category="weather");true}else false
        },onComplete={pending?.let(onSave)})
        if(item!=null) SwipeActionButton(label="Delete Weather Report",activeLabel="Deleting...",doneLabel="Deleted",trackColor=Color(0xFFDC2626),knobContentColor=Color(0xFFDC2626),delayMillis=1200L,onComplete={onDelete(item.id)})
    }
}
