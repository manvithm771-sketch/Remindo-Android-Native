package com.remindo.app.features.automation.presentation.digitaldetox

import android.content.Context
import android.content.Intent
import android.app.AppOpsManager
import android.os.Process
import android.graphics.drawable.Drawable
import android.provider.Settings
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.core.graphics.drawable.toBitmap
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.platform.digitaldetox.DigitalDetoxMonitorService
import com.remindo.app.platform.digitaldetox.DigitalDetoxPreferences

private val DetoxPaper = Color(0xFFFADFB6)
private val DetoxInk = Color(0xFF19110D)
private val DetoxBrown = Color(0xFF351B0D)
private val DetoxCard = Color(0xFFE7E9D8)
private val DetoxMuted = Color(0xFF62564C)

internal data class DetoxInstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable
)

@Composable
internal fun DigitalDetoxScreen(
    onBack: () -> Unit,
    onOpenAppOpening: () -> Unit,
    onOpenDoomScrolling: () -> Unit,
    onOpenAppUsage: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(DetoxPaper)
            .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DetoxHeader("Digital Detox", onBack)
        Text(
            "Build awareness of how and when you use your apps.",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            color = DetoxMuted, fontFamily = RemindoFonts.ComicNeue, fontSize = 15.sp,
            lineHeight = 21.sp, textAlign = TextAlign.Center
        )
        DetoxSectionCard("📲", "App Opening", "Choose apps that trigger a call when opened.", onOpenAppOpening)
        DetoxSectionCard("⏳", "Doom Scrolling", "Set a continuous-use threshold for Instagram and YouTube.", onOpenDoomScrolling)
        DetoxSectionCard("📊", "App Usage", "Set a usage limit for any selected installed app.", onOpenAppUsage)
        Text(
            "Your selected app rules are stored on this device. No app activity is sent to Firebase.",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            color = DetoxMuted, fontFamily = RemindoFonts.ComicNeue, fontSize = 13.sp,
            lineHeight = 19.sp, textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun AppOpeningScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<DetoxInstalledApp>>(emptyList()) }
    LaunchedEffect(Unit) { apps = loadLaunchableApps(context) }
    Column(Modifier.fillMaxSize().background(DetoxPaper).padding(horizontal = 18.dp, vertical = 10.dp)) {
        DetoxHeader("App Opening", onBack)
        UsageAccessNotice()
        Text("Select any installed app. Remindo will use its existing call system when that app opens.",
            color = DetoxMuted, fontFamily = RemindoFonts.ComicNeue, fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 10.dp))
        if (apps.isEmpty()) {
            Text("No launchable apps were found.", color = DetoxMuted, fontFamily = RemindoFonts.Sniglet)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(apps, key = { it.packageName }) { app ->
                    val enabled = remember(app.packageName) { mutableStateOf(DigitalDetoxPreferences.isOpeningEnabled(context, app.packageName)) }
                    AppRuleRow(app, enabled.value, { checked ->
                        enabled.value = checked
                        DigitalDetoxPreferences.setOpeningEnabled(context, app.packageName, checked)
                        DigitalDetoxMonitorService.sync(context)
                    }, null)
                }
            }
        }
    }
}

@Composable
internal fun AppUsageScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<DetoxInstalledApp>>(emptyList()) }
    LaunchedEffect(Unit) { apps = loadLaunchableApps(context) }
    Column(Modifier.fillMaxSize().background(DetoxPaper).padding(horizontal = 18.dp, vertical = 10.dp)) {
        DetoxHeader("App Usage", onBack)
        UsageAccessNotice()
        Text("Set a time limit separately for each app. If it remains in the foreground when the limit ends, Remindo requests the original call.",
            color = DetoxMuted, fontFamily = RemindoFonts.ComicNeue, fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(apps, key = { it.packageName }) { app ->
                var minutes by remember(app.packageName) { mutableStateOf(DigitalDetoxPreferences.usageMinutes(context, app.packageName)) }
                AppRuleRow(app, minutes > 0, { checked ->
                    minutes = if (checked) 15 else 0
                    DigitalDetoxPreferences.setUsageMinutes(context, app.packageName, minutes)
                    DigitalDetoxMonitorService.sync(context)
                }, if (minutes > 0) {
                    {
                        Column(Modifier.fillMaxWidth().padding(start = 64.dp, end = 12.dp, bottom = 10.dp)) {
                            Text("Limit: $minutes minutes", color = DetoxInk, fontFamily = RemindoFonts.Sniglet, fontSize = 13.sp)
                            Slider(value = minutes.toFloat(), onValueChange = { minutes = it.toInt().coerceAtLeast(1) },
                                valueRange = 1f..120f, steps = 118,
                                onValueChangeFinished = {
                                    DigitalDetoxPreferences.setUsageMinutes(context, app.packageName, minutes)
                                    DigitalDetoxMonitorService.sync(context)
                                })
                        }
                    }
                } else null)
            }
        }
    }
}

