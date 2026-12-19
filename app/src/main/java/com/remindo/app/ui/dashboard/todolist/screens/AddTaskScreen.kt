package com.remindo.app.features.todo.presentation

import androidx.compose.ui.unit.sp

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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.RemindoButton
import com.remindo.app.common.designsystem.components.RemindoTextField
import com.remindo.app.common.designsystem.components.Timewheel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddTaskScreen(
    onBack: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedDateUtc by remember { mutableLongStateOf(0L) }
    var selectedHour by remember { mutableStateOf(9) }
    var selectedMinute by remember { mutableStateOf(0) }
    var hasTime by remember { mutableStateOf(false) }
    var timeError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }
    var pendingTask by remember { mutableStateOf<Pair<String, Long>?>(null) }

    CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.bodyLarge.copy(fontFamily = RemindoFonts.Fredoka)) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFADFB6)).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Text("←", color = Color(0xFF19191D), fontFamily = RemindoFonts.Outfit, fontSize = 28.sp)
            }
            Text("Add Task", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF19191D))
        }
        Text("Task", style = MaterialTheme.typography.labelLarge, color = Color(0xFF19191D))
        RemindoTextField(
            value = title,
            onValueChange = { title = it; titleError = false },
            placeholder = "e.g. Buy groceries",
            singleLine = false,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
        if (titleError) {
            Text("Please enter a task.", color = Color(0xFFB91C1C), style = MaterialTheme.typography.bodySmall)
        }
        Text("Date", style = MaterialTheme.typography.labelLarge, color = Color(0xFF19191D))
        RemindoButton(
            label = if (selectedDateUtc == 0L) "Select date" else todoDisplayDate(todoLocalNoonFromUtcDate(selectedDateUtc)),
            onClick = { showDatePicker = true },
            style = com.remindo.app.common.designsystem.components.RemindoButtonStyle.Secondary,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) }
        )
        if (dateError) {
            Text("Please select a date.", color = Color(0xFFB91C1C), style = MaterialTheme.typography.bodySmall)
        }
        Text("Time", style = MaterialTheme.typography.labelLarge, color = Color(0xFF19191D))
        Timewheel(
            hour24 = selectedHour,
            minute = selectedMinute,
            isEmpty = !hasTime,
            selectedDateMillis = if (selectedDateUtc == 0L) null else todoLocalNoonFromUtcDate(selectedDateUtc),
            allowPastTime = true,
            onChange = { hour, minute ->
                selectedHour = hour
                selectedMinute = minute
                hasTime = true
                timeError = false
            }
        )
        if (timeError) {
            Text("Please select a time.", color = Color(0xFFB91C1C), style = MaterialTheme.typography.bodySmall)
        }
        SwipeActionButton(
            label = "Add Task",
            activeLabel = "Adding...",
            doneLabel = "Task added",
            trackColor = Color(0xFFF97316),
            knobContentColor = Color(0xFFF97316),
            delayMillis = 1_000L,
            modifier = Modifier.fillMaxWidth(),
            onBegin = {
                when {
                    title.isBlank() -> {
                        titleError = true
                        pendingTask = null
                        false
                    }
                    selectedDateUtc == 0L -> {
                        dateError = true
                        pendingTask = null
                        false
                    }
                    !hasTime -> {
                        timeError = true
                        pendingTask = null
                        false
                    }
                    else -> {
                        val dueAt = Calendar.getInstance().apply {
                            timeInMillis = todoLocalNoonFromUtcDate(selectedDateUtc)
                            set(Calendar.HOUR_OF_DAY, selectedHour)
                            set(Calendar.MINUTE, selectedMinute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                        pendingTask = title.trim() to dueAt
                        true
                    }
                }
            },
            onComplete = {
                pendingTask?.let { (taskTitle, taskDate) -> onSave(taskTitle, taskDate) }
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateUtc = datePickerState.selectedDateMillis ?: 0L
                    dateError = selectedDateUtc == 0L
                    showDatePicker = false
                }) { Text("Select") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    }
}
