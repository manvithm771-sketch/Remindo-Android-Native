package com.remindo.app.features.automation.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal val AutomationPaper = Color(0xFFFADFB6)
internal val AutomationInk = Color(0xFF19110D)
internal val AutomationMint = Color(0xFFE4F1E9)
internal val AutomationGreen = Color(0xFF438568)
internal val AutomationBrown = Color(0xFF351B0D)
internal val AutomationCard = Color(0xFFFCEBCF)

internal data class AutomationCategoryOption(
    val key: String,
    val title: String,
    val description: String
)

internal val automationCategories = listOf(
    AutomationCategoryOption("weather", "Weather", "View forecasts and manage scheduled weather reports."),
    AutomationCategoryOption("tablets", "Tablets", "Schedule tablet reminders with meal timing."),
    AutomationCategoryOption("auto", "Auto", "Create a daily auto reminder with a title and note."),
    AutomationCategoryOption("hydration", "Hydration", "Set a daily water quantity reminder.")
)

internal fun categoryTitle(category: String): String =
    automationCategories.firstOrNull { it.key == category.trim().lowercase() }?.title ?: "Auto"

internal fun isAutomationCategory(category: String): Boolean =
    automationCategories.any { it.key == category.trim().lowercase() }

internal fun Modifier.automationCardShadow(cornerRadius: androidx.compose.ui.unit.Dp): Modifier =
    drawBehind {
        val dx = 3.dp.toPx()
        val dy = 5.dp.toPx()
        drawRoundRect(
            color = AutomationBrown,
            topLeft = Offset(dx, dy),
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
        )
    }

internal fun formatAutomationTime(hour: Int, minute: Int): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return DateFormat.getTimeInstance(DateFormat.SHORT).format(calendar.time)
}

@Composable
internal fun AutomationDotClock(modifier: Modifier = Modifier) {
    var time by remember { mutableStateOf(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())) }
    LaunchedEffect(Unit) {
        while (true) {
            time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            delay(1_000L)
        }
    }

    val glyphs = mapOf(
        '0' to listOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
        '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
        '2' to listOf("01110", "10001", "00001", "00010", "00100", "01000", "11111"),
        '3' to listOf("11110", "00001", "00001", "01110", "00001", "00001", "11110"),
        '4' to listOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
        '5' to listOf("11111", "10000", "10000", "11110", "00001", "00001", "11110"),
        '6' to listOf("01110", "10000", "10000", "11110", "10001", "10001", "01110"),
        '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
        '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
        '9' to listOf("01110", "10001", "10001", "01111", "00001", "00001", "01110")
    )

    Canvas(modifier = modifier.fillMaxWidth().height(94.dp)) {
        val chars = time.filter { it.isDigit() || it == ':' }
        val columnCount = chars.fold(0) { total, char -> total + if (char == ':') 1 else 5 } + chars.length - 1
        val cell = (size.width / (columnCount + 2)).coerceAtMost(size.height / 8.5f)
        val radius = cell * 0.28f
        val totalWidth = (columnCount - 1) * cell
        val left = (size.width - totalWidth) / 2f
        val top = (size.height - 7 * cell) / 2f
        var column = 0
        chars.forEachIndexed { index, char ->
            if (char == ':') {
                listOf(2, 5).forEach { row ->
                    drawCircle(
                        color = Color(0xFFB3261E),
                        radius = radius,
                        center = Offset(left + column * cell, top + row * cell)
                    )
                }
                column += 1
            } else {
                val pattern = glyphs[char].orEmpty()
                pattern.forEachIndexed { row, line ->
                    line.forEachIndexed { col, bit ->
                        if (bit == '1') {
                            drawCircle(
                                color = AutomationInk,
                                radius = radius,
                                center = Offset(left + (column + col) * cell, top + row * cell)
                            )
                        }
                    }
                }
                column += 5
            }
            if (index != chars.lastIndex) column += 1
        }
    }
}

/** Hard, offset brown extrusion used by the cream cards in the Automation reference. */
internal fun Modifier.automationDimensionalShadow(cornerRadius: androidx.compose.ui.unit.Dp): Modifier =
    drawBehind {
        val dx = 3.dp.toPx()
        val dy = 5.dp.toPx()
        drawRoundRect(
            color = AutomationBrown,
            topLeft = Offset(dx, dy),
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
        )
    }
