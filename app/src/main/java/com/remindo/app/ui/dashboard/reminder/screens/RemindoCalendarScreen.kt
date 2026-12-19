package com.remindo.app.features.reminders.presentation

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.reminder.model.ReminderItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

private val CalendarWhite = Color(0xFFF3F2F5)
private val CalendarMuted = Color(0xFFB9B8C0)
private val CalendarMint = Color(0xFF80D8CD)
private val CalendarPanel = Color(0xD91C1D22)
private val CalendarCell = Color(0xFF28292F)

@Composable
internal fun RemindoCalendarScreen(
    viewModel: ReminderViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val reminders = (state.reminders as? RemindoUiState.Success)?.data.orEmpty()

    var selectedDate by remember { mutableStateOf(Calendar.getInstance().timeInMillis) }
    var displayedMonth by remember {
        mutableStateOf(Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis)
    }

    val monthCalendar = Calendar.getInstance().apply { timeInMillis = displayedMonth }
    val monthTitle = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(monthCalendar.time)
    val firstDayOffset = monthCalendar.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    val daysInMonth = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val weekCount = ceil((firstDayOffset + daysInMonth) / 7.0).toInt()
    val todayKey = dateKey(System.currentTimeMillis())
    val selectedKey = dateKey(selectedDate)

    // Keep the existing reminder data connection and date grouping intact.
    val remindersByDate = reminders
        .filterNot { it.hiddenFromHome }
        .groupBy { dateKey(it.timeMillis) }
    val selectedReminders = remindersByDate[selectedKey].orEmpty().sortedBy { it.timeMillis }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.universe_dust),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(42.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = CalendarWhite,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text(
                    text = "Remindo Calendar",
                    color = CalendarWhite,
                    fontFamily = RemindoFonts.Fredoka,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = CalendarPanel,
                tonalElevation = 0.dp,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MonthArrow(
                            icon = Icons.Default.ChevronLeft,
                            description = "Previous month",
                            onClick = {
                                displayedMonth = Calendar.getInstance().apply {
                                    timeInMillis = displayedMonth
                                    add(Calendar.MONTH, -1)
                                }.timeInMillis
                            }
                        )
                        Text(
                            text = monthTitle,
                            color = CalendarWhite,
                            fontFamily = RemindoFonts.Fredoka,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        MonthArrow(
                            icon = Icons.Default.ChevronRight,
                            description = "Next month",
                            onClick = {
                                displayedMonth = Calendar.getInstance().apply {
                                    timeInMillis = displayedMonth
                                    add(Calendar.MONTH, 1)
                                }.timeInMillis
                            }
                        )
                    }

                    Spacer(Modifier.height(22.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { day ->
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                color = CalendarMuted,
                                fontFamily = RemindoFonts.Fredoka,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    repeat(weekCount) { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            repeat(7) { weekday ->
                                val day = week * 7 + weekday - firstDayOffset + 1
                                Box(
                                    modifier = Modifier.weight(1f).padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (day in 1..daysInMonth) {
                                        val dayDate = Calendar.getInstance().apply {
                                            timeInMillis = displayedMonth
                                            set(Calendar.DAY_OF_MONTH, day)
                                        }.timeInMillis
                                        val key = dateKey(dayDate)
                                        val count = remindersByDate[key]?.size ?: 0
                                        val selected = key == selectedKey
                                        val isToday = key == todayKey

                                        Column(
                                            modifier = Modifier
                                                .size(43.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) CalendarMint else CalendarCell
                                                )
                                                .clickable { selectedDate = dayDate },
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = day.toString(),
                                                color = if (selected) Color(0xFF18282A) else CalendarWhite,
                                                fontFamily = RemindoFonts.Fredoka,
                                                fontSize = 15.sp,
                                                fontWeight = if (selected || isToday) {
                                                    FontWeight.Bold
                                                } else {
                                                    FontWeight.Medium
                                                },
                                                lineHeight = 17.sp
                                            )
                                            if (count > 0) {
                                                Text(
                                                    text = count.toString(),
                                                    color = if (selected) {
                                                        Color(0xFF244C4A)
                                                    } else {
                                                        Color(0xFFB8C5FF)
                                                    },
                                                    fontFamily = RemindoFonts.App,
                                                    fontSize = 10.sp,
                                                    lineHeight = 11.sp
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(Modifier.size(43.dp))
                                    }
                                }
                            }
                        }
                        if (week != weekCount - 1) Spacer(Modifier.height(4.dp))
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            when (val result = state.reminders) {
                RemindoUiState.Loading -> Text(
                    "Loading reminders…",
                    color = CalendarWhite,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontFamily = RemindoFonts.ComicNeue
                )
                is RemindoUiState.Error -> Text(
                    result.message,
                    color = CalendarWhite,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                is RemindoUiState.Success -> {
                    if (selectedReminders.isEmpty()) {
                        Text(
                            "No reminders on this day",
                            color = CalendarWhite,
                            fontFamily = RemindoFonts.ComicNeue,
                            fontSize = 16.sp,
                            modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        selectedReminders.forEachIndexed { index, item ->
                            CalendarReminderRow(item = item, index = index)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthArrow(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.size(42.dp).clickable { /* handled by the parent arrow callback */ },
        shape = CircleShape,
        color = Color(0xFF25262B),
        shadowElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = CalendarWhite, modifier = Modifier.size(25.dp))
        }
    }
}

@Composable
private fun CalendarReminderRow(item: ReminderItem, index: Int) {
    val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(item.timeMillis))
    val repeatLabel = item.repeat.takeIf {
        it.isNotBlank() && !it.equals("once", ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.brush_1),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.title,
                modifier = Modifier.weight(1f),
                color = Color(0xFF23211E),
                fontFamily = RemindoFonts.Fredoka,
                fontSize = 19.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium
            )
            Column(
                modifier = Modifier.width(88.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (!repeatLabel.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFF7E7C9),
                        shape = CircleShape
                    ) {
                        Text(
                            text = repeatLabel,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            color = Color(0xFF6A4A2A),
                            fontFamily = RemindoFonts.Fredoka,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = time,
                    color = Color(0xFF23211E),
                    fontFamily = RemindoFonts.App,
                    fontSize = 13.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

private fun dateKey(timeMillis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date(timeMillis))
