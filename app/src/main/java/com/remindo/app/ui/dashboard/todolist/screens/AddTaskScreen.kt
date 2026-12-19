package com.remindo.app.features.todo.presentation

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.platform.LocalContext
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.common.designsystem.theme.RemindoFonts
import java.util.Calendar

private val AddTaskPaper = Color(0xFFFADFB6)
private val AddTaskInk = Color(0xFF111111)
private val AddTaskOrange = Color(0xFFFF7417)
private val AddTaskFieldShape = RoundedCornerShape(14.dp)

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddTaskScreen(
    onBack: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    val context = LocalContext.current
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
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AddTaskInk,
        unfocusedBorderColor = AddTaskInk,
        focusedTextColor = AddTaskInk,
        unfocusedTextColor = AddTaskInk,
        focusedPlaceholderColor = Color(0xFF80715E),
        unfocusedPlaceholderColor = Color(0xFF80715E),
        cursorColor = AddTaskInk,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent
    )

    Column(
        modifier = Modifier.fillMaxSize().background(AddTaskPaper)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(58.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "Add Task",
                fontFamily = RemindoFonts.Fredoka,
                color = AddTaskInk,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "‹",
                modifier = Modifier.align(Alignment.CenterStart).clickable(onClick = onBack)
                    .padding(start = 1.dp, end = 16.dp),
                color = AddTaskInk,
                fontSize = 42.sp,
                fontWeight = FontWeight.Normal
            )
        }

        Text(
            "Task",
            modifier = Modifier.padding(top = 20.dp, bottom = 7.dp),
            color = AddTaskInk,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = RemindoFonts.Sniglet,
        )
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; titleError = false },
            modifier = Modifier.fillMaxWidth().height(104.dp),
            placeholder = { Text("e.g. Buy groceries", fontSize = 16.sp) },
            minLines = 3,
            shape = AddTaskFieldShape,
            colors = fieldColors
        )
        if (titleError) {
            Text(
                "Please enter a task.",
                modifier = Modifier.padding(top = 5.dp),
                color = Color(0xFFB91C1C),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Text(
            "Date",
            modifier = Modifier.padding(top = 24.dp, bottom = 7.dp),
            color = AddTaskInk,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = RemindoFonts.Sniglet,
        )
        Box(
            modifier = Modifier.fillMaxWidth().height(48.dp)
                .border(1.2.dp, AddTaskInk, AddTaskFieldShape)
                .clickable { showDatePicker = true }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (selectedDateUtc != 0L) {
                Text(
                    todoDisplayDate(todoLocalNoonFromUtcDate(selectedDateUtc)),
                    color = AddTaskInk,
                    fontSize = 15.sp
                )
            }
        }
        if (dateError) {
            Text(
                "Please select a date.",
                modifier = Modifier.padding(top = 5.dp),
                color = Color(0xFFB91C1C),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Text(
            "Time",
            modifier = Modifier.padding(top = 18.dp, bottom = 7.dp),
            color = AddTaskInk,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = RemindoFonts.Sniglet,
        )
        Timewheel(
            hour24 = selectedHour,
            minute = selectedMinute,
            isEmpty = !hasTime,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            selectedDateMillis = if (selectedDateUtc == 0L) null else todoLocalNoonFromUtcDate(selectedDateUtc),
            allowPastTime = true,
            emptyText = "",
            fieldShape = AddTaskFieldShape,
            fieldBorderColor = AddTaskInk,
            onChange = { hour, minute ->
                selectedHour = hour
                selectedMinute = minute
                hasTime = true
                timeError = false
            }
        )
        if (timeError) {
            Text(
                "Please select a time.",
                modifier = Modifier.padding(top = 5.dp),
                color = Color(0xFFB91C1C),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Box(modifier = Modifier.padding(top = 20.dp)) {
            SwipeActionButton(
                label = "Add Task",
                labelFontFamily = RemindoFonts.Sniglet,
                activeLabel = "Adding...",
                doneLabel = "Task added",
                trackColor = AddTaskOrange,
                knobContentColor = AddTaskOrange,
                delayMillis = 1_000L,
                modifier = Modifier.fillMaxWidth().height(58.dp),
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
                    pendingTask?.let { (taskTitle, taskDate) ->
                        vibrateAfterSave(context)
                        onSave(taskTitle, taskDate)
                    }
                }
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = if (selectedDateUtc == 0L) null else selectedDateUtc
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateUtc = datePickerState.selectedDateMillis ?: 0L
                    dateError = selectedDateUtc == 0L
                    showDatePicker = false
                }) { Text("Select", color = AddTaskInk) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = AddTaskInk)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = AddTaskPaper)
        ) {
            DatePicker(
                state = datePickerState,
                title = { Text("Choose date", color = AddTaskInk) },
                colors = DatePickerDefaults.colors(
                    containerColor = AddTaskPaper,
                    titleContentColor = AddTaskInk,
                    headlineContentColor = AddTaskInk,
                    weekdayContentColor = AddTaskInk,
                    subheadContentColor = AddTaskInk,
                    yearContentColor = AddTaskInk,
                    currentYearContentColor = AddTaskInk,
                    selectedYearContainerColor = AddTaskInk,
                    selectedYearContentColor = AddTaskPaper,
                    selectedDayContainerColor = AddTaskInk,
                    selectedDayContentColor = AddTaskPaper,
                    todayDateBorderColor = AddTaskInk
                )
            )
        }
    }
}
