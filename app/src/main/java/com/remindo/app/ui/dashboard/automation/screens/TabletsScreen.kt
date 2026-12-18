package com.remindo.app.features.automation.presentation.screens.tablets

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
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.features.automation.presentation.AutomationViewModel

import java.util.Locale

private val TabletBg = Color(0xFFFADFB6)
private val TabletInk = Color(0xFF302216)

@Composable
fun TabletsScreen(viewModel: AutomationViewModel, onBack: () -> Unit, onAdd: () -> Unit, onEdit: (AutomationItem) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val entries = (state.automations as? RemindoUiState.Success)?.data
        ?.filter { it.type == "REMINDER" && it.category == "tablets" }
        ?.sortedWith(compareBy<AutomationItem> { it.hour }.thenBy { it.minute }).orEmpty()
    Column(Modifier.fillMaxSize().background(TabletBg).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = TabletInk) }
            Text("Tablets Reminder", Modifier.weight(1f), color = TabletInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Text("Your daily tablet schedule", color = TabletInk.copy(alpha=.7f), modifier = Modifier.padding(start=12.dp, bottom=16.dp))
        when (val result = state.automations) {
            RemindoUiState.Loading -> Text("Loading tablet reminders…", color=TabletInk)
            is RemindoUiState.Error -> Text(result.message, color=TabletInk)
            is RemindoUiState.Success -> if (entries.isEmpty()) {
                Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
                    Text("No tablet reminders yet", color=TabletInk, style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.Bold)
                    Text("Add a tablet and choose its daily meal timing.", color=TabletInk.copy(alpha=.7f), modifier=Modifier.padding(top=6.dp))
                }
            } else {
                LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    items(entries, key={it.id}) { item ->
                        Card(Modifier.fillMaxWidth().clickable { onEdit(item) }, shape=RoundedCornerShape(18.dp), colors=CardDefaults.cardColors(containerColor=Color(0xFFFFF4E2))) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment=Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                    Text(item.title, color=TabletInk, style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.Bold)
                                    Text(item.mealTiming.ifBlank { "Every day" }, color=TabletInk.copy(alpha=.7f), style=MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment=Alignment.End) {
                                    Text(String.format(Locale.getDefault(), "%02d:%02d", item.hour, item.minute), color=TabletInk, fontWeight=FontWeight.Bold)
                                    Text(if(item.enabled) "Active" else "Paused", color=TabletInk.copy(alpha=.65f), style=MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(onClick=onAdd, modifier=Modifier.align(Alignment.End).padding(top=12.dp), containerColor=TabletInk, contentColor=TabletBg) {
            Icon(Icons.Default.Add, contentDescription="Add tablet reminder")
        }
    }
}
