package com.remindo.app.features.todo.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.todo.model.TodoItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TaskDetailsPaper = Color(0xFFFADFB6)
private val TaskDetailsInk = Color(0xFFEEE9D8)
private val TaskDetailsMuted = Color(0xFFB7DDBB)
private val TaskDetailsGreen = Color(0xFF183D29)
private val TaskDetailsBorder = Color(0xFFB8B19A)

@Composable
internal fun TaskDetailsScreen(
    item: TodoItem,
    onBack: () -> Unit,
    onEdit: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var showEditDialog by remember(item.id) { mutableStateOf(false) }
    var editedTitle by remember(item.id, item.title) { mutableStateOf(item.title) }
    val dateTime = remember(item.dueAt, item.createdAt) {
        Date(item.dueAt ?: item.createdAt)
    }
    val dateLabel = remember(dateTime) {
        SimpleDateFormat("EEE, MMM d yyyy", Locale.US).format(dateTime)
    }
    val timeLabel = remember(dateTime) {
        if (item.dueAt == null) "Not set" else SimpleDateFormat("h:mm a", Locale.US).format(dateTime)
    }

    Column(
        modifier = Modifier.fillMaxSize().background(TaskDetailsPaper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = "Task Details",
                color = Color(0xFF19110D),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = RemindoFonts.Fredoka
            )
            Text(
                text = "‹",
                modifier = Modifier.align(Alignment.CenterStart)
                    .padding(start = 1.dp, end = 16.dp)
                    .clickable(onClick = onBack),
                color = Color(0xFF19110D),
                fontSize = 42.sp,
                fontWeight = FontWeight.Normal
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = TaskDetailsGreen),
            border = BorderStroke(1.dp, TaskDetailsBorder)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "TASK",
                        color = TaskDetailsMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = RemindoFonts.Sniglet
                    )
                    Text(
                        text = item.title,
                        color = TaskDetailsInk,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = RemindoFonts.Sniglet
                    )
                }
                Spacer(Modifier.fillMaxWidth().height(1.dp).background(TaskDetailsBorder))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("DATE", color = TaskDetailsMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Sniglet)
                        Text(dateLabel, color = TaskDetailsInk, fontSize = 14.sp, fontFamily = RemindoFonts.Sniglet)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("TIME", color = TaskDetailsMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Sniglet)
                        Text(timeLabel, color = TaskDetailsInk, fontSize = 14.sp, fontFamily = RemindoFonts.Sniglet)
                    }
                }
            }
        }

        SwipeActionButton(
            label = "Edit Task",
            activeLabel = "Opening...",
            doneLabel = "Edit Task",
            trackColor = Color(0xFFF97316),
            knobContentColor = Color(0xFFF97316),
            delayMillis = 150L,
            labelFontFamily = RemindoFonts.Sniglet,
            onComplete = { showEditDialog = true }
        )
        SwipeActionButton(
            label = "Delete Task",
            activeLabel = "Deleting...",
            doneLabel = "Deleted",
            trackColor = Color(0xFFDC2626),
            knobContentColor = Color(0xFFDC2626),
            delayMillis = 1_000L,
            labelFontFamily = RemindoFonts.Sniglet,
            onComplete = { onDelete(item.id) }
        )
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Task", fontFamily = RemindoFonts.Fredoka) },
            text = {
                OutlinedTextField(
                    value = editedTitle,
                    onValueChange = { editedTitle = it },
                    label = { Text("Task", fontFamily = RemindoFonts.Sniglet) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontFamily = RemindoFonts.Sniglet),
                    singleLine = false
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editedTitle.isNotBlank()) {
                        onEdit(item.id, editedTitle.trim())
                        showEditDialog = false
                    }
                }) { Text("Save", fontFamily = RemindoFonts.Sniglet) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", fontFamily = RemindoFonts.Sniglet)
                }
            }
        )
    }
}
