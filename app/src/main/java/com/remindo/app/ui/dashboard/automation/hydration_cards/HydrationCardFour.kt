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
fun HydrationCardFour(modifier: Modifier = Modifier) {
    HydrationCardSurface(
        colors = listOf(Color(0xFF172B52), Color(0xFF344F91), Color(0xFF687DC4)),
        modifier = modifier
    ) {
        WaterGlow(Modifier.fillMaxSize(), Color(0xFF9DCBFF), Color(0xFF101F43))
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            Text("REMINDO HYDRATION", color = Color(0xFFC6D9FF), fontSize = 11.sp, letterSpacing = 1.8.sp, fontFamily = RemindoFonts.Sniglet)
            Spacer(Modifier.height(8.dp))
            Text("Stay in your", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
            Text("flow.", color = Color(0xFFA9D8FF), fontSize = 31.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd) {
                Canvas(Modifier.fillMaxWidth().height(112.dp)) {
                    val cx = size.width * .72f
                    val cy = size.height * .56f
                    drawCircle(Brush.radialGradient(listOf(Color(0xFF9AD8FF).copy(.58f), Color.Transparent)), size.minDimension * .55f, Offset(cx, cy))
                    drawOval(Color(0xFF0A1B40).copy(.5f), Offset(cx - 62.dp.toPx(), cy + 30.dp.toPx()), androidx.compose.ui.geometry.Size(124.dp.toPx(), 18.dp.toPx()))
                    drawRoundRect(Brush.linearGradient(listOf(Color.White.copy(.85f), Color(0xFF7CCBFF).copy(.48f))), Offset(cx - 28.dp.toPx(), cy - 42.dp.toPx()), androidx.compose.ui.geometry.Size(56.dp.toPx(), 75.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()))
                    drawRoundRect(Color.White.copy(.8f), Offset(cx - 10.dp.toPx(), cy - 51.dp.toPx()), androidx.compose.ui.geometry.Size(20.dp.toPx(), 12.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
                    drawCircle(Color.White, 4.dp.toPx(), Offset(cx - 12.dp.toPx(), cy - 21.dp.toPx()))
                }
            }
        }
    }
}
