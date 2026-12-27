package com.remindo.app.features.automation.presentation.screens.tablets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.components.BrushStrokeRow
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.automation.model.AutomationItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val TabletDetailsPaper = Color(0xFFFADFB6)
private val TabletDetailsInk = Color(0xFFEEE9D8)
private val TabletDetailsPaperInk = Color(0xFF382315)
private val TabletDetailsMuted = Color(0xFFB7DDBB)
private val TabletDetailsCard = Color(0xFF183D29)
private val TabletDetailsBorder = Color(0xFFB8B19A)
private val TabletDetailsDanger = Color(0xFFDC2626)

@Composable
fun TabletsReminderDetailsScreen(
    item: AutomationItem,
    index: Int,
    onBack: () -> Unit,
    onEdit: (AutomationItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val scheduledAt = remember(item.id, item.startAt, item.hour, item.minute) {
        item.startAt ?: Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, item.hour)
            set(Calendar.MINUTE, item.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val dateLabel = remember(scheduledAt) {
        SimpleDateFormat("EEE, MMM d yyyy", Locale.getDefault()).format(Date(scheduledAt))
    }
    val timeLabel = remember(item.hour, item.minute) {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, item.hour)
            set(Calendar.MINUTE, item.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.let { SimpleDateFormat("h:mm a", Locale.getDefault()).format(it.time) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TabletDetailsPaper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = "Tablets Reminder Details",
                color = TabletDetailsPaperInk,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                fontFamily = RemindoFonts.Fredoka
            )
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Text("←", color = TabletDetailsPaperInk, fontFamily = RemindoFonts.App, fontSize = 28.sp)
            }
        }

        BrushStrokeRow(
            index = index,
            title = item.title,
            subtitle = timeLabel,
            showSerialNumber = true,
            modifier = Modifier.fillMaxWidth(),
            titleFontFamily = RemindoFonts.Sniglet
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = TabletDetailsCard),
            border = BorderStroke(1.dp, TabletDetailsBorder)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "TABLET NAME",
                        color = TabletDetailsMuted,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = RemindoFonts.Sniglet
                    )
                    Text(
                        text = item.title,
                        color = TabletDetailsInk,
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = RemindoFonts.Sniglet
                    )
                }
                if (item.mealTiming.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "MEAL TIMING",
                            color = TabletDetailsMuted,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = RemindoFonts.Sniglet
                        )
                        Text(
                            text = item.mealTiming,
                            color = TabletDetailsInk,
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = RemindoFonts.Sniglet
                        )
                    }
                }
                if (item.followUpMinutes.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "IF YOU MISSED THE REMINDER, REMIND AGAIN",
                            color = TabletDetailsMuted,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = RemindoFonts.Sniglet
                        )
                        val followUpTimes = item.followUpMinutes
                            .filter { it in 5..30 && it % 5 == 0 }
                            .distinct()
                            .sorted()
                            .map { offset ->
                                SimpleDateFormat("h:mm a", Locale.getDefault())
                                    .format(Date(scheduledAt + offset * 60_000L))
                            }
                        Text(
                            text = followUpTimes.joinToString("  •  "),
                            color = TabletDetailsInk,
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = RemindoFonts.Sniglet
                        )
                    }
                }
                Spacer(
                    modifier = Modifier.fillMaxWidth().height(1.dp).background(TabletDetailsBorder)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TabletDetailValue(label = "DATE", value = dateLabel, modifier = Modifier.weight(1f))
                    TabletDetailValue(label = "TIME", value = timeLabel, modifier = Modifier.weight(1f))
                }
                TabletDetailValue(
                    label = "STATUS",
                    value = if (item.enabled) "Active" else "Paused",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        SwipeActionButton(
            label = "Edit Tablets Reminder",
            activeLabel = "Opening...",
            doneLabel = "Opening...",
            trackColor = Color(0xFFF97316),
            knobContentColor = Color(0xFFF97316),
            delayMillis = 150L,
            labelFontFamily = RemindoFonts.Sniglet,
            onComplete = { onEdit(item) }
        )

        SwipeActionButton(
            label = "Delete Tablets Reminder",
            activeLabel = "Deleting...",
            doneLabel = "Deleted",
            trackColor = TabletDetailsDanger,
            knobContentColor = TabletDetailsDanger,
            delayMillis = 2_000L,
            labelFontFamily = RemindoFonts.Sniglet,
            onComplete = { onDelete(item.id) }
        )
    }
}

@Composable
private fun TabletDetailValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = TabletDetailsMuted,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = RemindoFonts.Sniglet
        )
        Text(
            text = value,
            color = TabletDetailsInk,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            fontFamily = RemindoFonts.Sniglet
        )
    }
}
