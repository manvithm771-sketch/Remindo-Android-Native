package com.remindo.app.features.automation.presentation.hydration

import androidx.compose.ui.unit.sp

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
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel
import java.text.SimpleDateFormat
import java.util.Locale

private val HydrationPaper = Color(0xFFCFF1D8)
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
                Text("←", color = HydrationInk, fontFamily = RemindoFonts.Outfit, fontSize = 28.sp)
            }
            Text(
                "Hydration",
                modifier = Modifier.weight(1f),
                color = HydrationInk,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                fontFamily = RemindoFonts.Fredoka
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
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = RemindoFonts.Outfit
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
