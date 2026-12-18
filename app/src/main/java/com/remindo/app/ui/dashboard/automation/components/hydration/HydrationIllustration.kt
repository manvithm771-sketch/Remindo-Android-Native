package com.remindo.app.features.automation.presentation.hydration

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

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
        drawLine(blue,Offset(size.width*.73f,size.height*.52f),Offset(size.width*.88f,size.height*.42f),2.5f*u,cap=androidx.compose.ui.graphics.StrokeCap.Round)
        drawCircle(blue,2.5f*u,Offset(size.width*.82f,size.height*.34f))
        drawCircle(blue,1.8f*u,Offset(size.width*.92f,size.height*.30f))
    }
}
