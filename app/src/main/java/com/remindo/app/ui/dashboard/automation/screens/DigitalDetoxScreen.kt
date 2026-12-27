package com.remindo.app.features.automation.presentation.digitaldetox

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.theme.RemindoFonts

private val DetoxPaper = Color(0xFFFADFB6)
private val DetoxInk = Color(0xFF19110D)
private val DetoxBrown = Color(0xFF351B0D)
private val DetoxCard = Color(0xFFE7E9D8)
private val DetoxMuted = Color(0xFF62564C)

@Composable
internal fun DigitalDetoxScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetoxPaper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = DetoxInk
                )
            }
            Text(
                text = "Digital Detox",
                modifier = Modifier.weight(1f).padding(end = 44.dp),
                color = DetoxInk,
                fontFamily = RemindoFonts.Fredoka,
                fontSize = 25.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = "Build awareness of how and when you use your apps.",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            color = DetoxMuted,
            fontFamily = RemindoFonts.ComicNeue,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center
        )

        DetoxSectionCard(
            icon = "📲",
            title = "App Opening",
            description = "Get an awareness call when you open an app you have selected."
        )
        DetoxSectionCard(
            icon = "⏳",
            title = "Doom Scrolling",
            description = "Set a continuous-use time limit and get an awareness call when that time is reached."
        )
        DetoxSectionCard(
            icon = "📊",
            title = "App Usage",
            description = "Review usage time for your selected apps and understand your usage patterns."
        )

        Text(
            text = "Your app activity stays on this device. You control which apps are monitored.",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            color = DetoxMuted,
            fontFamily = RemindoFonts.ComicNeue,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DetoxSectionCard(
    icon: String,
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .detoxDimensionalShadow(21.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DetoxCard),
        border = BorderStroke(1.5.dp, DetoxBrown),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 36.sp)
            Spacer(Modifier.size(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    text = title,
                    color = DetoxInk,
                    fontFamily = RemindoFonts.Fredoka,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    color = DetoxMuted,
                    fontFamily = RemindoFonts.ComicNeue,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

private fun Modifier.detoxDimensionalShadow(cornerRadius: androidx.compose.ui.unit.Dp): Modifier =
    drawBehind {
        val dx = 3.dp.toPx()
        val dy = 5.dp.toPx()
        drawRoundRect(
            color = DetoxBrown,
            topLeft = Offset(dx, dy),
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
        )
    }
