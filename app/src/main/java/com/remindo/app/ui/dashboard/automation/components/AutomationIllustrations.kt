package com.remindo.app.features.automation.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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

@Composable
internal fun TabletIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val u = size.minDimension / 120f
        rotate(-34f, pivot = Offset(size.width*.54f, size.height*.40f)) {
            val left = size.width*.22f
            val top = size.height*.15f
            val w = size.width*.62f
            val h = size.height*.34f
            drawRoundRect(Color(0xFF4A1715), Offset(left, top), Size(w,h), androidx.compose.ui.geometry.CornerRadius(h/2))
            drawRoundRect(Color(0xFFF7F5F0), Offset(left+2*u, top+2*u), Size(w-4*u,h-4*u), androidx.compose.ui.geometry.CornerRadius(h/2))
            drawRoundRect(Color(0xFFE51D2A), Offset(left+2*u, top+2*u), Size(w*.51f,h-4*u), androidx.compose.ui.geometry.CornerRadius(h/2))
            drawLine(Color(0xFF9A9A9A), Offset(left+w*.51f,top+4*u), Offset(left+w*.51f,top+h-4*u), 1.5f*u)
        }
        rotate(-18f, pivot = Offset(size.width*.45f, size.height*.72f)) {
            val center = Offset(size.width*.43f, size.height*.73f)
            drawCircle(Color(0xFF9C9C9C), 22f*u, center)
            drawCircle(Color(0xFFF8F7F3), 19f*u, center)
            drawLine(Color(0xFFB9B9B9), Offset(center.x-16*u,center.y), Offset(center.x+16*u,center.y), 1.8f*u)
        }
    }
}

@Composable
internal fun AutoReminderIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val u = size.minDimension / 150f
        val blue = Color(0xFF075B91)
        val c = Offset(size.width*.5f, size.height*.5f)
        val r = size.minDimension*.39f
        drawArc(blue, 218f, 285f, false, Offset(c.x-r,c.y-r), Size(2*r,2*r), style=Stroke(4*u, cap=StrokeCap.Round))
        drawArc(blue, 38f, 285f, false, Offset(c.x-r,c.y-r), Size(2*r,2*r), style=Stroke(4*u, cap=StrokeCap.Round))
        val arrow1 = Path().apply { moveTo(c.x+r*.83f,c.y-r*.55f); lineTo(c.x+r*1.05f,c.y-r*.62f); lineTo(c.x+r*.99f,c.y-r*.36f) }
        val arrow2 = Path().apply { moveTo(c.x-r*.83f,c.y+r*.55f); lineTo(c.x-r*1.05f,c.y+r*.62f); lineTo(c.x-r*.99f,c.y+r*.36f) }
        drawPath(arrow1, blue, style=Stroke(4*u, cap=StrokeCap.Round))
        drawPath(arrow2, blue, style=Stroke(4*u, cap=StrokeCap.Round))
        val gear = Path()
        for (i in 0 until 32) {
            val angle = -PI/2 + i*PI/16
            val radius = if (i%4==0 || i%4==1) 34*u else 28*u
            val p=Offset(c.x+cos(angle).toFloat()*radius,c.y+sin(angle).toFloat()*radius)
            if(i==0) gear.moveTo(p.x,p.y) else gear.lineTo(p.x,p.y)
        }
        gear.close()
        drawPath(gear, Color(0xFF8CC9E8))
        drawPath(gear, blue, style=Stroke(3.5f*u))
        drawCircle(Color(0xFFFFD35A), 13*u, c)
        drawCircle(blue, 13*u, c, style=Stroke(2*u))
        val check=Path().apply { moveTo(c.x-6*u,c.y); lineTo(c.x-1*u,c.y+5*u); lineTo(c.x+8*u,c.y-6*u) }
        drawPath(check, blue, style=Stroke(3*u, cap=StrokeCap.Round))
    }
}

@Composable
internal fun HydrationIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val u=size.minDimension/80f
        val blue=Color(0xFF075B91)
        val drop=Path().apply {
            moveTo(size.width*.40f,size.height*.05f)
            cubicTo(size.width*.30f,size.height*.25f,size.width*.12f,size.height*.39f,size.width*.18f,size.height*.53f)
            cubicTo(size.width*.22f,size.height*.72f,size.width*.58f,size.height*.76f,size.width*.66f,size.height*.53f)
            cubicTo(size.width*.72f,size.height*.37f,size.width*.51f,size.height*.18f,size.width*.40f,size.height*.05f)
            close()
        }
        drawPath(drop, Color(0xFFBDE7FA))
        drawPath(drop, blue, style=Stroke(2.2f*u))
        val glass=Path().apply {
            moveTo(size.width*.13f,size.height*.58f); lineTo(size.width*.69f,size.height*.58f)
            lineTo(size.width*.61f,size.height*.98f); lineTo(size.width*.21f,size.height*.98f); close()
        }
        drawPath(glass, Color(0xFFE9F7FC))
        drawPath(glass, blue, style=Stroke(2.2f*u))
        val water=Path().apply {
            moveTo(size.width*.18f,size.height*.69f); lineTo(size.width*.65f,size.height*.69f)
            lineTo(size.width*.59f,size.height*.94f); lineTo(size.width*.24f,size.height*.94f); close()
        }
        drawPath(water, Color(0xFF36C7E8))
        drawLine(blue,Offset(size.width*.73f,size.height*.52f),Offset(size.width*.88f,size.height*.42f),2.5f*u,cap=StrokeCap.Round)
        drawCircle(blue,2.5f*u,Offset(size.width*.82f,size.height*.34f))
        drawCircle(blue,1.8f*u,Offset(size.width*.92f,size.height*.30f))
    }
}
