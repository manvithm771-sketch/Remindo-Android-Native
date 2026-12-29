package com.remindo.app.features.automation.presentation.digitaldetox

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.theme.RemindoFonts
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DoomPaper = Color(0xFFFADFB6)
private val DoomInk = Color(0xFF19110D)
private val DoomCard = Color(0xFFE7E9D8)
private val DoomMuted = Color(0xFF62564C)

@Composable
internal fun DoomScrollingScreen(onBack: () -> Unit) {
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val date = remember(currentTimeMillis) {
        SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val time = remember(currentTimeMillis) {
        SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date(currentTimeMillis))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DoomPaper)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = DoomInk
                )
            }
            Text(
                text = "Doom Scrolling",
                modifier = Modifier.weight(1f).padding(end = 44.dp),
                color = DoomInk,
                fontFamily = RemindoFonts.Fredoka,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DoomCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Date and Time",
                    color = DoomInk,
                    fontFamily = RemindoFonts.Fredoka,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "DATE",
                        color = DoomMuted,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 11.sp
                    )
                    Text(
                        text = date,
                        color = DoomInk,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 16.sp
                    )
                }
                Spacer(Modifier.height(1.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "TIME",
                        color = DoomMuted,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 11.sp
                    )
                    Text(
                        text = time,
                        color = DoomInk,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
