package com.remindo.app.features.automation.presentation.auto

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
