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
fun HydrationCardThree(modifier: Modifier = Modifier) {
    HydrationCardSurface(
        colors = listOf(Color(0xFFFFE7B8), Color(0xFFFFB46F), Color(0xFFEF795D)),
        modifier = modifier
    ) {
        WaterGlow(Modifier.fillMaxSize(), Color(0xFFFFF5D9), Color(0xFFB84C4B))
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            Text("A MOMENT FOR YOU", color = Color(0xFF8A463C), fontSize = 11.sp, letterSpacing = 1.7.sp, fontFamily = RemindoFonts.Sniglet)
            Spacer(Modifier.height(8.dp))
            Text("Make room", color = Color(0xFF713B36), fontSize = 27.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
            Text("for refreshment.", color = Color(0xFF9A4D42), fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd) {
                Canvas(Modifier.fillMaxWidth().height(112.dp)) {
                    val cx = size.width * .72f
                    val cy = size.height * .58f
                    drawCircle(Brush.radialGradient(listOf(Color.White.copy(.82f), Color.Transparent)), size.minDimension * .49f, Offset(cx, cy))
                    drawOval(Color(0xFFB44F43).copy(.22f), Offset(cx - 66.dp.toPx(), cy + 23.dp.toPx()), androidx.compose.ui.geometry.Size(132.dp.toPx(), 19.dp.toPx()))
                    drawCircle(Brush.linearGradient(listOf(Color.White, Color(0xFFFFD9B5))), 38.dp.toPx(), Offset(cx, cy - 4.dp.toPx()))
                    drawCircle(Color.White.copy(.75f), 9.dp.toPx(), Offset(cx - 13.dp.toPx(), cy - 17.dp.toPx()))
                }
            }
        }
    }
}
