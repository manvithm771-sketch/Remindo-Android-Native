package com.remindo.app.features.automation.presentation.weather

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun WeatherIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val u = size.minDimension / 100f
        val sun = Color(0xFFFFC21A)
        val cloud = Color(0xFFEAF4FF)
        val cx = size.width * .37f
        val cy = size.height * .37f
        for (i in 0 until 8) {
            val a = i * PI / 4.0
            val start = Offset(cx + cos(a).toFloat() * 27f * u, cy + sin(a).toFloat() * 27f * u)
            val end = Offset(cx + cos(a).toFloat() * 36f * u, cy + sin(a).toFloat() * 36f * u)
            drawLine(sun, start, end, 3.2f * u, cap = StrokeCap.Round)
        }
        drawCircle(sun, 22f * u, Offset(cx, cy))
        val cloudPath = Path().apply {
            moveTo(size.width*.10f, size.height*.73f)
            cubicTo(size.width*.02f, size.height*.70f, size.width*.06f, size.height*.54f, size.width*.20f, size.height*.54f)
            cubicTo(size.width*.23f, size.height*.30f, size.width*.53f, size.height*.30f, size.width*.61f, size.height*.52f)
            cubicTo(size.width*.82f, size.height*.45f, size.width*.97f, size.height*.60f, size.width*.92f, size.height*.77f)
            cubicTo(size.width*.89f, size.height*.91f, size.width*.74f, size.height*.94f, size.width*.57f, size.height*.92f)
            lineTo(size.width*.22f, size.height*.92f)
            cubicTo(size.width*.14f, size.height*.91f, size.width*.08f, size.height*.84f, size.width*.10f, size.height*.73f)
            close()
        }
        drawPath(cloudPath, cloud)
        drawPath(cloudPath, Color(0xFFB6D4F2), style = Stroke(width = 1.2f*u))
    }
}
