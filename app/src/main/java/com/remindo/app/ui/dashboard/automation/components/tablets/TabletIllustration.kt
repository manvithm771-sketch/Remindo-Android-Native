package com.remindo.app.features.automation.presentation.tablets

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate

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
