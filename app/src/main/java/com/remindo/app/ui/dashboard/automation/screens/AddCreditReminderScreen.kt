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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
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
    val existing = item?.subtitle.orEmpty()
    fun savedValue(label: String): String = existing.lineSequence()
        .firstOrNull { it.startsWith("$label:") }?.substringAfter(":")?.trim().orEmpty()

    var cardName by remember(item?.id) { mutableStateOf(item?.title.orEmpty()) }
    var amount by remember(item?.id) { mutableStateOf(savedValue("Amount").removePrefix("₹").trim()) }
    var statementDate by remember(item?.id) { mutableStateOf(savedValue("Statement date")) }
    var dueDate by remember(item?.id) { mutableStateOf(savedValue("Payment due date")) }
    var minimumDue by remember(item?.id) { mutableStateOf(savedValue("Minimum amount due").removePrefix("₹").trim()) }
    var note by remember(item?.id) { mutableStateOf(savedValue("Note")) }
    var hour by remember(item?.id) { mutableStateOf(item?.hour ?: 9) }
    var minute by remember(item?.id) { mutableStateOf(item?.minute ?: 0) }
    var hasTime by remember(item?.id) { mutableStateOf(item != null) }
    var validation by remember(item?.id) { mutableStateOf<String?>(null) }
    var pendingSave by remember(item?.id) { mutableStateOf<AutomationItem?>(null) }

    Column(
        Modifier.fillMaxSize().background(CreditPaper).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Text("←", color = CreditInk, fontFamily = RemindoFonts.App, fontSize = 28.sp)
            }
            Text(
                if (item == null) "Add Credit Reminder" else "Edit Credit Reminder",
                color = CreditInk, fontFamily = RemindoFonts.Fredoka,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text("CARD DETAILS", color = Color(0xFF806443), fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp)
        CreditField("Card nickname", cardName, { cardName = it; validation = null }, "e.g. Platinum card")
        CreditField("Total amount due (₹)", amount, { amount = it; validation = null }, "e.g. 24500", numeric = true)
        CreditField("Minimum amount due (₹)", minimumDue, { minimumDue = it; validation = null }, "e.g. 1200", numeric = true)

        Text("BILLING DATES", color = Color(0xFF806443), fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp)
        CreditField("Statement date", statementDate, { statementDate = it; validation = null }, "DD/MM/YYYY")
        CreditField("Payment due date", dueDate, { dueDate = it; validation = null }, "DD/MM/YYYY")

        Text("REMINDER", color = Color(0xFF806443), fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp)
        Text("Remind me at", color = CreditInk, fontFamily = RemindoFonts.Sniglet)
        Timewheel(
            hour24 = hour, minute = minute, isEmpty = !hasTime,
            onChange = { h, m -> hour = h; minute = m; hasTime = true; validation = null }
        )
        CreditField("Additional note (optional)", note, { note = it }, "e.g. Pay before the due date")

        validation?.let { Text(it, color = Color(0xFFB3261E), fontSize = 13.sp) }
        SwipeActionButton(
            label = if (item == null) "Save Credit Reminder" else "Update Credit Reminder",
            activeLabel = "Saving...", doneLabel = "Reminder saved",
            trackColor = Color(0xFF23865C), knobContentColor = Color(0xFF23865C),
            delayMillis = 700L,
            onBegin = {
                val parsedDue = runCatching {
                    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply { isLenient = false }
                        .parse(dueDate.trim())?.time
                }.getOrNull()
                val now = Calendar.getInstance().apply { set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
                val chosen = (now.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute)
                }
                validation = when {
                    cardName.isBlank() -> "Enter a card nickname."
                    amount.toDoubleOrNull() == null || amount.toDouble() <= 0 -> "Enter a valid total amount due."
                    statementDate.isBlank() -> "Enter the statement date."
                    parsedDue == null -> "Enter the payment due date as DD/MM/YYYY."
                    parsedDue < now.timeInMillis -> "Payment due date cannot be in the past."
                    !hasTime -> "Select a reminder time."
                    chosen.timeInMillis <= now.timeInMillis -> "Choose a reminder time later than now."
                    else -> null
                }
                if (validation == null) {
                    val details = buildString {
                        append("Amount: ₹").append(amount.trim())
                        append("\nStatement date: ").append(statementDate.trim())
                        append("\nPayment due date: ").append(dueDate.trim())
                        if (minimumDue.isNotBlank()) append("\nMinimum amount due: ₹").append(minimumDue.trim())
                        if (note.isNotBlank()) append("\nNote: ").append(note.trim())
                    }
                    pendingSave = AutomationItem(
                        id = item?.id ?: UUID.randomUUID().toString(),
                        type = "REMINDER", title = cardName.trim(), city = "",
                        hour = hour, minute = minute, language = item?.language ?: "en",
                        enabled = item?.enabled ?: true, category = "credit_card",
                        subtitle = details, mealTiming = "", days = emptyList(),
                        startAt = parsedDue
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
                label = "Delete Credit Reminder", activeLabel = "Deleting...", doneLabel = "Deleted",
                trackColor = Color(0xFFDC2626), knobContentColor = Color(0xFFDC2626),
                delayMillis = 700L, onComplete = { onDelete(item.id) }
            )
        }
    }
}

private var pendingCreditSave: AutomationItem? = null

@Composable
private fun CreditField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    numeric: Boolean = false
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label, fontFamily = RemindoFonts.Sniglet) },
        placeholder = { Text(placeholder, fontFamily = RemindoFonts.ComicNeue) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = if (numeric) androidx.compose.ui.text.input.KeyboardType.Decimal
            else androidx.compose.ui.text.input.KeyboardType.Text
        )
    )
}
