package com.remindo.app.features.automation.presentation

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.remindo.app.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.features.profile.presentation.ProfileViewModel
import com.remindo.app.features.automation.presentation.weather.WeatherIllustration
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.domain.automation.policy.tablets.TabletMealTimingPolicy
import com.remindo.app.features.automation.presentation.hydration.HydrationQuantityField
import com.remindo.app.features.automation.presentation.tablets.TabletMealTimingSelector
import java.text.DateFormat
import java.util.Calendar
import java.util.UUID

@Composable
internal fun AutomationScreen(
    viewModel: AutomationViewModel,
    profileViewModel: ProfileViewModel,
    onOpenCategory: (String) -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current
    val automationState by viewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val profile = (profileState.profile as? RemindoUiState.Success)?.data
    val weather = (automationState.forecast as? RemindoUiState.Success)?.data
    Column(
        modifier = Modifier.fillMaxSize().background(AutomationPaper)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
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
            modifier = Modifier.fillMaxWidth().height(149.dp).automationDimensionalShadow(20.dp).clickable { hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress); onOpenCategory("weather") },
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
                        "Weather Report",
                        modifier = Modifier.weight(1f),
                        color = AutomationBrown,
                        fontSize = 15.sp,
                        fontFamily = RemindoFonts.Fredoka,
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
                    fontFamily = RemindoFonts.ComicNeue,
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
                    modifier = Modifier.fillMaxWidth().height(238.dp).automationDimensionalShadow(22.dp).clickable { hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress); onOpenCategory("tablets") },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = AutomationCard),
                    border = BorderStroke(1.5.dp, AutomationBrown),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 17.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Tablets Reminder", color = AutomationInk, fontSize = 15.sp, fontFamily = RemindoFonts.Fredoka, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(19.dp))
                        Image(
                            painter = painterResource(id = R.drawable.tablet_icon),
                            contentDescription = "Tablet reminder icon",
                            modifier = Modifier.size(width = 105.dp, height = 76.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Set once your Tablet Reminder,\nIt's auto Remind you every day.",
                            color = Color(0xFF514943),
                            fontSize = 12.sp,
                            fontFamily = RemindoFonts.ComicNeue,
                            fontWeight = FontWeight.Normal,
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
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth().height(68.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = AutomationCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = java.text.SimpleDateFormat("dd / MM", java.util.Locale.getDefault()).format(java.util.Date()),
                            color = Color(0xFF3C3C3A),
                            fontFamily = RemindoFonts.App,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 3.sp
                        )
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth().height(238.dp).automationDimensionalShadow(22.dp).clickable { hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress); onOpenCategory("auto") },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = AutomationCard),
                    border = BorderStroke(1.5.dp, AutomationBrown),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 15.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Bill Reminder", color = AutomationInk, fontSize = 15.sp, fontFamily = RemindoFonts.Fredoka)
                        Spacer(Modifier.height(12.dp))
                        Image(
                            painter = painterResource(id = R.drawable.bill_icon),
                            contentDescription = "Bill reminder icon",
                            modifier = Modifier.size(width = 105.dp, height = 84.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Keep track of upcoming bills,\namounts and payment reminders.",
                            color = Color(0xFF514943),
                            fontSize = 12.sp,
                            fontFamily = RemindoFonts.ComicNeue,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 16.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().height(149.dp).automationDimensionalShadow(21.dp).clickable { hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress); onOpenCategory("family_care") },
            shape = RoundedCornerShape(21.dp),
            colors = CardDefaults.cardColors(containerColor = AutomationCard),
            border = BorderStroke(1.5.dp, AutomationBrown),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("👨‍👩‍👧‍👦", fontSize = 39.sp)
                Spacer(Modifier.width(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Family Care", color = AutomationInk, fontSize = 17.sp, fontFamily = RemindoFonts.Fredoka, fontWeight = FontWeight.Medium)
                    Text(
                        "Stay connected with family,\nshare reminders and photos.",
                        color = Color(0xFF514943),
                        fontSize = 12.sp,
                        fontFamily = RemindoFonts.ComicNeue,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().height(114.dp).automationDimensionalShadow(21.dp).clickable { hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress); onOpenCategory("hydration") },
            shape = RoundedCornerShape(21.dp),
            colors = CardDefaults.cardColors(containerColor = AutomationCard),
            border = BorderStroke(1.5.dp, AutomationBrown),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hydration_icon),
                    contentDescription = "Hydration reminder icon",
                    modifier = Modifier.size(width = 72.dp, height = 90.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.width(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Hydration", color = AutomationInk, fontSize = 17.sp, fontFamily = RemindoFonts.Fredoka, fontWeight = FontWeight.Medium)
                    Text(
                        "Set your hydration reminder once,\nIt's auto remind you every day.",
                        color = Color(0xFF514943),
                        fontSize = 12.sp,
                        fontFamily = RemindoFonts.ComicNeue,
                            fontWeight = FontWeight.Normal,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().height(114.dp).automationDimensionalShadow(21.dp).clickable { hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress); onOpenCategory("digital_detox") },
            shape = RoundedCornerShape(21.dp),
            colors = CardDefaults.cardColors(containerColor = AutomationCard),
            border = BorderStroke(1.5.dp, AutomationBrown),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⏳", fontSize = 42.sp)
                Spacer(Modifier.width(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Digital Detox", color = AutomationInk, fontSize = 17.sp, fontFamily = RemindoFonts.Fredoka, fontWeight = FontWeight.Medium)
                    Text(
                        "Build awareness of app opening\nand continuous app usage.",
                        color = Color(0xFF514943),
                        fontSize = 12.sp,
                        fontFamily = RemindoFonts.ComicNeue,
                        fontWeight = FontWeight.Normal,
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

// Shared automation editor is kept in this file so the Automation feature has one screen entry file.
@Composable
internal fun AutomationEditorScreen(
    category: String,
    item: AutomationItem?,
    defaultCity: String = "",
    onBack: () -> Unit,
    onSave: (AutomationItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val isTablets = category == "tablets"
    val isHydration = category == "hydration"
    val isWeather = category == "weather"
    val isCreditCard = category == "credit_card"
    val isBill = category == "bill"
    val isEmi = category == "emi"
    var city by remember(item?.id, category, defaultCity) { mutableStateOf(item?.city?.takeIf { it.isNotBlank() } ?: defaultCity) }
    var title by remember(item?.id, category) { mutableStateOf(item?.title.orEmpty()) }
    var note by remember(item?.id, category) {
        mutableStateOf(if (isHydration) item?.subtitle?.takeIf { it.isNotBlank() } ?: item?.title.orEmpty() else item?.subtitle.orEmpty())
    }
    var hour by remember(item?.id, category) { mutableStateOf(item?.hour ?: 7) }
    var minute by remember(item?.id, category) { mutableStateOf(item?.minute ?: 0) }
    var hasTime by remember(item?.id, category) { mutableStateOf(item != null) }
    var mealTiming by remember(item?.id, category) { mutableStateOf(item?.mealTiming.orEmpty()) }
    var validation by remember(item?.id, category) { mutableStateOf<String?>(null) }
    var pendingSave by remember(item?.id, category) { mutableStateOf<AutomationItem?>(null) }

    val mealOptions = if (isTablets) TabletMealTimingPolicy.availableOptions(hour) else emptyList()
    val pageTitle = when {
        isTablets && item != null -> "Edit Tablet Reminder"
        isTablets -> "Add Tablet Reminder"
        isHydration && item != null -> "Edit Hydration Reminder"
        isHydration -> "Add Hydration Reminder"
        isWeather && item != null -> "Edit Weather Report"
        isWeather -> "Add Weather Report"
        isCreditCard && item != null -> "Edit Credit Card Reminder"
        isCreditCard -> "Add Credit Card Reminder"
        isEmi && item != null -> "Edit EMI Reminder"
        isEmi -> "Add EMI Reminder"
        isBill && item != null -> "Edit Bill Reminder"
        isBill -> "Add Bill Reminder"
        item != null -> "Edit Reminder"
        else -> "Add Reminder"
    }

    Column(
        modifier = Modifier.fillMaxSize().background(if (isWeather) Color(0xFFFADFB6) else AutomationPaper).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isWeather) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Text("←", color = AutomationInk, fontFamily = RemindoFonts.App, fontSize = 28.sp)
                }
                Text(
                    pageTitle,
                    color = AutomationInk,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Text("←", color = AutomationInk, fontFamily = RemindoFonts.App, fontSize = 28.sp) }
                Text(pageTitle, color = AutomationInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        if (isWeather) {
            Text("City", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = city,
                onValueChange = { city = it; validation = null },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Enter city (e.g. Bengaluru)") }
            )
        }

        if (!isHydration && !isWeather) {
            Text(if (isTablets) "Tablet Name" else if (isCreditCard) "Card nickname" else if (isEmi) "Loan name" else "Bill name", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; validation = null },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(when { isTablets -> "e.g. Tablet name"; isCreditCard -> "e.g. Travel card"; isEmi -> "e.g. Education loan"; else -> "e.g. Electricity bill" }) }
            )
        }

        if (!isTablets && !isWeather) {
            Text(if (isHydration) "Quantity" else if (isCreditCard) "Payment details" else if (isEmi) "Instalment details" else "Bill details", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            if (isHydration) {
                HydrationQuantityField(
                    value = note,
                    onChange = { note = it; validation = null }
                )
            } else {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it; validation = null },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    placeholder = { Text(when { isCreditCard -> "e.g. Statement generated; payment due on the 18th"; isEmi -> "e.g. Monthly instalment due"; else -> "e.g. Electricity bill due" }) }
                )
            }
        }

        Text("Time", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Timewheel(
            hour24 = hour,
            minute = minute,
            isEmpty = !hasTime,
            onChange = { selectedHour, selectedMinute ->
                hour = selectedHour
                minute = selectedMinute
                hasTime = true
                if (isTablets && TabletMealTimingPolicy.availableOptions(selectedHour).none { it == mealTiming }) mealTiming = ""
                validation = null
            }
        )

        if (isTablets && hasTime && mealOptions.isNotEmpty()) {
            TabletMealTimingSelector(
                options = mealOptions,
                selectedTiming = mealTiming,
                fontFamily = RemindoFonts.Sniglet,
                onSelectionChanged = { selected ->
                    mealTiming = selected
                    validation = null
                }
            )
        }

        validation?.let { Text(it, color = Color(0xFFB3261E), style = MaterialTheme.typography.bodySmall) }

        SwipeActionButton(
            label = if (item == null) "Add Reminder" else "Save Reminder",
            activeLabel = if (item == null) "Adding..." else "Updating...",
            doneLabel = if (item == null) "Reminder added" else "Reminder updated",
            trackColor = Color(0xFFF97316),
            knobContentColor = Color(0xFFF97316),
            delayMillis = 1_000L,
            onBegin = {
                val cleanTitle = title.trim()
                val cleanNote = note.trim()
                val now = Calendar.getInstance()
                val currentMinute = (now.clone() as Calendar).apply {
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val chosenTime = (now.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val isCurrentMinute = chosenTime.timeInMillis >= currentMinute.timeInMillis &&
                    chosenTime.timeInMillis < currentMinute.timeInMillis + 60_000L
                validation = when {
                    isWeather && city.trim().isBlank() -> "Enter a city for the weather report."
                    isHydration && cleanNote.isBlank() -> "Please set quantity."
                    !hasTime -> "Please select a time."
                    isCurrentMinute -> "Choose a time in the next minute or later."
                    !isHydration && !isWeather && cleanTitle.isBlank() -> if (isTablets) "Enter tablet name." else "Enter reminder name."
                    isTablets && mealOptions.isNotEmpty() && mealTiming !in mealOptions -> "Select the available before or after meal timing."
                    !isTablets && !isHydration && !isWeather && cleanNote.isBlank() -> "Enter what you want to be reminded about."
                    else -> null
                }
                if (validation == null) {
                    pendingSave = AutomationItem(
                        id = item?.id ?: UUID.randomUUID().toString(),
                        type = if (isWeather) "WEATHER" else "REMINDER",
                        title = if (isWeather) "Weather - ${city.trim()}" else if (isHydration) cleanNote else cleanTitle,
                        city = if (isWeather) city.trim() else "",
                        hour = hour,
                        minute = minute,
                        language = item?.language ?: "en",
                        enabled = item?.enabled ?: true,
                        category = category,
                        subtitle = if (isTablets || isHydration) "" else cleanNote,
                        mealTiming = if (isTablets && mealTiming in mealOptions) mealTiming else "",
                        days = emptyList(),
                        startAt = item?.startAt
                    )
                    true
                } else {
                    pendingSave = null
                    false
                }
            },
            onComplete = {
                pendingSave?.let(onSave)
            }
        )

        if (item != null) {
            SwipeActionButton(
                label = if (isWeather) "Delete Weather Report" else "Delete Reminder",
                activeLabel = "Deleting...",
                doneLabel = "Deleted",
                trackColor = Color(0xFFDC2626),
                knobContentColor = Color(0xFFDC2626),
                delayMillis = 2_000L,
                onComplete = { onDelete(item.id) }
            )
        }
    }
}
