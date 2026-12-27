package com.remindo.app.features.automation.presentation.screens.auto

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.components.CalendarPickerDialog
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.automation.model.AutomationItem
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

private val CreditPaper = Color(0xFFFADFB6)
private val CreditInk = Color(0xFF302216)
private val CreditShape = RoundedCornerShape(14.dp)

@Composable
fun AddCreditReminderScreen(
    item: AutomationItem?,
    onBack: () -> Unit,
    onSave: (AutomationItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val oldDetails = item?.subtitle.orEmpty()
    fun savedValue(label: String): String = oldDetails.lineSequence()
        .firstOrNull { it.startsWith("$label:") }?.substringAfter(":")?.trim().orEmpty()

    val dateParser = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply { isLenient = false } }
    val savedSpendDate = remember(item?.id) { runCatching { dateParser.parse(savedValue("Date"))?.time }.getOrNull() }
    var spend by remember(item?.id) { mutableStateOf(savedValue("Spend").removePrefix("₹").trim()) }
    var spendDate by remember(item?.id) { mutableStateOf(savedSpendDate) }
    var reminderDate by remember(item?.id) { mutableStateOf(item?.startAt ?: System.currentTimeMillis()) }
    var hour by remember(item?.id) { mutableIntStateOf(item?.hour ?: 9) }
    var minute by remember(item?.id) { mutableIntStateOf(item?.minute ?: 0) }
    var hasTime by remember(item?.id) { mutableStateOf(item != null) }
    var bank by remember(item?.id) { mutableStateOf(item?.title.orEmpty()) }
    var showSpendPicker by remember { mutableStateOf(false) }
    var showReminderPicker by remember { mutableStateOf(false) }
    var validation by remember(item?.id) { mutableStateOf<String?>(null) }
    var pendingSave by remember(item?.id) { mutableStateOf<AutomationItem?>(null) }

    val todayUtcMillis = remember {
        val today = Calendar.getInstance()
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    Column(
        Modifier.fillMaxSize().background(CreditPaper).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Text("←", color = CreditInk, fontFamily = RemindoFonts.Sniglet, fontSize = 28.sp)
            }
            Text(
                if (item == null) "Add Credit Reminder" else "Edit Credit Reminder",
                color = CreditInk,
                fontFamily = RemindoFonts.Fredoka,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }

        CreditField("How much you spend", spend, { spend = it; validation = null }, "Enter spend amount", numeric = true)
        CreditDateField("Spend date", spendDate, { showSpendPicker = true })
        CreditDateField("Reminder date", reminderDate, { showReminderPicker = true })
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Text("Reminder time", color = CreditInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, fontFamily = RemindoFonts.Sniglet)
            Timewheel(
                hour24 = hour,
                minute = minute,
                isEmpty = !hasTime,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                selectedDateMillis = reminderDate,
                allowPastTime = false,
                emptyText = "Select time",
                fieldShape = CreditShape,
                fieldBorderColor = CreditInk,
                fieldFontFamily = RemindoFonts.Sniglet,
                alignFieldTextStart = true,
                onChange = { h, m -> hour = h; minute = m; hasTime = true; validation = null }
            )
        }
        CreditField("Bank", bank, { bank = it; validation = null }, "Enter bank name")

        validation?.let {
            Text(it, color = Color(0xFFB3261E), fontSize = 13.sp, fontFamily = RemindoFonts.Sniglet)
        }

        SwipeActionButton(
            label = if (item == null) "Save Credit Reminder" else "Update Credit Reminder",
            activeLabel = "Saving...",
            doneLabel = "Reminder saved",
            trackColor = Color(0xFFF28C28),
            knobContentColor = Color(0xFFF28C28),
            delayMillis = 700L,
            onBegin = {
                val scheduledAt = Calendar.getInstance().apply {
                    timeInMillis = reminderDate
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                validation = when {
                    spend.toDoubleOrNull() == null || spend.toDouble() <= 0 -> "Enter a valid spend amount."
                    spendDate == null -> "Select the spend date."
                    !hasTime -> "Select the reminder time."
                    scheduledAt <= System.currentTimeMillis() -> "Choose a future reminder date and time."
                    bank.isBlank() -> "Enter the bank name."
                    else -> null
                }
                if (validation == null) {
                    pendingSave = AutomationItem(
                        id = item?.id ?: UUID.randomUUID().toString(),
                        type = "REMINDER",
                        title = bank.trim(),
                        city = "",
                        hour = hour,
                        minute = minute,
                        language = item?.language ?: "en",
                        enabled = item?.enabled ?: true,
                        category = "credit_card",
                        subtitle = "Spend: ₹${spend.trim()}\\nDate: ${dateParser.format(Date(spendDate!!))}",
                        mealTiming = "",
                        days = emptyList(),
                        startAt = scheduledAt
                    )
                    true
                } else {
                    pendingSave = null
                    false
                }
            },
            onComplete = { pendingSave?.let(onSave) }
        )

        if (item != null) {
            SwipeActionButton(
                label = "Delete Credit Reminder",
                activeLabel = "Deleting...",
                doneLabel = "Deleted",
                trackColor = Color(0xFFDC2626),
                knobContentColor = Color(0xFFDC2626),
                delayMillis = 700L,
                onComplete = { onDelete(item.id) }
            )
        }
    }

    if (showSpendPicker) {
        CreditCalendarPopup(
            selectedDateMillis = spendDate,
            minimumDateMillis = null,
            onDismiss = { showSpendPicker = false },
            onDateSelected = { spendDate = it; validation = null; showSpendPicker = false }
        )
    }
    if (showReminderPicker) {
        CreditCalendarPopup(
            selectedDateMillis = reminderDate,
            minimumDateMillis = todayUtcMillis,
            onDismiss = { showReminderPicker = false },
            onDateSelected = { reminderDate = it; validation = null; showReminderPicker = false }
        )
    }
}

@Composable
private fun CreditCalendarPopup(
    selectedDateMillis: Long?,
    minimumDateMillis: Long?,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val selectedUtc = selectedDateMillis?.let { millis ->
        val local = Calendar.getInstance().apply { timeInMillis = millis }
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }
    CalendarPickerDialog(
        selectedDateMillis = selectedUtc,
        minimumDateMillis = minimumDateMillis,
        onDismiss = onDismiss,
        onDateSelected = { utcMillis ->
            val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
            val localDate = Calendar.getInstance().apply {
                clear()
                set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 12)
            }
            onDateSelected(localDate.timeInMillis)
        }
    )
}

@Composable
private fun CreditDateField(label: String, value: Long?, onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Text(label, color = CreditInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, fontFamily = RemindoFonts.Sniglet)
        Box(
            Modifier.fillMaxWidth().height(48.dp).border(1.2.dp, CreditInk, CreditShape)
                .clickable(onClick = onClick).padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                value?.let { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it)) } ?: "Select date",
                color = CreditInk, fontSize = 15.sp, fontFamily = RemindoFonts.Sniglet
            )
        }
    }
}

@Composable
private fun CreditField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    numeric: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Text(label, color = CreditInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, fontFamily = RemindoFonts.Sniglet)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = CreditInk, fontSize = 16.sp, fontFamily = RemindoFonts.Sniglet),
            placeholder = { Text(placeholder, fontFamily = RemindoFonts.Sniglet) },
            singleLine = true,
            shape = CreditShape,
            keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text)
        )
    }
}
