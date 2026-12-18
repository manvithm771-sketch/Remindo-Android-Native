package com.remindo.app.features.automation.presentation.hydration

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel
import java.text.SimpleDateFormat
import java.util.Locale

private val HydrationPaper = Color(0xFFFADFB6)
private val HydrationInk = Color(0xFF302216)
private val HydrationCard = Color(0xFFFFF4E2)

@Composable
fun HydrationScreen(
    viewModel: AutomationViewModel,
    onBack: () -> Unit,
    onAddHydrationReminder: () -> Unit,
    onEditHydrationReminder: (AutomationItem) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val records = (state.automations as? RemindoUiState.Success)?.data
        ?.filter { it.type == "REMINDER" && it.category == "hydration" }
        ?.sortedWith(compareBy<AutomationItem> { it.hour }.thenBy { it.minute })
        .orEmpty()

    Column(
        modifier = Modifier.fillMaxSize().background(HydrationPaper).padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = HydrationInk)
            }
            Text(
                "Hydration",
                modifier = Modifier.weight(1f),
                color = HydrationInk,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "DAILY",
                color = HydrationInk.copy(alpha = 0.65f),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            "Your daily water reminders",
            color = HydrationInk.copy(alpha = 0.72f),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 16.dp)
        )

        when (val result = state.automations) {
            RemindoUiState.Loading -> Text("Loading hydration reminders…", color = HydrationInk)
            is RemindoUiState.Error -> Text(result.message, color = HydrationInk)
            is RemindoUiState.Success -> {
                if (records.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize().weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("No hydration reminders", color = HydrationInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Add a quantity and time to create your first daily water reminder.",
                            color = HydrationInk.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp, bottom = 18.dp)
                        )
                        androidx.compose.material3.Button(onClick = onAddHydrationReminder) {
                            Text("Add Hydration Reminder")
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(records, key = { it.id }) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onEditHydrationReminder(item) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = HydrationCard),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 17.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(item.title, color = HydrationInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Every day", color = HydrationInk.copy(alpha = 0.65f), style = MaterialTheme.typography.bodySmall)
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                                java.util.Calendar.getInstance().apply {
                                                    set(java.util.Calendar.HOUR_OF_DAY, item.hour)
                                                    set(java.util.Calendar.MINUTE, item.minute)
                                                }.time
                                            ),
                                            color = HydrationInk,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(if (item.enabled) "Active" else "Paused", color = HydrationInk.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddHydrationReminder,
            modifier = Modifier.align(Alignment.End).padding(top = 12.dp),
            containerColor = HydrationInk,
            contentColor = HydrationPaper
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add hydration reminder")
        }
    }
}

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.domain.automation.model.AutomationItem
import java.util.Calendar
import java.util.UUID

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
    var hour by remember(item?.id) { mutableStateOf(item?.hour ?: 7) }
    var minute by remember(item?.id) { mutableStateOf(item?.minute ?: 0) }
    var hasTime by remember(item?.id) { mutableStateOf(item != null) }
    var validation by remember(item?.id) { mutableStateOf<String?>(null) }
    var pending by remember(item?.id) { mutableStateOf<AutomationItem?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(AddHydrationPaper).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = AddHydrationInk)
            }
            Text(
                if (item == null) "Add Hydration Reminder" else "Edit Hydration Reminder",
                color = AddHydrationInk,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Text("Water Quantity", color = AddHydrationInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        HydrationQuantityField(value = quantity, onChange = { quantity = it; validation = null })

        Text("Reminder Time", color = AddHydrationInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Timewheel(
            hour24 = hour,
            minute = minute,
            isEmpty = !hasTime,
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
            style = MaterialTheme.typography.bodySmall
        )
        validation?.let { Text(it, color = Color(0xFFB3261E), style = MaterialTheme.typography.bodySmall) }

        SwipeActionButton(
            label = if (item == null) "Add Hydration Reminder" else "Save Changes",
            activeLabel = if (item == null) "Adding..." else "Saving...",
            doneLabel = if (item == null) "Reminder added" else "Reminder updated",
            trackColor = Color(0xFFF97316),
            knobContentColor = Color(0xFFF97316),
            delayMillis = 1_000L,
            onBegin = {
                val now = Calendar.getInstance()
                val currentMinute = (now.clone() as Calendar).apply {
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val selected = (now.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                validation = when {
                    quantity.isBlank() -> "Choose a water quantity."
                    !hasTime -> "Choose a reminder time."
                    selected.timeInMillis >= currentMinute.timeInMillis &&
                        selected.timeInMillis < currentMinute.timeInMillis + 60_000L ->
                        "Choose a time in the next minute or later."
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
                        startAt = item?.startAt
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
            ) { Text("Delete Reminder") }
        }
    }
}
