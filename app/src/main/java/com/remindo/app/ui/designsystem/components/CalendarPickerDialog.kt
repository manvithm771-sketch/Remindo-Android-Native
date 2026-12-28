package com.remindo.app.common.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.remindo.app.common.designsystem.theme.RemindoFonts
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private val CalendarPaper = Color(0xFFFADFB6)
private val CalendarInk = Color(0xFF17130F)
private val CalendarOutline = Color(0xFF8E7B63)

@Composable
internal fun CalendarPickerDialog(
    selectedDateMillis: Long?,
    minimumDateMillis: Long? = null,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val utc = remember { TimeZone.getTimeZone("UTC") }
    var displayedMonth by remember(selectedDateMillis) {
        mutableStateOf(
            Calendar.getInstance(utc).apply {
                timeInMillis = selectedDateMillis ?: System.currentTimeMillis()
                set(Calendar.DAY_OF_MONTH, 1)
            }
        )
    }
    val minimumDate = minimumDateMillis?.let { millis ->
        Calendar.getInstance(utc).apply { timeInMillis = millis }
    }
    val minimumMonthStart = minimumDate?.let {
        (it.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
    }
    val canGoToPreviousMonth = minimumMonthStart == null ||
        displayedMonth.get(Calendar.YEAR) > minimumMonthStart.get(Calendar.YEAR) ||
        (displayedMonth.get(Calendar.YEAR) == minimumMonthStart.get(Calendar.YEAR) &&
            displayedMonth.get(Calendar.MONTH) > minimumMonthStart.get(Calendar.MONTH))
    val monthTitle = remember(displayedMonth.timeInMillis) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).apply { timeZone = utc }
            .format(displayedMonth.time)
    }
    val firstDayOffset = displayedMonth.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    val daysInMonth = displayedMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    val selectedDay = selectedDateMillis?.let {
        Calendar.getInstance(utc).apply { timeInMillis = it }
            .takeIf { date -> date.get(Calendar.YEAR) == displayedMonth.get(Calendar.YEAR) &&
                date.get(Calendar.MONTH) == displayedMonth.get(Calendar.MONTH) }
            ?.get(Calendar.DAY_OF_MONTH)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .background(CalendarPaper, RoundedCornerShape(24.dp))
                .border(1.5.dp, CalendarInk, RoundedCornerShape(24.dp))
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MonthArrow("‹", enabled = canGoToPreviousMonth) {
                    if (canGoToPreviousMonth) {
                        displayedMonth = (displayedMonth.clone() as Calendar).apply {
                            add(Calendar.MONTH, -1)
                        }
                    }
                }
                Text(
                    monthTitle,
                    color = CalendarInk,
                    fontFamily = RemindoFonts.App,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                MonthArrow("›") {
                    displayedMonth = (displayedMonth.clone() as Calendar).apply {
                        add(Calendar.MONTH, 1)
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { day ->
                    Box(Modifier.weight(1f).height(32.dp), contentAlignment = Alignment.Center) {
                        Text(day, color = CalendarInk.copy(alpha = 0.72f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            val cellCount = ((firstDayOffset + daysInMonth + 6) / 7) * 7
            for (weekStart in 0 until cellCount step 7) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (column in 0..6) {
                        val day = weekStart + column - firstDayOffset + 1
                        Box(
                            modifier = Modifier.weight(1f).height(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (day in 1..daysInMonth) {
                                val isSelected = day == selectedDay
                                val isBeforeMinimum = minimumDate?.let { minimum ->
                                    val candidate = (displayedMonth.clone() as Calendar).apply {
                                        set(Calendar.DAY_OF_MONTH, day)
                                    }
                                    candidate.get(Calendar.YEAR) < minimum.get(Calendar.YEAR) ||
                                        (candidate.get(Calendar.YEAR) == minimum.get(Calendar.YEAR) &&
                                            (candidate.get(Calendar.DAY_OF_YEAR) < minimum.get(Calendar.DAY_OF_YEAR)))
                                } ?: false
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (isSelected) CalendarInk else Color.Transparent,
                                            RoundedCornerShape(50)
                                        )
                                        .clickable(enabled = !isBeforeMinimum) {
                                            val chosen = (displayedMonth.clone() as Calendar).apply {
                                                set(Calendar.DAY_OF_MONTH, day)
                                                set(Calendar.HOUR_OF_DAY, 0)
                                                set(Calendar.MINUTE, 0)
                                                set(Calendar.SECOND, 0)
                                                set(Calendar.MILLISECOND, 0)
                                            }.timeInMillis
                                            onDateSelected(chosen)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        day.toString(),
                                        color = when {
                                            isSelected -> CalendarPaper
                                            isBeforeMinimum -> CalendarInk.copy(alpha = 0.22f)
                                            else -> CalendarInk
                                        },
                                        fontSize = 15.sp,
                                        fontFamily = RemindoFonts.App,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier.fillMaxWidth().height(48.dp)
                    .border(1.2.dp, CalendarInk, RoundedCornerShape(12.dp))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text("Cancel", color = CalendarInk, fontSize = 16.sp, fontFamily = RemindoFonts.App)
            }
        }
    }
}

@Composable
private fun MonthArrow(symbol: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(38.dp)
            .border(1.dp, CalendarOutline, RoundedCornerShape(9.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = CalendarInk.copy(alpha = if (enabled) 1f else 0.25f), fontSize = 27.sp, fontWeight = FontWeight.Normal)
    }
}
