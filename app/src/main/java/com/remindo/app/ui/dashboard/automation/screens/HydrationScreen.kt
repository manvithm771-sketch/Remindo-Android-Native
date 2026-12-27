package com.remindo.app.features.automation.presentation.hydration

import androidx.compose.ui.unit.sp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.common.designsystem.components.BrushStrokeRow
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
                Text("←", color = HydrationInk, fontFamily = RemindoFonts.App, fontSize = 28.sp)
            }
            Text(
                "Hydration",
                modifier = Modifier.weight(1f),
                color = HydrationInk,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                fontFamily = RemindoFonts.Fredoka
            )
        }

        Button(
            onClick = onAddHydrationReminder,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF23865C),
                contentColor = Color.White
            )
        ) {
            Text(
                "Add Hydration Reminder",
                style = TextStyle(
                    fontFamily = RemindoFonts.Sniglet,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal
                )
            )
        }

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
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(records, key = { _, item -> item.id }) { index, item ->
                            val timeLabel = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                java.util.Calendar.getInstance().apply {
                                    set(java.util.Calendar.HOUR_OF_DAY, item.hour)
                                    set(java.util.Calendar.MINUTE, item.minute)
                                }.time
                            )
                            BrushStrokeRow(
                                index = index,
                                title = item.title,
                                subtitle = "Every day\n$timeLabel · ${if (item.enabled) "Active" else "Paused"}",
                                showSerialNumber = false,
                                onClick = { onEditHydrationReminder(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}
