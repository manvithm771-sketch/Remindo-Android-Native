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
fun HydrationCardOne(modifier: Modifier = Modifier) {
    HydrationCardSurface(
        colors = listOf(Color(0xFF073B67), Color(0xFF087EAD), Color(0xFF59D7E8)),
        modifier = modifier
    ) {
        WaterGlow(Modifier.fillMaxSize(), Color(0xFFB9F8FF), Color(0xFF0B4778))
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            Text("HYDRATION", color = Color.White.copy(.78f), fontSize = 11.sp, letterSpacing = 2.sp, fontFamily = RemindoFonts.Sniglet)
            Spacer(Modifier.height(8.dp))
            Text("A little water.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
            Text("A brighter day.", color = Color(0xFFBDF8FF), fontSize = 25.sp, fontWeight = FontWeight.Bold, fontFamily = RemindoFonts.Fredoka)
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd) {
                Canvas(Modifier.fillMaxWidth().height(112.dp)) {
                    val cx = size.width * .72f
                    val cy = size.height * .54f
                    drawCircle(Brush.radialGradient(listOf(Color.White.copy(.48f), Color.Transparent)), size.minDimension * .52f, Offset(cx, cy))
                    drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(.62f), Color(0xFF9CEEFF).copy(.25f))), Offset(cx - 33.dp.toPx(), cy - 45.dp.toPx()), androidx.compose.ui.geometry.Size(66.dp.toPx(), 94.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(22.dp.toPx()))
                    drawRoundRect(Color.White.copy(.7f), Offset(cx - 12.dp.toPx(), cy - 55.dp.toPx()), androidx.compose.ui.geometry.Size(24.dp.toPx(), 13.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()))
                    drawCircle(Color.White.copy(.7f), 4.dp.toPx(), Offset(cx - 14.dp.toPx(), cy - 22.dp.toPx()))
                }
            }
        }
    }
}
