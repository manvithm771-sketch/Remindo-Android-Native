package com.remindo.app.features.todo.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.domain.todo.model.TodoItem
import java.util.Calendar

private val ProgressWhite = Color(0xFFF5F3FA)
private val ProgressMuted = Color(0xFFC4C2CF)
private val ProgressPanel = Color(0xD91C1D22)
private val ProgressMint = Color(0xFF80D8CD)
private val ProgressGreen = Color(0xFF79C69B)
private val ProgressRed = Color(0xFFE58A83)
private val ProgressAmber = Color(0xFFE8C477)

@Composable
internal fun TodoProgressScreen(
    viewModel: TodoViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedMonthOffset by remember { mutableIntStateOf(0) }
    val all = (state.todos as? RemindoUiState.Success)?.data.orEmpty()
    val now = System.currentTimeMillis()
    val todayStart = progressStartOfDay(now)
    val completed = all.filter { it.completed }
    val missed = all.filter { !it.completed && (it.missed || (it.dueAt ?: it.createdAt) < todayStart) }
    val pending = all.filter { !it.completed && it !in missed }
    val consistency = if (all.isEmpty()) 0 else (completed.size * 100 / all.size).coerceIn(0, 100)

    val weekStart = Calendar.getInstance().apply {
        timeInMillis = now
        set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val weekItems = all.filter { (it.dueAt ?: it.createdAt) >= weekStart && (it.dueAt ?: it.createdAt) <= now }
    val selectedMonth = Calendar.getInstance().apply {
        timeInMillis = now
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.MONTH, selectedMonthOffset)
    }
    val selectedMonthStart = selectedMonth.timeInMillis
    val selectedMonthEnd = (selectedMonth.clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis
    val monthItems = all.filter {
        val taskDate = it.dueAt ?: it.createdAt
        taskDate >= selectedMonthStart && taskDate < selectedMonthEnd
    }

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.universe_dust),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(46.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Progress",
                    color = ProgressWhite,
                    fontFamily = RemindoFonts.Fredoka,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
                        Text("←", color = ProgressWhite, fontFamily = RemindoFonts.Fredoka, fontSize = 30.sp)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = ProgressPanel,
                shadowElevation = 7.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "To-Do Consistency",
                        color = ProgressWhite,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(156.dp)) {
                        Canvas(Modifier.fillMaxSize()) {
                            drawArc(
                                color = Color(0xFF484954),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 13.dp.toPx(), cap = StrokeCap.Round)
                            )
                            if (consistency > 0) drawArc(
                                color = ProgressMint,
                                startAngle = -90f,
                                sweepAngle = 360f * consistency / 100f,
                                useCenter = false,
                                style = Stroke(width = 13.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$consistency%", color = ProgressWhite, fontFamily = RemindoFonts.Fredoka, fontSize = 35.sp, fontWeight = FontWeight.Bold)
                            Text("Consistency", color = ProgressMuted, fontFamily = RemindoFonts.ComicNeue, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProgressSummaryTile("Total Tasks", all.size, ProgressMint, Modifier.weight(1f))
                        ProgressSummaryTile("Missed", missed.size, ProgressRed, Modifier.weight(1f))
                        ProgressSummaryTile("Completed", completed.size, ProgressGreen, Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            ProgressPeriodCard(
                "Monthly Overview",
                monthItems,
                selectedMonth,
                Modifier.fillMaxWidth().pointerInput(selectedMonthOffset) {
                    var dragDistance = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount -> dragDistance += dragAmount },
                        onDragEnd = {
                            if (dragDistance < -48f) selectedMonthOffset -= 1
                            else if (dragDistance > 48f) selectedMonthOffset += 1
                            dragDistance = 0f
                        },
                        onDragCancel = { dragDistance = 0f }
                    )
                }
            )

            Spacer(Modifier.height(20.dp))
            Text(
                "All Tasks",
                modifier = Modifier.fillMaxWidth(),
                color = ProgressWhite,
                fontFamily = RemindoFonts.Fredoka,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            val groups = listOf(completed, missed, pending)
            val labels = listOf("Completed", "Missed", "Pending")
            TabRow(
                modifier = Modifier.requiredWidth((LocalConfiguration.current.screenWidthDp + 18).dp).offset(x = (-18).dp),
                selectedTabIndex = selectedTab,
                containerColor = Color(0xD925262D),
                contentColor = ProgressMint
            ) {
                labels.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(label, fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp)
                                Text(groups[index].size.toString(), fontFamily = RemindoFonts.Fredoka, fontSize = 12.sp)
                            }
                        }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            val current = groups[selectedTab]
            if (current.isEmpty()) {
                Text(
                    listOf("No completed tasks yet", "No missed tasks", "No pending tasks")[selectedTab],
                    color = ProgressMuted,
                    fontFamily = RemindoFonts.ComicNeue,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp)
                )
            } else {
                current.forEachIndexed { index, item ->
                    val status = when (selectedTab) {
                        0 -> TodoCardStatus.Completed
                        1 -> TodoCardStatus.Missed
                        else -> TodoCardStatus.Pending
                    }
                    TodoTaskCard(item, index, status = status, strikeThrough = status == TodoCardStatus.Completed)
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProgressPeriodCard(title: String, items: List<TodoItem>, month: Calendar, modifier: Modifier = Modifier) {
    val completed = items.count { it.completed }
    val monthStart = month.timeInMillis
    val monthEnd = (month.clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis
    val todayStart = progressStartOfDay(System.currentTimeMillis())
    val missed = items.count {
        val taskDate = it.dueAt ?: it.createdAt
        !it.completed && (it.missed || (taskDate < todayStart && taskDate >= monthStart && taskDate < monthEnd))
    }
    val pending = (items.size - completed - missed).coerceAtLeast(0)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = ProgressPanel,
        shadowElevation = 5.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                title,
                modifier = Modifier.fillMaxWidth(),
                color = ProgressWhite,
                fontFamily = RemindoFonts.Fredoka,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            val monthName = month.getDisplayName(Calendar.MONTH, Calendar.LONG, java.util.Locale.getDefault()) ?: "Month"
            val monthYear = month.get(Calendar.YEAR)
            Text("$" + "{monthName} $" + "{monthYear}", color = ProgressMuted, fontFamily = RemindoFonts.Sniglet, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            ProgressCount("Total Tasks", items.size, ProgressMint)
            ProgressCount("Completed", completed, ProgressGreen)
            ProgressCount("Missed", missed, ProgressRed)
            ProgressCount("Pending", pending, ProgressAmber)
        }
    }
}

@Composable
private fun ProgressSummaryTile(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0x332F3038), RoundedCornerShape(12.dp))
            .padding(horizontal = 4.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            count.toString(),
            color = color,
            fontFamily = RemindoFonts.Fredoka,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            label,
            color = ProgressMuted,
            fontFamily = RemindoFonts.ComicNeue,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun ProgressCount(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Box(Modifier.size(8.dp).background(color, RoundedCornerShape(50)))
        Text(label, color = ProgressMuted, fontFamily = RemindoFonts.ComicNeue, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(count.toString(), color = ProgressWhite, fontFamily = RemindoFonts.Fredoka, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun progressStartOfDay(timeMillis: Long): Long =
    Calendar.getInstance().apply {
        timeInMillis = timeMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
