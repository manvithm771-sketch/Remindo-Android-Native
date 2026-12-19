package com.remindo.app.features.reminders.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.DialogProperties
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.domain.reminder.model.ReminderItem
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.UUID
import java.util.TimeZone

private val EditorPaper = Color(0xFFFADFB6)
private val EditorInk = Color(0xFF19191D)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun AddReminderScreen(
    item: ReminderItem?,
    onBack: () -> Unit,
    onSave: (ReminderItem) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var dateMillis by remember(item?.id) { mutableStateOf(item?.timeMillis) }
    val initialDateUtc = remember(dateMillis) {
        dateMillis?.let { millis ->
            val local = Calendar.getInstance().apply { timeInMillis = millis }
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
            }.timeInMillis
        }
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDateUtc)
    var title by remember(item?.id) { mutableStateOf(item?.title.orEmpty()) }
    var description by remember(item?.id) { mutableStateOf(item?.description.orEmpty()) }
    var hour by remember(item?.id) { mutableIntStateOf(item?.let { Calendar.getInstance().apply { timeInMillis = it.timeMillis }.get(Calendar.HOUR_OF_DAY) } ?: 8) }
    var minute by remember(item?.id) { mutableIntStateOf(item?.let { Calendar.getInstance().apply { timeInMillis = it.timeMillis }.get(Calendar.MINUTE) } ?: 0) }
    var hasTime by remember(item?.id) { mutableStateOf(item != null) }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    var pendingSave by remember(item?.id) { mutableStateOf<ReminderItem?>(null) }

    val dateLabel = dateMillis?.let { DateFormat.getDateInstance(DateFormat.FULL).format(Date(it)) } ?: "Select date"

    CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.bodyLarge.copy(fontFamily = RemindoFonts.Fredoka)) {
    Column(
        modifier = Modifier.fillMaxSize().background(EditorPaper).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Text("←", contentDescription = null, color = EditorInk, fontFamily = RemindoFonts.Outfit, fontSize = 28.sp, fontWeight = FontWeight.Medium)
            }
            Text(if (item == null) "Add Reminder" else "Edit Reminder", style = MaterialTheme.typography.headlineSmall, color = EditorInk)
        }

        Text("Reminder Name", color = EditorInk, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; validationMessage = null },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("e.g. Electricity bill") },
            singleLine = true
        )

        Text("What reminds you?", color = EditorInk, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = description,
            onValueChange = { description = it; validationMessage = null },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Write what you want to be reminded about") },
            minLines = 3
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("Date", style = MaterialTheme.typography.labelSmall, color = EditorInk.copy(alpha = 0.7f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        Text(dateLabel, modifier = Modifier.padding(start = 6.dp), maxLines = 1, fontFamily = RemindoFonts.Outfit, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Timewheel(
                hour24 = hour,
                minute = minute,
                isEmpty = !hasTime,
                modifier = Modifier.fillMaxWidth(),
                selectedDateMillis = dateMillis,
                allowPastTime = false,
                label = "Time",
                onChange = { selectedHour, selectedMinute ->
                    hour = selectedHour
                    minute = selectedMinute
                    hasTime = true
                    validationMessage = null
                }
            )
        }

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { selectedUtcMillis ->
                                val selectedUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                    timeInMillis = selectedUtcMillis
                                }
                                dateMillis = Calendar.getInstance().apply {
                                    set(Calendar.YEAR, selectedUtc.get(Calendar.YEAR))
                                    set(Calendar.MONTH, selectedUtc.get(Calendar.MONTH))
                                    set(Calendar.DAY_OF_MONTH, selectedUtc.get(Calendar.DAY_OF_MONTH))
                                    set(Calendar.HOUR_OF_DAY, hour)
                                    set(Calendar.MINUTE, minute)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                                validationMessage = null
                            }
                            showDatePicker = false
                        }
                    ) { Text("Select", color = EditorInk) }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel", color = EditorInk)
                    }
                },
                colors = DatePickerDefaults.colors(containerColor = EditorPaper),
                properties = DialogProperties(usePlatformDefaultWidth = true)
            ) {
                DatePicker(
                    state = datePickerState,
                    title = { Text("Choose date", color = EditorInk) },
                    colors = DatePickerDefaults.colors(
                        containerColor = EditorPaper,
                        titleContentColor = EditorInk,
                        headlineContentColor = EditorInk,
                        weekdayContentColor = EditorInk,
                        subheadContentColor = EditorInk,
                        yearContentColor = EditorInk,
                        currentYearContentColor = EditorInk,
                        selectedYearContainerColor = EditorInk,
                        selectedYearContentColor = EditorPaper,
                        selectedDayContainerColor = EditorInk,
                        selectedDayContentColor = EditorPaper,
                        todayDateBorderColor = EditorInk
                    )
                )
            }
        }

        validationMessage?.let { Text(it, color = Color(0xFFB3261E), style = MaterialTheme.typography.bodySmall) }

        SwipeActionButton(
            label = if (item == null) "Add Reminder" else "Edit Reminder",
            activeLabel = if (item == null) "Adding..." else "Updating...",
            doneLabel = if (item == null) "Reminder added" else "Reminder updated",
            trackColor = Color(0xFFF97316),
            knobContentColor = Color(0xFFF97316),
            delayMillis = 1_000L,
            onBegin = {
                val trimmedTitle = title.trim()
                val trimmedDescription = description.trim()
                validationMessage = when {
                    trimmedTitle.isBlank() -> "Enter a reminder name."
                    trimmedDescription.isBlank() -> "Enter what reminds you."
                    dateMillis == null || !hasTime -> "Please select both date and time."
                    else -> null
                }
                val scheduled = dateMillis?.let { selectedDate ->
                    Calendar.getInstance().apply {
                        timeInMillis = selectedDate
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }
                if (validationMessage == null && scheduled != null &&
                    scheduled < System.currentTimeMillis() + 60_000L
                ) {
                    validationMessage = "Choose a time in the next minute or later."
                }
                if (validationMessage == null && scheduled != null) {
                    pendingSave = ReminderItem(
                        id = item?.id ?: UUID.randomUUID().toString(),
                        title = trimmedTitle,
                        timeMillis = scheduled,
                        language = item?.language ?: "en",
                        repeat = "None",
                        enabled = true,
                        description = trimmedDescription,
                        completedOccurrenceAt = item?.completedOccurrenceAt,
                        hiddenFromHome = item?.hiddenFromHome ?: false,
                        startAt = item?.startAt ?: scheduled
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
    }
    }
}
