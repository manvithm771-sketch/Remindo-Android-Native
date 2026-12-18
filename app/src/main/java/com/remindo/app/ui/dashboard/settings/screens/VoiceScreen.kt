package com.remindo.app.ui.dashboard.settings.screens.voice

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.common.designsystem.theme.RemindoFonts

// Voice page heading; the page content is reserved for its future implementation.
@Composable
fun VoiceScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Text(
            "Voice",
            modifier = Modifier.padding(top = 24.dp),
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = RemindoFonts.Fredoka
        )
    }
}
