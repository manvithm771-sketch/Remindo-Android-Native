package com.remindo.app.ui.dashboard.automation.hydration_cards

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.theme.RemindoFonts

@Composable
fun HydrationCardTwo(modifier: Modifier = Modifier) {
    HydrationCardSurface(
        colors = listOf(Color(0xFFB8F2E6), Color(0xFF58CFC1), Color(0xFF168C9A)),
        modifier = modifier
    ) {
        WaterGlow(Modifier.fillMaxSize(), Color(0xFFE7FFF9), Color(0xFF087C87))
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            Text("YOUR DAILY RESET", color = Color(0xFF145C61), fontSize = 11.sp, letterSpacing = 1.8.sp, fontFamily = RemindoFonts.Sniglet)
            Spacer(Modifier.height(8.dp))
            Text("Pause.", color = Color(0xFF104B55), fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
            Text("Sip. Refresh.", color = Color(0xFF126B70), fontSize = 25.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd) {
                Canvas(Modifier.fillMaxWidth().height(112.dp)) {
                    val cx = size.width * .72f
                    val cy = size.height * .62f
                    drawCircle(Color.White.copy(.24f), size.minDimension * .48f, Offset(cx, cy))
                    drawCircle(Brush.radialGradient(listOf(Color.White.copy(.82f), Color(0xFFB5FFF2).copy(.12f))), size.minDimension * .34f, Offset(cx, cy))
                    drawOval(Color(0xFF087C87).copy(.24f), Offset(cx - 57.dp.toPx(), cy + 24.dp.toPx()), androidx.compose.ui.geometry.Size(114.dp.toPx(), 19.dp.toPx()))
                    drawCircle(Color.White.copy(.82f), 7.dp.toPx(), Offset(cx - 26.dp.toPx(), cy - 17.dp.toPx()))
                    drawCircle(Color.White.copy(.5f), 4.dp.toPx(), Offset(cx + 30.dp.toPx(), cy - 34.dp.toPx()))
                }
            }
        }
    }
}
