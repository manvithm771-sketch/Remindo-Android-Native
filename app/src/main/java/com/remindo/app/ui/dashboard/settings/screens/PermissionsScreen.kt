package com.remindo.app.ui.dashboard.settings.screens.permissions

import android.app.Activity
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
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.platform.permission.NativeOnboardingPermissionController

private val PermissionText = Color(0xFFEEE9D8)
private val PermissionBorder = Color(0xFFB8B19A)
private val PermissionStatus = Color(0xFFB7DDBB)

@Composable
fun PermissionsScreen() {
    val context = LocalContext.current
    val activity = context as? Activity
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val lifecycleOwner = LocalLifecycleOwner.current
    val permissionController = remember(activity) { activity?.let { NativeOnboardingPermissionController(it) } }
    var status by remember { mutableStateOf(permissionController?.readStatus()) }

    DisposableEffect(lifecycleOwner, permissionController) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) status = permissionController?.readStatus()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val cards = listOf(
        PermissionCardData(Icons.Outlined.Notifications, "Notifications", "Used to send reminder and To do notifications.", Color(0xFF183D29), status?.notifications == true) { permissionController?.requestNotifications() },
        PermissionCardData(Icons.Outlined.Alarm, "Alarms & reminders", "Needed for accurate reminder scheduling time.", Color(0xFF292719), status?.exactAlarms == true) { permissionController?.openExactAlarmSettings() },
        PermissionCardData(Icons.Outlined.Smartphone, "Phone status", "Used only for that calling-account availability check. Remindo does not use this permission to read your call history or contacts.", Color(0xFF572923), status?.phoneState == true) { permissionController?.requestPhoneState() },
        PermissionCardData(Icons.Outlined.Phone, "Reminder calling account", "Required for Remindo's reminder-call. This is enabled from Android Calling Accounts.", Color(0xFF201F12), status?.callingAccount == true) { permissionController?.openCallingAccountSettings() }
    )

    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.universe_dust), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.CenterStart).size(28.dp).clickable { backDispatcher?.onBackPressed() }
                )
                Text("Permissions", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold, fontFamily = RemindoFonts.Sniglet)
            }
            Column(
                Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                cards.forEach { card ->
                    Column(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(card.background)
                            .border(BorderStroke(1.2.dp, PermissionBorder), RoundedCornerShape(22.dp))
                            .padding(horizontal = 22.dp, vertical = 22.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
                            Box(
                                Modifier.size(47.dp).clip(RoundedCornerShape(13.dp))
                                    .background(Color(0x33201F18))
                                    .border(BorderStroke(1.2.dp, PermissionBorder), RoundedCornerShape(13.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
                                        .background(card.background),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(card.icon, contentDescription = null, tint = PermissionText, modifier = Modifier.size(25.dp))
                                }
                            }
                            if (card.enabled) {
                                Text("Enabled", Modifier.padding(top = 7.dp), color = PermissionStatus, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text(
                                    "Enable  ›",
                                    Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0x55000000))
                                        .clickable { card.action() }.padding(horizontal = 12.dp, vertical = 9.dp),
                                    color = PermissionText, fontSize = 12.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(card.title, Modifier.padding(top = 12.dp), color = PermissionText, fontSize = 18.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold)
                        Text("•  " + card.description, Modifier.padding(top = 8.dp), color = PermissionText, fontSize = 15.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

private data class PermissionCardData(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val background: Color,
    val enabled: Boolean,
    val action: () -> Unit
)
