package com.remindo.app.ui.dashboard.settings.screens.privacy


import com.remindo.app.common.designsystem.theme.RemindoFonts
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.R

@Composable
fun PrivacyPolicyScreen() {
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val ink = Color(0xFF080807)
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.universe_dust), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                Text("‹", Modifier.align(Alignment.CenterStart).size(40.dp).clickable { backDispatcher?.onBackPressed() }, color = Color.White, fontSize = 34.sp)
                Text("Privacy & Policy", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold, fontFamily = RemindoFonts.Fredoka)
            }
            Column(
                Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 28.dp).clip(RoundedCornerShape(30.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFFF443E), Color(0xFFFF3932), Color(0xFFFF4038))))
                    .padding(horizontal = 24.dp, vertical = 30.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                PolicyParagraph("Remindo is a personal productivity application designed to help users manage reminders, To-do lists, automated reminders, and more...", ink)
                PolicyParagraph("Your privacy matters to us. This Privacy Policy explains what information Remindo uses, how that information is handled, why certain Android permissions are required, and what choices you have regarding your information.", ink)
                PolicyParagraph("By using Remindo, you acknowledge the practices described in this Privacy Policy.", ink)
                PolicySection("Location Information", "Remindo may access your device's location only when the app starts. Location information is used to identify your district and provide relevant weather information through the Weather Report feature.\n\nRemindo does not require continuous location access. When Remindo starts, it gets your device's location once; it does not continuously ask for or track your location.", ink)
                PolicySection("Dropbuy", "When you use Dropbuy, you may provide product links and target prices for price tracking.\n\nProduct information is stored locally on your device.", ink)
                PolicySection("Data Storage and Security", "Remindo is designed to keep application information locally on your device.\n\nHowever, no digital storage system can be guaranteed to be completely secure.\n\nWe do not sell your information because your data is stored locally on your device.", ink)
                PolicySection("External Websites and Services", "Remindo may allow you to interact with external websites and services, including shopping websites through Dropbuy, to collect product prices and images.", ink)
                PolicySection("Contact Us", "If you have questions, concerns, or requests regarding this Privacy Policy or the handling of your information, please contact us through the official contact details provided within the Remindo application.\n\nGo to the Feature Request & Issues page, then tap Issues or Feature request & feedback to contact us.", ink)
                Spacer(Modifier.fillMaxWidth().height(1.dp).background(Color(0x55000000)))
                Text("Thank you for using", color = ink, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                Text("Remindo", color = ink, fontSize = 42.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PolicyParagraph(value: String, color: Color) {
    Text(value, color = color, fontSize = 15.sp, lineHeight = 25.sp, fontWeight = FontWeight.Medium)
}

@Composable
private fun PolicySection(title: String, body: String, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = color, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.ExtraBold)
        Text(body, color = color, fontSize = 15.sp, lineHeight = 25.sp, fontWeight = FontWeight.Medium)
    }
}