@Composable
internal fun DoomScrollingScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<DetoxInstalledApp>>(emptyList()) }
    var enabled by remember { mutableStateOf(DigitalDetoxPreferences.isDoomEnabled(context)) }
    var minutes by remember { mutableStateOf(DigitalDetoxPreferences.doomMinutes(context)) }
    LaunchedEffect(Unit) { apps = loadLaunchableApps(context) }
    val targets = apps.filter { it.packageName == "com.instagram.android" || it.packageName == "com.google.android.youtube" }
    Column(Modifier.fillMaxSize().background(DetoxPaper).padding(horizontal = 18.dp, vertical = 10.dp)) {
        DetoxHeader("Doom Scrolling", onBack)
        UsageAccessNotice()
        Text("Choose a continuous-use threshold for Instagram and YouTube. When the app stays in the foreground until the threshold, Remindo requests its existing call.",
            color = DetoxMuted, fontFamily = RemindoFonts.ComicNeue, fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = DetoxCard), shape = RoundedCornerShape(18.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Enable Doom Scrolling", color = DetoxInk, fontFamily = RemindoFonts.Sniglet, fontSize = 15.sp)
                    Text("Monitor Instagram and YouTube", color = DetoxMuted, fontFamily = RemindoFonts.ComicNeue, fontSize = 12.sp)
                }
                Switch(checked = enabled, onCheckedChange = { checked ->
                    enabled = checked
                    DigitalDetoxPreferences.setDoomEnabled(context, checked)
                    DigitalDetoxMonitorService.sync(context)
                })
            }
        }
        targets.forEach { app ->
            Card(colors = CardDefaults.cardColors(containerColor = DetoxCard), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(bitmap = remember(app.packageName) { app.icon.toBitmap(96, 96).asImageBitmap() },
                        contentDescription = app.label, modifier = Modifier.size(40.dp))
                    Text(app.label, color = DetoxInk, fontFamily = RemindoFonts.Sniglet, modifier = Modifier.padding(start = 12.dp))
                }
            }
        }
        if (targets.isEmpty()) {
            Text("Install Instagram or YouTube to configure this section.", color = DetoxMuted, fontFamily = RemindoFonts.Sniglet)
        }
        if (enabled) {
            Card(colors = CardDefaults.cardColors(containerColor = DetoxCard), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Continuous-use threshold: $minutes minutes", color = DetoxInk, fontFamily = RemindoFonts.Sniglet)
                    Slider(value = minutes.toFloat(), onValueChange = { minutes = it.toInt().coerceAtLeast(1) },
                        valueRange = 1f..60f, steps = 58,
                        onValueChangeFinished = {
                            DigitalDetoxPreferences.setDoomMinutes(context, minutes)
                            DigitalDetoxMonitorService.sync(context)
                        })
                }
            }
        }
        Text("Android Usage Access can measure continuous foreground time, but it cannot reliably count individual Reels or Shorts swipes. This setting is a time-based awareness trigger, not a reel counter.",
            color = DetoxMuted, fontFamily = RemindoFonts.ComicNeue, fontSize = 13.sp, lineHeight = 18.sp,
            modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun UsageAccessNotice() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && DigitalDetoxPreferences.hasAnyRule(context)) {
                DigitalDetoxMonitorService.sync(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val appOps = context.getSystemService(AppOpsManager::class.java)
    val granted = appOps?.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        context.packageName
    ) == AppOpsManager.MODE_ALLOWED
    if (!granted) {
        Card(
            modifier = Modifier.fillMaxWidth().clickable {
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            },
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE6B8)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Enable Usage Access in Android Settings to activate Digital Detox monitoring. Tap here to open Settings.",
                color = DetoxInk, fontFamily = RemindoFonts.Sniglet, fontSize = 13.sp,
                modifier = Modifier.padding(14.dp))
        }
    }
}

@Composable
private fun AppRuleRow(
    app: DetoxInstalledApp,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    extra: (@Composable () -> Unit)?
) {
    Card(colors = CardDefaults.cardColors(containerColor = DetoxCard), shape = RoundedCornerShape(18.dp)) {
        Column {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(bitmap = remember(app.packageName) { app.icon.toBitmap(96, 96).asImageBitmap() },
                    contentDescription = app.label, modifier = Modifier.size(42.dp))
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(app.label, color = DetoxInk, fontFamily = RemindoFonts.Sniglet, fontSize = 15.sp)
                    Text(app.packageName, color = DetoxMuted, fontSize = 10.sp)
                }
                Switch(checked = checked, onCheckedChange = onCheckedChange)
            }
            extra?.invoke()
        }
    }
}

private fun loadLaunchableApps(context: Context): List<DetoxInstalledApp> {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return context.packageManager.queryIntentActivities(intent, 0)
        .mapNotNull { resolve ->
            val info = resolve.activityInfo?.applicationInfo ?: return@mapNotNull null
            if (info.packageName == context.packageName) return@mapNotNull null
            runCatching {
                DetoxInstalledApp(
                    packageName = info.packageName,
                    label = context.packageManager.getApplicationLabel(info).toString(),
                    icon = context.packageManager.getApplicationIcon(info)
                )
            }.getOrNull()
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase() }
}

@Composable
private fun DetoxHeader(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = DetoxInk)
        }
        Text(title, modifier = Modifier.weight(1f).padding(end = 44.dp), color = DetoxInk,
            fontFamily = RemindoFonts.Fredoka, fontSize = 25.sp, fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center)
    }
}

@Composable
private fun DetoxSectionCard(icon: String, title: String, description: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().height(132.dp).detoxDimensionalShadow(21.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = DetoxCard),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, DetoxBrown),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Row(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 36.sp)
            Spacer(Modifier.size(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(title, color = DetoxInk, fontFamily = RemindoFonts.Fredoka, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(description, color = DetoxMuted, fontFamily = RemindoFonts.ComicNeue, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}

private fun Modifier.detoxDimensionalShadow(cornerRadius: androidx.compose.ui.unit.Dp): Modifier =
    drawBehind {
        val dx = 3.dp.toPx()
        val dy = 5.dp.toPx()
        drawRoundRect(color = DetoxBrown, topLeft = Offset(dx, dy), size = Size(size.width, size.height),
            cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()))
    }
