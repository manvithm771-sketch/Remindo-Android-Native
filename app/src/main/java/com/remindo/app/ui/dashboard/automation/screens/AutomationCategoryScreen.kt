package com.remindo.app.features.automation.presentation

import androidx.compose.ui.unit.sp

import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.common.designsystem.components.BrushStrokeRow
import com.remindo.app.ui.dashboard.automation.hydration_cards.HydrationCardArtwork

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.common.designsystem.components.Timewheel
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.automation.model.AutomationItem
import java.text.DateFormat
import java.util.Calendar
import java.util.UUID

@Composable
internal fun AutomationCategoryScreen(
    category: String,
    viewModel: AutomationViewModel,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (AutomationItem) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val title = categoryTitle(category)
    val records = (state.automations as? RemindoUiState.Success)?.data
        ?.filter { it.type == "REMINDER" && it.category == category }
        ?.sortedWith(compareBy<AutomationItem> { it.hour }.thenBy { it.minute })
        .orEmpty()

    Column(
        modifier = Modifier.fillMaxSize().background(AutomationPaper).padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Text("←", color = AutomationInk, fontFamily = RemindoFonts.App, fontSize = 28.sp)
            }
            Text(title, modifier = Modifier.weight(1f), color = AutomationInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            androidx.compose.material3.TextButton(onClick = onAdd) {
                val addLabel = when (category) {
                    "tablets" -> "Add Tablet Reminder"
                    "auto" -> "Add Bill Reminder"
                    "hydration" -> "Add Hydration Reminder"
                    else -> "Add $title"
                }
                Text(addLabel, color = AutomationGreen)
            }
        }
        when (val data = state.automations) {
            RemindoUiState.Loading -> Text("Loading reminders…", color = AutomationInk, modifier = Modifier.padding(top = 24.dp))
            is RemindoUiState.Error -> Text(data.message, color = AutomationInk, modifier = Modifier.padding(top = 24.dp))
            is RemindoUiState.Success -> {
                if (records.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize().weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            if (category == "hydration") "No hydration reminders" else "No bill reminders yet",
                            color = AutomationInk,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (category == "hydration") "Add your first hydration reminder." else "Add your first bill reminder.",
                            color = AutomationInk.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        OutlinedButton(onClick = onAdd, modifier = Modifier.padding(top = 14.dp)) {
                            Text(if (category == "hydration") "Add hydration reminder" else "Add bill reminder")
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().weight(1f).padding(top = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(records, key = { _, item -> item.id }) { index, item ->
                            if (category == "hydration") {
                                HydrationCardArtwork(
                                    variant = index % 5,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onEdit(item) },
                                    quantityText = item.title,
                                    dateTimeText = "${formatAutomationTime(item.hour, item.minute)} · Every day"
                                )
                            } else {
                                val detail = when {
                                    category == "tablets" && item.mealTiming.isNotBlank() -> item.mealTiming
                                    category == "auto" && item.subtitle.isNotBlank() -> item.subtitle
                                    else -> "Every day"
                                }
                                BrushStrokeRow(
                                    index = index,
                                    title = item.title,
                                    subtitle = "$detail\n${formatAutomationTime(item.hour, item.minute)} · ${if (item.enabled) "Active" else "Paused"}",
                                    showSerialNumber = false,
                                    onClick = { onEdit(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

