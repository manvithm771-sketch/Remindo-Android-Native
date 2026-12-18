package com.remindo.app.ui.dashboard.settings.screens.feature_request

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.R

private const val REMINDO_WHATSAPP = "916366381703"

@Composable
fun FeatureRequestAndIssueScreen() {
    val context = LocalContext.current
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    fun openWhatsApp(message: String) {
        val uri = Uri.parse("https://wa.me/$REMINDO_WHATSAPP?text=" + Uri.encode(message))
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
    Column(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.universe_dust), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.universe_dust), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                Text("‹", Modifier.align(Alignment.CenterStart).size(40.dp).clickable { backDispatcher?.onBackPressed() }, color = Color.White, fontSize = 34.sp)
                Text("Feedback & Issues", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(Modifier.fillMaxWidth().padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                FeedbackCard(
                    symbol = "✦",
                    title = "Feature request & feedback",
                    background = Color(0xFF183D29),
                    onClick = { openWhatsApp("Hello Remindo Team, I have a feature request.") }
                )
                FeedbackCard(
                    symbol = "!",
                    title = "Issues",
                    background = Color(0xFF572923),
                    onClick = { openWhatsApp("Hello Remindo Team, I found an issue in the Remindo app.") }
                )
            }
        }
    }
}

@Composable
private fun FeedbackCard(symbol: String, title: String, background: Color, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(21.dp)).background(background)
            .padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 23.dp).clickable(onClick = onClick)
    ) {
        Box(Modifier.size(47.dp).clip(RoundedCornerShape(13.dp)).background(Color(0x55000000)), contentAlignment = Alignment.Center) {
            Text(symbol, color = Color(0xFFEEE9D8), fontSize = 25.sp, fontWeight = FontWeight.Medium)
        }
        Text(title, Modifier.padding(top = 12.dp), color = Color(0xFFEEE9D8), fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.ExtraBold)
    }
}
