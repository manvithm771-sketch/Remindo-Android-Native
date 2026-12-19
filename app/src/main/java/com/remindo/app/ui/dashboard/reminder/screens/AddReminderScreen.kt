package com.remindo.app.features.reminders.presentation

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalContext
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.reminder.model.ReminderItem
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import java.util.UUID

private val EditorPaper = Color(0xFFFADFB6)
private val EditorInk = Color(0xFF111111)
private val EditorOrange = Color(0xFFFF7417)
private val FieldShape = RoundedCornerShape(14.dp)

private fun vibrateAfterSave(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    if (!vibrator.hasVibrator()) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(1_000L, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(1_000L)
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun AddReminderScreen(
    item: ReminderItem?,
    onBack: () -> Unit,
    onSave: (ReminderItem) -> Unit
) {
    val context = LocalContext.current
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

    val dateLabel = dateMillis?.let { DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(it)) }.orEmpty()
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EditorInk,
        unfocusedBorderColor = EditorInk,
        focusedTextColor = EditorInk,
        unfocusedTextColor = EditorInk,
        focusedPlaceholderColor = Color(0xFF80715E),
        unfocusedPlaceholderColor = Color(0xFF80715E),
        cursorColor = EditorInk,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent
    )

    Column(
        modifier = Modifier.fillMaxSize().background(EditorPaper)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(58.dp), contentAlignment = Alignment.Center) {
            Text(
                text = if (item == null) "Add Reminder" else "Edit Reminder",
                fontFamily = RemindoFonts.Fredoka,
                color = EditorInk,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "‹",
                modifier = Modifier.align(Alignment.CenterStart).clickable(onClick = onBack).padding(start = 1.dp, end = 16.dp),
                color = EditorInk,
                fontSize = 42.sp,
                fontWeight = FontWeight.Normal
            )
        }

        Text("Reminder Name", modifier = Modifier.padding(top = 20.dp, bottom = 7.dp), color = EditorInk, fontSize = 16.sp, fontFamily = RemindoFonts.Sniglet, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; validationMessage = null },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            placeholder = { Text("e.g. Electricity bill", fontSize = 16.sp) },
            singleLine = true,
            shape = FieldShape,
            colors = fieldColors
        )

        Text("What Remind you", modifier = Modifier.padding(top = 20.dp, bottom = 7.dp), color = EditorInk, fontSize = 16.sp, fontFamily = RemindoFonts.Sniglet, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = description,
            onValueChange = { description = it; validationMessage = null },
            modifier = Modifier.fillMaxWidth().height(104.dp),
            placeholder = { Text("Write what you want to be reminded about", fontSize = 16.sp) },
            minLines = 3,
            shape = FieldShape,
            colors = fieldColors
        )

        Text("Date", modifier = Modifier.padding(top = 24.dp, bottom = 7.dp), color = EditorInk, fontSize = 16.sp, fontFamily = RemindoFonts.Sniglet, fontWeight = FontWeight.SemiBold)
        Box(
            modifier = Modifier.fillMaxWidth().height(48.dp)
                .border(1.2.dp, EditorInk, FieldShape)
                .clickable { showDatePicker = true }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (dateLabel.isNotEmpty()) Text(dateLabel, color = EditorInk, fontSize = 15.sp)
        }

        Text("Time", modifier = Modifier.padding(top = 18.dp, bottom = 7.dp), color = EditorInk, fontSize = 16.sp, fontFamily = RemindoFonts.Sniglet, fontWeight = FontWeight.SemiBold)
        Timewheel(
            hour24 = hour,
            minute = minute,
            isEmpty = !hasTime,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            selectedDateMillis = dateMillis,
            allowPastTime = false,
            emptyText = "",
            fieldShape = FieldShape,
            fieldBorderColor = EditorInk,
            onChange = { selectedHour, selectedMinute ->
                hour = selectedHour
                minute = selectedMinute
                hasTime = true
                validationMessage = null
            }
        )

        validationMessage?.let {
            Text(it, modifier = Modifier.padding(top = 8.dp), color = Color(0xFFB3261E), style = MaterialTheme.typography.bodySmall)
        }

        Box(modifier = Modifier.padding(top = 20.dp)) {
            SwipeActionButton(
                label = if (item == null) "Add Reminder" else "Edit Reminder",
                labelFontFamily = RemindoFonts.Sniglet,
                activeLabel = if (item == null) "Adding..." else "Updating...",
                doneLabel = if (item == null) "Reminder added" else "Reminder updated",
                trackColor = EditorOrange,
                knobContentColor = EditorOrange,
                delayMillis = 1_000L,
                modifier = Modifier.fillMaxWidth().height(58.dp),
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
                    if (validationMessage == null && scheduled != null && scheduled < System.currentTimeMillis() + 60_000L) {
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
                    pendingSave?.let { reminder ->
                        vibrateAfterSave(context)
                        onSave(reminder)
                    }
                }
            )
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedUtcMillis ->
                        val selectedUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = selectedUtcMillis }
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
                }) { Text("Select", color = EditorInk) }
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
}
