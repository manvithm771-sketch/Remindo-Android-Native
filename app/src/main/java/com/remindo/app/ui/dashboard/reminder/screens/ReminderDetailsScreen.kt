package com.remindo.app.features.reminders.presentation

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
import com.remindo.app.common.designsystem.components.SwipeActionButton
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.reminder.model.ReminderItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DetailPaper = Color(0xFFFADFB6)
private val DetailInk = Color(0xFFEEE9D8)
private val DetailPaperInk = Color(0xFF382315)
private val DetailMuted = Color(0xFFB7DDBB)
private val DetailCard = Color(0xFF183D29)
private val DetailBorder = Color(0xFFB8B19A)
private val DetailDanger = Color(0xFFDC2626)

@Composable
internal fun ReminderDetailsScreen(
    item: ReminderItem,
    index: Int,
    onBack: () -> Unit,
    onEdit: (ReminderItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val dateLabel = remember(item.timeMillis) {
        SimpleDateFormat("EEE, MMM d yyyy", Locale.US).format(Date(item.timeMillis))
    }
    val timeLabel = remember(item.timeMillis) {
        SimpleDateFormat("h:mm a", Locale.US).format(Date(item.timeMillis))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailPaper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Reminder Details",
                color = DetailPaperInk,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                fontFamily = RemindoFonts.Fredoka
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Text(
                    "←",
                    color = DetailPaperInk,
                    fontFamily = RemindoFonts.App,
                    fontSize = 28.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEBD2AE), RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = item.title,
                color = DetailPaperInk,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                fontFamily = RemindoFonts.Sniglet
            )
            Text(
                text = timeLabel,
                color = DetailPaperInk,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = RemindoFonts.Sniglet
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DetailCard),
            border = BorderStroke(1.dp, DetailBorder)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "WHAT REMIND YOU",
                        color = DetailMuted,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = RemindoFonts.Sniglet
                    )
                    Text(
                        text = item.description.ifBlank { "No description added." },
                        color = DetailInk,
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = RemindoFonts.Sniglet
                    )
                }
                if (item.followUpMinutes.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "IF YOU MISSED THE REMINDER, REMIND AGAIN",
                            color = DetailMuted,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = RemindoFonts.Sniglet
                        )
                        val followUpTimes = item.followUpMinutes
                            .filter { it in 5..30 && it % 5 == 0 }
                            .distinct()
                            .sorted()
                            .map { offset ->
                                SimpleDateFormat("h:mm a", Locale.US)
                                    .format(Date(item.timeMillis + offset * 60_000L))
                            }
                        Text(
                            text = followUpTimes.joinToString("  •  "),
                            color = DetailInk,
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = RemindoFonts.Sniglet
                        )
                    }
                }
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(DetailBorder)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailValue(
                        label = "DATE",
                        value = dateLabel,
                        modifier = Modifier.weight(1f)
                    )
                    DetailValue(
                        label = "TIME",
                        value = timeLabel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        SwipeActionButton(
            label = "Edit Reminder",
            activeLabel = "Opening...",
            doneLabel = "Opening...",
            trackColor = Color(0xFFF97316),
            knobContentColor = Color(0xFFF97316),
            delayMillis = 150L,
            labelFontFamily = RemindoFonts.Sniglet,
            onComplete = { onEdit(item) }
        )

        SwipeActionButton(
            label = "Delete Reminder",
            activeLabel = "Deleting...",
            doneLabel = "Deleted",
            trackColor = DetailDanger,
            knobContentColor = DetailDanger,
            delayMillis = 2_000L,
            labelFontFamily = RemindoFonts.Sniglet,
            onComplete = { onDelete(item.id) }
        )
    }
}

@Composable
private fun DetailValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = DetailMuted,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = RemindoFonts.Sniglet
        )
        Text(
            text = value,
            color = DetailInk,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            fontFamily = RemindoFonts.Sniglet
        )
    }
}
