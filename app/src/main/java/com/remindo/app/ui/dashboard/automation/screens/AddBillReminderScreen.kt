package com.remindo.app.features.automation.presentation.screens.auto

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.components.CalendarDateField
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.common.designsystem.components.combineCalendarDateAndTime
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.automation.model.AutomationItem
import java.util.Calendar
import java.util.UUID

private val BillFormPaper = Color(0xFFFADFB6)
private val BillFormInk = Color(0xFF302216)

@Composable
fun AddBillReminderScreen(
    item: AutomationItem?,
    onBack: () -> Unit,
    onSave: (AutomationItem) -> Unit
) {
    var billName by remember(item?.id) { mutableStateOf(item?.title.orEmpty()) }
    var selectedDate by remember(item?.id) { mutableStateOf(item?.startAt ?: System.currentTimeMillis()) }
    var hour by remember(item?.id) { mutableStateOf(item?.hour ?: 9) }
    var minute by remember(item?.id) { mutableStateOf(item?.minute ?: 0) }
    var hasTime by remember(item?.id) { mutableStateOf(item != null) }
    var validation by remember(item?.id) { mutableStateOf<String?>(null) }
    var pending by remember(item?.id) { mutableStateOf<AutomationItem?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(BillFormPaper)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Text("←", color = BillFormInk, fontFamily = RemindoFonts.App, fontSize = 28.sp)
            }
            Text(
                text = if (item == null) "Add Bill Reminder" else "Edit Bill Reminder",
                color = BillFormInk,
                fontFamily = RemindoFonts.Fredoka,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Text("Bill Name", color = BillFormInk, fontFamily = RemindoFonts.Fredoka,
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        androidx.compose.material3.OutlinedTextField(
            value = billName,
            onValueChange = { billName = it; validation = null },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Enter bill name", fontFamily = RemindoFonts.Sniglet) },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
        )

        Text("Reminder Time", color = BillFormInk, fontFamily = RemindoFonts.Fredoka,
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Timewheel(
            hour24 = hour,
            minute = minute,
            isEmpty = !hasTime,
            selectedDateMillis = selectedDate,
            allowPastTime = false,
            onChange = { h, m -> hour = h; minute = m; hasTime = true; validation = null }
        )

        Text("Date", color = BillFormInk, fontFamily = RemindoFonts.Fredoka,
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        CalendarDateField(selectedDateMillis = selectedDate,
            onDateSelected = { selectedDate = it; validation = null })

        Text("Choose when Remindo should remind you about this bill.",
            color = BillFormInk.copy(alpha = 0.72f), fontFamily = RemindoFonts.ComicNeue,
            fontSize = 13.sp)
        validation?.let { Text(it, color = Color(0xFFB3261E), fontFamily = RemindoFonts.ComicNeue) }

        SwipeActionButton(
            label = if (item == null) "Add Bill Reminder" else "Save Changes",
            activeLabel = if (item == null) "Adding..." else "Saving...",
            doneLabel = if (item == null) "Bill reminder added" else "Bill reminder updated",
            trackColor = Color(0xFFF28C28),
            knobContentColor = Color(0xFFF28C28),
            delayMillis = 1_000L,
            labelFontFamily = RemindoFonts.Sniglet,
            onBegin = {
                val now = Calendar.getInstance().apply {
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val dueAt = combineCalendarDateAndTime(selectedDate, hour, minute)
                validation = when {
                    billName.isBlank() -> "Enter the bill name."
                    !hasTime -> "Choose a reminder time."
                    dueAt < now -> "Choose the current time or a future time."
                    else -> null
                }
                if (validation == null) {
                    pending = AutomationItem(
                        id = item?.id ?: UUID.randomUUID().toString(),
                        type = "REMINDER",
                        title = billName.trim(),
                        city = "",
                        hour = hour,
                        minute = minute,
                        language = item?.language ?: "en",
                        enabled = item?.enabled ?: true,
                        category = "bill",
                        subtitle = "Bill payment",
                        mealTiming = "",
                        days = emptyList(),
                        startAt = dueAt
                    )
                    true
                } else {
                    pending = null
                    false
                }
            },
            onComplete = { pending?.let(onSave) }
        )
    }
}
