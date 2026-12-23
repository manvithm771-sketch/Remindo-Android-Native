package com.remindo.app.features.todo.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.domain.todo.model.TodoItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val TodoBrushResources = intArrayOf(
    com.remindo.app.R.drawable.brush_2, // Coral
    com.remindo.app.R.drawable.brush_3, // Dusty blue
    com.remindo.app.R.drawable.brush_1, // Golden yellow
    com.remindo.app.R.drawable.brush_4, // Sage green
    com.remindo.app.R.drawable.brush_5, // Golden yellow
    com.remindo.app.R.drawable.brush_6, // Coral
    com.remindo.app.R.drawable.brush_7  // Dusty blue
)

internal enum class TodoCardStatus(val label: String, val tint: Color) {
    Completed("Completed", Color(0xFF22C55E)),
    Pending("Pending", Color(0xFFF97316)),
    Missed("Missed", Color(0xFFEF4444))
}

private enum class FutureSwipeDirection { Left, Right }

@Composable
internal fun TodoTaskCard(
    item: TodoItem,
    index: Int,
    modifier: Modifier = Modifier,
    status: TodoCardStatus? = null,
    strikeThrough: Boolean = false,
    enableSwipe: Boolean = false,
    onClick: (() -> Unit)? = null,
    onCompleteTodo: ((String) -> Unit)? = null,
    onMarkMissed: ((String) -> Unit)? = null
) {
    val todayStart = remember(item.dueAt, item.createdAt) {
        todoStartOfDay(System.currentTimeMillis())
    }
    val taskDay = todoStartOfDay(item.dueAt ?: item.createdAt)
    val isFuture = taskDay > todayStart
    var dragOffset by remember(item.id) { mutableFloatStateOf(0f) }
    var isSwiping by remember(item.id) { mutableStateOf(false) }
    var futureSwipeDirection by remember(item.id) { mutableStateOf<FutureSwipeDirection?>(null) }
    val baseColor = when (status) {
        TodoCardStatus.Completed -> Color(0xFF22C55E)
        TodoCardStatus.Pending -> Color(0xFFF97316)
        TodoCardStatus.Missed -> Color(0xFFEF4444)
        null -> Color(0xFFFEEBCC)
    }
    val density = LocalDensity.current
    val futureRevealOffset = when (futureSwipeDirection) {
        FutureSwipeDirection.Right -> 148.dp
        FutureSwipeDirection.Left -> -148.dp
        null -> 0.dp
    }
    val cardOffsetPx = if (isFuture && !isSwiping) with(density) { futureRevealOffset.toPx() } else dragOffset
    val revealThresholdPx = with(density) { 4.dp.toPx() }
    val showLeftReveal = enableSwipe && if (isFuture) futureSwipeDirection == FutureSwipeDirection.Right else isSwiping && dragOffset > revealThresholdPx
    val showRightReveal = enableSwipe && if (isFuture) futureSwipeDirection == FutureSwipeDirection.Left else isSwiping && dragOffset < -revealThresholdPx
    val revealColor = when {
        isFuture && futureSwipeDirection != null -> Color(0xFF4A2B16)
        showLeftReveal -> Color(0xFF053B29)
        showRightReveal -> Color(0xFF5C0B0B)
        else -> Color.Transparent
    }
    val futureMessage = run {
        val days = TodoSwipePolicy.daysUntilTask(taskDay, todayStart)
        "$days ${if (days == 1) "day" else "days"} after you complete this task"
    }
    val cardShape = RoundedCornerShape(20.dp)

    Box(modifier = modifier.fillMaxWidth().clip(cardShape)) {
        Row(
            modifier = Modifier.matchParentSize().background(revealColor).padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isFuture) futureMessage else "Completed",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = RemindoFonts.Sniglet,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                maxLines = 2,
                softWrap = true,
                color = Color.White.copy(alpha = if (showLeftReveal) 1f else 0f)
            )
            Text(
                text = if (isFuture) futureMessage else "Missed",
                color = Color.White.copy(alpha = if (showRightReveal) 1f else 0f),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = RemindoFonts.Sniglet,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
                .then(
                    if (enableSwipe) {
                        Modifier.pointerInput(item.id, isFuture, futureSwipeDirection) {
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    isSwiping = true
                                    dragOffset = 0f
                                },
                                onHorizontalDrag = { change, amount ->
                                    change.consume()
                                    dragOffset = (dragOffset + amount).coerceIn(-size.width.toFloat(), size.width.toFloat())
                                },
                                onDragEnd = {
                                    if (isFuture) {
                                        if (TodoSwipePolicy.shouldRevealFutureTask(dragOffset, 55.dp.toPx())) {
                                            futureSwipeDirection = if (dragOffset > 0f) FutureSwipeDirection.Right else FutureSwipeDirection.Left
                                        } else if (futureSwipeDirection != null) {
                                            futureSwipeDirection = null
                                        }
                                    } else {
                                        val commitThreshold = TodoSwipePolicy.completionThresholdPx(
                                            widthPx = size.width.toFloat(),
                                            minimumPx = 64.dp.toPx(),
                                            maximumPx = 120.dp.toPx()
                                        )
                                        if (dragOffset >= commitThreshold) onCompleteTodo?.invoke(item.id)
                                        else if (dragOffset <= -commitThreshold) onMarkMissed?.invoke(item.id)
                                    }
                                    dragOffset = 0f
                                    isSwiping = false
                                },
                                onDragCancel = {
                                    dragOffset = 0f
                                    isSwiping = false
                                }
                            )
                        }
                    } else Modifier
                ),
            shape = cardShape,
            color = Color.Transparent,
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF471700))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(cardOffsetPx.roundToInt(), 0) }
                    .background(baseColor, cardShape)
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val palette = listOf(
                        Color(0xFF471700), Color(0xFF5C2A0C),
                        Color(0xFF713B18), Color(0xFF3B1A08)
                    )
                    val seed = item.id.hashCode()
                    repeat(28) { line ->
                        val a = (seed * 31 + line * 73).ushr(1)
                        val b = (seed * 17 + line * 127).ushr(2)
                        val x1 = (a % 380).toFloat() / 380f * size.width
                        val y1 = (b % 106).toFloat() / 106f * size.height
                        val length = (16 + (a ushr 5) % 38).toFloat() / 400f * size.width
                        val direction = ((b ushr 4) % 100 - 50).toFloat() / 100f
                        drawLine(
                            color = palette[line % palette.size].copy(alpha = 0.24f + (line % 5) * 0.04f),
                            start = Offset(x1, y1),
                            end = Offset((x1 + length).coerceAtMost(size.width), (y1 + length * direction).coerceIn(0f, size.height)),
                            strokeWidth = 1.1.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    if (status == null) {
                        Image(
                            painter = painterResource(TodoBrushResources[index.mod(TodoBrushResources.size)]),
                            contentDescription = null,
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.FillBounds
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = item.title,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = RemindoFonts.Sniglet,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = Color(0xFF1E1916),
                            textDecoration = if (strikeThrough) androidx.compose.ui.text.style.TextDecoration.LineThrough else androidx.compose.ui.text.style.TextDecoration.None
                        )
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (status != null) {
                                Text(
                                    text = status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = if (status == TodoCardStatus.Completed || status == TodoCardStatus.Missed) {
                                        RemindoFonts.Sniglet
                                    } else {
                                        RemindoFonts.App
                                    },
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                    color = status.tint
                                )
                            }
                            if (item.dueAt != null || (enableSwipe && isFuture)) {
                                val displayTimestamp = item.dueAt ?: item.createdAt
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Text(
                                        text = SimpleDateFormat("h:mm a", Locale.US).format(Date(displayTimestamp)),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = RemindoFonts.Sniglet,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                        color = Color(0xFF1E1916)
                                    )
                                    Text(
                                        text = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(displayTimestamp)),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = RemindoFonts.App,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                        color = Color(0xFF1E1916).copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
