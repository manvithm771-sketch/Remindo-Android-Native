package com.remindo.app.features.automation.presentation.hydration

import androidx.compose.ui.unit.sp

import com.remindo.app.common.designsystem.theme.RemindoFonts

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.remindo.app.R
import com.remindo.app.common.designsystem.components.CalendarDateField
import com.remindo.app.common.designsystem.components.combineCalendarDateAndTime
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.domain.automation.model.AutomationItem
import java.util.Calendar
import java.util.UUID
import kotlin.math.abs

private val AddHydrationPaper = Color(0xFFFADFB6)
private val AddHydrationInk = Color(0xFF302216)

@Composable
fun AddHydrationReminderScreen(
    item: AutomationItem?,
    onBack: () -> Unit,
    onSave: (AutomationItem) -> Unit,
    onDelete: (String) -> Unit
) {
    var quantity by remember(item?.id) {
        mutableStateOf(item?.title.orEmpty().ifBlank { item?.subtitle.orEmpty() })
    }
    var selectedDate by remember(item?.id) { mutableStateOf(item?.startAt ?: System.currentTimeMillis()) }
    var hour by remember(item?.id) { mutableStateOf(item?.hour ?: 7) }
    var minute by remember(item?.id) { mutableStateOf(item?.minute ?: 0) }
    var hasTime by remember(item?.id) { mutableStateOf(item != null) }
    var validation by remember(item?.id) { mutableStateOf<String?>(null) }
    var pending by remember(item?.id) { mutableStateOf<AutomationItem?>(null) }
    var selectedCard by remember(item?.id) { mutableIntStateOf(0) }

    val hydrationCards = listOf(
        R.drawable.hydration_card_1,
        R.drawable.hydration_card_2,
        R.drawable.hydration_card_3,
        R.drawable.hydration_card_4
    )

    Column(
        modifier = Modifier.fillMaxSize().background(AddHydrationPaper).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Text("←", color = AddHydrationInk, fontFamily = RemindoFonts.Sniglet, fontSize = 28.sp)
            }
            Text(
                if (item == null) "Add Hydration Reminder" else "Edit Hydration Reminder",
                color = AddHydrationInk,
                fontSize = 25.sp,
                fontFamily = RemindoFonts.Fredoka,
                fontWeight = FontWeight.Bold
            )
        }

        // The supplied hydration artwork is shown as a centered, four-card
        // carousel. A horizontal swipe changes exactly one card per gesture.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .pointerInput(hydrationCards.size, selectedCard) {
                    var dragDistance = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount -> dragDistance += dragAmount },
                        onDragEnd = {
                            if (abs(dragDistance) >= 48.dp.toPx()) {
                                selectedCard = when {
                                    dragDistance < 0f -> (selectedCard + 1) % hydrationCards.size
                                    else -> (selectedCard - 1 + hydrationCards.size) % hydrationCards.size
                                }
                            }
                            dragDistance = 0f
                        },
                        onDragCancel = { dragDistance = 0f }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(hydrationCards[selectedCard]),
                contentDescription = "Hydration card ${selectedCard + 1} of ${hydrationCards.size}. Swipe left or right to change card.",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }

        Text("Water Quantity", color = AddHydrationInk, style = MaterialTheme.typography.titleMedium, fontFamily = RemindoFonts.Sniglet, fontWeight = FontWeight.SemiBold)
        HydrationQuantityField(value = quantity, onChange = { quantity = it; validation = null })

        Text("Date", color = AddHydrationInk, style = MaterialTheme.typography.titleMedium, fontFamily = RemindoFonts.Sniglet, fontWeight = FontWeight.SemiBold)
        CalendarDateField(selectedDateMillis = selectedDate, onDateSelected = { selectedDate = it; validation = null })

        Text("Reminder Time", color = AddHydrationInk, style = MaterialTheme.typography.titleMedium, fontFamily = RemindoFonts.Sniglet, fontWeight = FontWeight.SemiBold)
        Timewheel(
            hour24 = hour,
            minute = minute,
            isEmpty = !hasTime,
            emptyText = "",
            modifier = Modifier.height(48.dp),
            selectedDateMillis = selectedDate,
            allowPastTime = false,
            fieldShape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
            fieldBorderColor = Color(0xFF17130F),
            fieldFontFamily = RemindoFonts.Sniglet,
            alignFieldTextStart = true,
            onChange = { h, m ->
                hour = h
                minute = m
                hasTime = true
                validation = null
            }
        )

        Text(
            "This reminder repeats every day until you delete it.",
            color = AddHydrationInk.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodySmall,
            fontFamily = RemindoFonts.Sniglet
        )
        validation?.let { Text(it, color = Color(0xFFB3261E), style = MaterialTheme.typography.bodySmall, fontFamily = RemindoFonts.Sniglet) }

        SwipeActionButton(
            label = if (item == null) "Add Hydration Reminder" else "Save Changes",
            activeLabel = if (item == null) "Adding..." else "Saving...",
            doneLabel = if (item == null) "Reminder added" else "Reminder updated",
            trackColor = Color(0xFFF28C28),
            knobContentColor = Color(0xFFF28C28),
            delayMillis = 1_000L,
            onBegin = {
                val currentMinute = Calendar.getInstance().apply {
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val selectedMillis = combineCalendarDateAndTime(selectedDate, hour, minute)
                validation = when {
                    quantity.isBlank() -> "Choose a water quantity."
                    !hasTime -> "Choose a reminder time."
                    selectedMillis < currentMinute.timeInMillis ->
                        "Choose the current time or a future time."
                    else -> null
                }
                if (validation == null) {
                    pending = AutomationItem(
                        id = item?.id ?: UUID.randomUUID().toString(),
                        type = "REMINDER",
                        title = quantity.trim(),
                        city = "",
                        hour = hour,
                        minute = minute,
                        language = item?.language ?: "en",
                        enabled = item?.enabled ?: true,
                        category = "hydration",
                        subtitle = "",
                        mealTiming = "",
                        days = emptyList(),
                        startAt = selectedMillis
                    )
                    true
                } else {
                    pending = null
                    false
                }
            },
            onComplete = { pending?.let(onSave) }
        )

        if (item != null) {
            OutlinedButton(
                onClick = { onDelete(item.id) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB3261E))
            ) { Text("Delete Reminder", fontFamily = RemindoFonts.Sniglet) }
        }
    }
}
