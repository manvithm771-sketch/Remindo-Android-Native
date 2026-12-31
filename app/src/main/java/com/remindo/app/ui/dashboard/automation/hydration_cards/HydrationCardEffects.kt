package com.remindo.app.ui.dashboard.automation.hydration_cards

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

internal val HydrationWhite = Color(0xFFF8FEFF)
internal val HydrationInk = Color(0xFF12394A)

@Composable
internal fun HydrationCardSurface(
    colors: List<Color>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(colors))
    ) { content() }
}

@Composable
internal fun WaterGlow(
    modifier: Modifier = Modifier,
    glow: Color,
    secondary: Color
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = .72f), glow.copy(alpha = 0f)),
                center = Offset(size.width * .78f, size.height * .2f),
                radius = size.minDimension * .62f
            ),
            radius = size.minDimension * .62f,
            center = Offset(size.width * .78f, size.height * .2f)
        )
        drawCircle(
            color = secondary.copy(alpha = .22f),
            radius = size.minDimension * .18f,
            center = Offset(size.width * .12f, size.height * .88f)
        )
    }
}

@Composable
internal fun WaterRipple(
    modifier: Modifier = Modifier,
    color: Color,
    centerX: Float = .72f,
    centerY: Float = .73f
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width * centerX, size.height * centerY)
        listOf(.17f, .25f, .34f).forEachIndexed { index, fraction ->
            drawOval(
                color = color.copy(alpha = .34f - index * .08f),
                topLeft = Offset(center.x - size.width * fraction, center.y - size.height * fraction * .24f),
                size = Size(size.width * fraction * 2f, size.height * fraction * .48f),
                style = Stroke(width = (2.5f - index * .45f).dp.toPx())
            )
        }
    }
}

@Composable
internal fun WaterDrop(
    modifier: Modifier = Modifier,
    color: Color
) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * .5f, 0f)
            cubicTo(size.width * .42f, size.height * .2f, 0f, size.height * .62f, size.width * .08f, size.height * .78f)
            cubicTo(size.width * .16f, size.height * 1.08f, size.width * .84f, size.height * 1.08f, size.width * .92f, size.height * .78f)
            cubicTo(size.width, size.height * .62f, size.width * .58f, size.height * .2f, size.width * .5f, 0f)
            close()
        }
        drawPath(path, Brush.linearGradient(listOf(Color.White.copy(alpha = .96f), color, color.copy(alpha = .55f))))
        drawPath(path, Color.White.copy(alpha = .65f), style = Stroke(width = 1.4.dp.toPx()))
        drawOval(
            color = Color.White.copy(alpha = .68f),
            topLeft = Offset(size.width * .27f, size.height * .48f),
            size = Size(size.width * .12f, size.height * .22f)
        )
    }
}
