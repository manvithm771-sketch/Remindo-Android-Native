package com.remindo.app.ui.dashboard.settings.screens.feature_request

import com.remindo.app.common.designsystem.theme.RemindoFonts

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.SmsFailed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.R

private const val REMINDO_WHATSAPP = "916366381703"
private val FeedbackText = Color(0xFFEEE9D8)
private val FeedbackBorder = Color(0xFFB8B19A)

@Composable
fun FeatureRequestAndIssueScreen() {
    val context = LocalContext.current
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    fun openWhatsApp(message: String) {
        val uri = Uri.parse("https://wa.me/$REMINDO_WHATSAPP?text=" + Uri.encode(message))
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.universe_dust), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 10.dp)) {
            Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                Text("←", color = Color.White, fontFamily = RemindoFonts.Fredoka, fontSize = 28.sp, modifier = Modifier.align(Alignment.CenterStart).size(28.dp).clickable { backDispatcher?.onBackPressed() })
                Text("Feedback & Issues", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold, fontFamily = RemindoFonts.Fredoka
                )
            }
            Column(Modifier.fillMaxWidth().padding(top = 30.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                FeedbackCard(
                    icon = Icons.Outlined.Lightbulb,
                    title = "Feature request & feedback",
                    background = Color(0xFF183D29),
                    onClick = { openWhatsApp("Hello Remindo Team, I have a feature request.") }
                )
                FeedbackCard(
                    icon = Icons.Outlined.SmsFailed,
                    title = "Issues",
                    background = Color(0xFF572923),
                    onClick = { openWhatsApp("Hello Remindo Team, I found an issue in the Remindo app.") }
                )
            }
        }
    }
}

@Composable
private fun FeedbackCard(icon: ImageVector, title: String, background: Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(background)
            .border(BorderStroke(1.2.dp, FeedbackBorder), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(47.dp).clip(RoundedCornerShape(13.dp))
                .background(Color(0x33201F18))
                .border(BorderStroke(1.2.dp, FeedbackBorder), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(background), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = FeedbackText, modifier = Modifier.size(25.dp))
            }
        }
        Text(
            title,
            Modifier.padding(start = 14.dp),
            color = FeedbackText,
            fontSize = 18.sp,
            lineHeight = 23.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = RemindoFonts.Sniglet
        )
    }
}
