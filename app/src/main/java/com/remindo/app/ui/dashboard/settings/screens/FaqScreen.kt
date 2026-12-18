package com.remindo.app.ui.dashboard.settings.screens.faq


import com.remindo.app.common.designsystem.theme.RemindoFonts
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.R

private val FaqPaper = Color(0xFF1C1C1E)
private val FaqLine = Color(0xFF39393C)
private val FaqTan = Color(0xFFE3CEAE)

@Composable
fun FaqScreen() {
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    var expandedFaq by remember { mutableIntStateOf(0) }
    val questions = listOf(
        "How do I create a reminder?" to "Open the Reminder page, tap the + button, enter your reminder title and what you Remind, select the date and time, and save your reminder.",
        "How do I edit or delete an existing reminder?" to "Open your Reminder list and select the reminder you want to manage. Swipe to edit or delete the reminder, as required.",
        "How do I create a To-do task?" to "Open the To-do page, tap the + button, enter your task details, select a date and optional time, and save your task.",
        "What is Automation in Remindo?" to "Automation helps you manage scheduled activities through features such as Tablets, Auto Reminder, Hydration, Weather Report and Dropbuy. Once you set it up, Remindo reminds you automatically every day.",
        "How do I set an Automation Reminder?" to "Open the Automation page, select the automation you want, tap the Add button on that page, fill in the details and tap Add. Your Automation Reminder will be added.",
        "What is Dropbuy, and how does it work?" to "Dropbuy helps you buy products at your target prices. Add a supported shopping product link, review the detected product information, set your target price and choose a price-checking interval. Remindo can notify you when the target-price condition is met.",
        "What happens if I clear Remindo's app data or uninstall the app?" to "Remindo stores your information locally on your device. If you clear the app data or uninstall Remindo, your locally stored reminders, To-do tasks, and other app information may be permanently deleted.",
        "What should I do if Remindo is not reminding me?" to "Check whether Remindo has permission to send notifications and schedule alarms and reminders. Also, make sure your device settings are not restricting Remindo from running in the background."
    )
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.universe_dust), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                Text("‹", Modifier.align(Alignment.CenterStart).size(40.dp).clickable { backDispatcher?.onBackPressed() }, color = Color.White, fontSize = 34.sp)
                Text("FAQ", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold, fontFamily = RemindoFonts.Fredoka)
            }
            Column(Modifier.fillMaxWidth().padding(top = 20.dp).clip(RoundedCornerShape(22.dp)).background(FaqPaper)) {
                questions.forEachIndexed { index, pair ->
                    val expanded = expandedFaq == index
                    Column {
                        Row(
                            Modifier.fillMaxWidth().clickable { expandedFaq = if (expanded) -1 else index }.padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text((index + 1).toString().padStart(2, '0'), color = FaqTan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(12.dp))
                            Text(pair.first, Modifier.weight(1f), color = Color(0xFFF4F4F5), fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium)
                            Text(if (expanded) "⌃" else "⌄", color = Color(0xFFD7D7DB), fontSize = 23.sp)
                        }
                        if (expanded) Text(pair.second, Modifier.padding(start = 48.dp, end = 24.dp, bottom = 20.dp), color = Color(0xFFB8B8BD), fontSize = 14.sp, lineHeight = 22.sp)
                        if (index < questions.lastIndex) Spacer(Modifier.fillMaxWidth().height(1.dp).background(FaqLine))
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
