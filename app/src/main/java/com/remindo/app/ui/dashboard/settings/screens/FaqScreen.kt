package com.remindo.app.ui.dashboard.settings.screens.faq

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts

private val FaqText = Color(0xFFEEE9D8)
private val FaqBorder = Color(0xFFB8B19A)
private val FaqAnswer = Color(0xFFEEE9D8)

@Composable
fun FaqScreen() {
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val cardColors = listOf(
        Color(0xFF183D29), Color(0xFF292719), Color(0xFF572923),
        Color(0xFF201F12), Color(0xFF183D29), Color(0xFF292719),
        Color(0xFF572923), Color(0xFF201F12), Color(0xFF183D29),
        Color(0xFF292719)
    )
    val questions = listOf(
        "How do I create a reminder?" to "Open the Reminder page, tap the + button, enter your reminder title and details, select the date and time, and save it.",
        "How do I edit or delete an existing reminder?" to "Open your Reminder list and select the reminder you want to manage. Use the available edit or delete action to update or remove it.",
        "How do I create a To-do task?" to "Open the To-do List page, tap the + button, enter your task details, choose a date and optional time, and save the task.",
        "What is Automation in Remindo?" to "Automation helps you manage recurring activities with features such as Tablets, Auto Reminder, Hydration and Weather Report. Set up the details and Remindo can remind you on the scheduled days.",
        "How do I set an Automation Reminder?" to "Open the Automation page, choose the feature you want, and tap its Add button. Enter the required details and save the automation reminder.",
        "What is the Remindo Calendar used for?" to "The Remindo Calendar lets you browse dates and view the reminders scheduled for a selected day.",
        "Why does Remindo need notification and alarm permissions?" to "Notifications let Remindo show reminder alerts. Alarm and reminder access helps schedule reminders at the intended time. You can review these permissions on the Permissions page.",
        "What is the Phone status permission used for?" to "Remindo uses phone status access only to check calling-account availability for its reminder-call feature. It does not use this permission to read your call history or contacts.",
        "What should I do if Remindo does not remind me?" to "Check that notifications and Alarms & reminders are enabled for Remindo. Also review your device's battery and background-activity settings, which may affect scheduled alerts.",
        "Will my reminders remain if I uninstall Remindo or clear its app data?" to "Remindo stores app information locally on your device. Clearing app data or uninstalling the app may permanently delete locally stored reminders, To-do tasks and other app information."
    )

    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.universe_dust), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                Text("←", color = Color.White, fontFamily = RemindoFonts.App, fontSize = 28.sp, modifier = Modifier.align(Alignment.CenterStart).size(28.dp).clickable { backDispatcher?.onBackPressed() })
                Text("FAQ", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold, fontFamily = RemindoFonts.Sniglet)
            }
            Column(
                Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                questions.forEachIndexed { index, pair ->
                    Column(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(cardColors[index])
                            .border(BorderStroke(1.2.dp, FaqBorder), RoundedCornerShape(22.dp))
                            .padding(horizontal = 22.dp, vertical = 22.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(47.dp).clip(RoundedCornerShape(13.dp))
                                    .background(Color(0x33201F18))
                                    .border(BorderStroke(1.2.dp, FaqBorder), RoundedCornerShape(13.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text((index + 1).toString().padStart(2, '0'), color = FaqText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(14.dp))
                            Text(pair.first, Modifier.weight(1f), color = FaqText, fontSize = 18.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "•  " + pair.second,
                            Modifier.fillMaxWidth().padding(top = 14.dp),
                            color = FaqAnswer, fontSize = 15.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}