package com.remindo.app.common.designsystem.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.theme.RemindoFonts
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

private val DateFieldInk = Color(0xFF17130F)
private val DateFieldShape = RoundedCornerShape(14.dp)

/** Date field that opens the shared Remindo reference-matched calendar dialog. */
@Composable
fun CalendarDateField(
    selectedDateMillis: Long?,
    onDateSelected: (Long) -> Unit,
    modifier: Modifier = Modifier,
    fontFamily: androidx.compose.ui.text.font.FontFamily = RemindoFonts.Sniglet,
    borderColor: Color = DateFieldInk
) {
    var showPicker by remember { mutableStateOf(false) }
    val dateLabel = selectedDateMillis?.let {
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(it))
    } ?: "Select date"

    Box(
        modifier = modifier.fillMaxWidth().height(48.dp)
            .border(1.2.dp, borderColor, DateFieldShape)
            .clickable { showPicker = true }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(dateLabel, color = DateFieldInk, fontSize = 15.sp, fontFamily = fontFamily)
    }

    if (showPicker) {
        val selectedUtcMillis = selectedDateMillis?.let { millis ->
            val local = Calendar.getInstance().apply { timeInMillis = millis }
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
            }.timeInMillis
        }
        val today = Calendar.getInstance()
        val minimumUtcMillis = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
        CalendarPickerDialog(
            selectedDateMillis = selectedUtcMillis,
            minimumDateMillis = minimumUtcMillis,
            onDismiss = { showPicker = false },
            onDateSelected = { utcMillis ->
                val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
                val localDate = Calendar.getInstance().apply {
                    clear()
                    set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
                    set(Calendar.HOUR_OF_DAY, 12)
                }
                onDateSelected(localDate.timeInMillis)
                showPicker = false
            }
        )
    }
}

/** Combines the chosen local calendar day with a selected 24-hour time. */
fun combineCalendarDateAndTime(dateMillis: Long, hour24: Int, minute: Int): Long =
    Calendar.getInstance().apply {
        timeInMillis = dateMillis
        set(Calendar.HOUR_OF_DAY, hour24)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
