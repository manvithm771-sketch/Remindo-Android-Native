package com.remindo.app.features.reminders.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.common.designsystem.components.BrushStrokeRow
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.reminder.model.ReminderItem
import java.text.DateFormat
import java.util.Date

private val ReminderPaper = Color(0xFFFADFB6)
private val ReminderInk = Color(0xFF19110D)
private val ReminderBrown = Color(0xFF351B0D)
private val ReminderAccent = Color(0xFFB95B1F)
private val ReminderButtonPaper = Color(0xFFFCEBCF)

@Composable
internal fun ReminderScreen(
    viewModel: ReminderViewModel,
    onAdd: () -> Unit,
    onCalendar: () -> Unit,
    onEdit: (ReminderItem) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<ReminderItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReminderPaper)
            .padding(start = 20.dp, end = 18.dp, top = 16.dp, bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(ReminderPaper),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "REMINDO...",
                modifier = Modifier.weight(1f),
                color = ReminderInk,
                fontSize = 38.sp,
                lineHeight = 44.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.1).sp
            )
            Surface(
                onClick = onCalendar,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = ReminderButtonPaper,
                border = BorderStroke(1.dp, ReminderBrown.copy(alpha = 0.35f)),
                shadowElevation = 1.dp
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = "Remindo Calendar",
                        tint = ReminderBrown,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.size(10.dp))
            Surface(
                onClick = onAdd,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = ReminderAccent,
                contentColor = Color.White,
                shadowElevation = 1.dp
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "Add Reminder", modifier = Modifier.size(24.dp))
                }
            }
        }

        when (val reminders = state.reminders) {
            RemindoUiState.Loading -> {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentAlignment = Alignment.Center
                ) { Text("Loading reminders…", color = ReminderInk) }
            }
            is RemindoUiState.Error -> {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentAlignment = Alignment.Center
                ) { Text(reminders.message, color = ReminderInk) }
            }
            is RemindoUiState.Success -> {
                val visible = reminders.data.filterNot { it.hiddenFromHome }.sortedBy { it.timeMillis }
                if (visible.isEmpty()) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxSize().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No Reminders",
                            color = ReminderInk,
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().weight(1f).padding(top = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(visible, key = { _, item -> item.id }) { index, item ->
                            ReminderCard(
                                item = item,
                                index = index,
                                onEdit = { onEdit(item) },
                                onToggle = { viewModel.setEnabled(item.id, it) },
                                onDelete = { pendingDelete = item }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete reminder?") },
            text = { Text("“${item.title}” will be deleted and its scheduled alarm cancelled.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(item.id)
                    pendingDelete = null
                }) { Text("Delete", color = Color(0xFFB3261E)) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ReminderCard(
    item: ReminderItem,
    index: Int,
    onEdit: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFCEBCF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp)) {
            BrushStrokeRow(
                index = index,
                title = item.title,
                subtitle = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                    .format(Date(item.timeMillis)),
                topRightLabel = if (item.enabled) null else "Paused",
                trailingContent = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit reminder", tint = ReminderBrown)
                    }
                }
            )
            if (item.description.isNotBlank()) {
                Text(item.description, color = ReminderInk.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            }
            Text("Reminder Details", color = ReminderBrown, style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (item.repeat == "None") "One-time" else item.repeat,
                    modifier = Modifier.weight(1f),
                    color = ReminderInk.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(if (item.enabled) "Active" else "Paused", color = ReminderInk.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
                Switch(checked = item.enabled, onCheckedChange = onToggle, modifier = Modifier.padding(start = 4.dp))
                IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, contentDescription = "Delete reminder", tint = ReminderBrown) }
            }
        }
    }
}
