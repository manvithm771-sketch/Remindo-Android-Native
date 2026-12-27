package com.remindo.app.features.automation.presentation.screens.auto

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.automation.model.AutomationItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

private val CreditPaper = Color(0xFFFADFB6)
private val CreditInk = Color(0xFF302216)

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

    var spend by remember(item?.id) {
        mutableStateOf(savedValue("Spend").removePrefix("₹").trim())
    }
    var spendDate by remember(item?.id) { mutableStateOf(savedValue("Date")) }
    var reminderDate by remember(item?.id) { mutableStateOf(item?.startAt?.let { formatCreditDate(it) }.orEmpty()) }
    var bank by remember(item?.id) { mutableStateOf(item?.title.orEmpty()) }
    var validation by remember(item?.id) { mutableStateOf<String?>(null) }
    var pendingSave by remember(item?.id) { mutableStateOf<AutomationItem?>(null) }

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
        CreditField("Spend date", spendDate, { spendDate = it; validation = null }, "Enter spend date")
        CreditField("Reminder date", reminderDate, { reminderDate = it; validation = null }, "Enter reminder date")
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
                val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply { isLenient = false }
                val parsedSpendDate = runCatching { formatter.parse(spendDate.trim())?.time }.getOrNull()
                val parsedReminderDate = runCatching { formatter.parse(reminderDate.trim())?.time }.getOrNull()
                val today = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val reminderAtNine = parsedReminderDate?.let { millis ->
                    Calendar.getInstance().apply {
                        timeInMillis = millis
                        set(Calendar.HOUR_OF_DAY, 9)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }
                validation = when {
                    spend.toDoubleOrNull() == null || spend.toDouble() <= 0 ->
                        "Enter a valid spend amount."
                    parsedSpendDate == null -> "Enter the spend date as DD/MM/YYYY."
                    parsedReminderDate == null -> "Enter the reminder date as DD/MM/YYYY."
                    reminderAtNine!! < today.timeInMillis -> "Reminder date cannot be in the past."
                    bank.isBlank() -> "Enter the bank name."
                    else -> null
                }
                if (validation == null) {
                    pendingSave = AutomationItem(
                        id = item?.id ?: UUID.randomUUID().toString(),
                        type = "REMINDER",
                        title = bank.trim(),
                        city = "",
                        hour = 9,
                        minute = 0,
                        language = item?.language ?: "en",
                        enabled = item?.enabled ?: true,
                        category = "credit_card",
                        subtitle = "Spend: ₹${spend.trim()}\\nDate: ${spendDate.trim()}",
                        mealTiming = "",
                        days = emptyList(),
                        startAt = reminderAtNine!!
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
}

private fun formatCreditDate(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(millis)

@Composable
private fun CreditField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    numeric: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = CreditInk,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = RemindoFonts.Sniglet
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(
                color = CreditInk,
                fontSize = 16.sp,
                fontFamily = RemindoFonts.Sniglet
            ),
            placeholder = { Text(placeholder, fontFamily = RemindoFonts.Sniglet) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text
            )
        )
    }
}
