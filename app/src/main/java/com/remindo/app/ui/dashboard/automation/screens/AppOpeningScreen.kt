package com.remindo.app.features.automation.presentation.digitaldetox

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Process
import android.provider.Settings
import android.graphics.Bitmap
import android.graphics.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.remindo.app.common.designsystem.theme.RemindoFonts

private val AppPaper = androidx.compose.ui.graphics.Color(0xFFFADFB6)
private val AppInk = androidx.compose.ui.graphics.Color(0xFF19110D)
private val AppCard = androidx.compose.ui.graphics.Color(0xFFE7E9D8)
private const val PREFS = "digital_detox_app_opening"
private const val SELECTED = "selected_packages"

private data class LaunchableApp(val packageName: String, val label: String, val icon: android.graphics.drawable.Drawable)

private fun hasUsageAccess(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    return appOps.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        context.packageName
    ) == AppOpsManager.MODE_ALLOWED
}

private fun loadLaunchableApps(context: Context): List<LaunchableApp> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        .mapNotNull { resolve ->
            val packageName = resolve.activityInfo?.packageName ?: return@mapNotNull null
            if (packageName == context.packageName) return@mapNotNull null
            runCatching {
                LaunchableApp(
                    packageName = packageName,
                    label = resolve.loadLabel(pm).toString(),
                    icon = resolve.loadIcon(pm)
                )
            }.getOrNull()
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase() }
}

private fun android.graphics.drawable.Drawable.toAppBitmap(): Bitmap {
    val width = intrinsicWidth.coerceAtLeast(1)
    val height = intrinsicHeight.coerceAtLeast(1)
    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bitmap ->
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
    }
}

@Composable
internal fun AppOpeningScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var apps by remember { mutableStateOf(emptyList<LaunchableApp>()) }
    var selected by remember { mutableStateOf(emptySet<String>()) }
    var usageGranted by remember { mutableStateOf(false) }

    fun refresh() {
        apps = loadLaunchableApps(context)
        selected = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(SELECTED, emptySet())?.toSet().orEmpty()
        usageGranted = hasUsageAccess(context)
        if (usageGranted && selected.isNotEmpty()) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, AppOpeningMonitorService::class.java)
            )
        }
    }

    LaunchedEffect(Unit) { refresh() }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(AppPaper).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = AppInk)
            }
            Text(
                "App Opening",
                modifier = Modifier.weight(1f).padding(end = 44.dp),
                color = AppInk,
                fontFamily = RemindoFonts.Fredoka,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp
            )
        }

        Text(
            "Choose the apps that should trigger a Remindo call when you open them.",
            color = AppInk,
            fontFamily = RemindoFonts.ComicNeue,
            fontSize = 15.sp
        )

        Text(
            "Installed apps",
            color = AppInk,
            fontFamily = RemindoFonts.Fredoka,
            fontSize = 18.sp
        )

        if (!usageGranted) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AppCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable {
                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Allow Usage Access", fontFamily = RemindoFonts.Fredoka, color = AppInk, fontSize = 18.sp)
                    Text("Android requires this special access so Remindo can detect when a selected app comes to the foreground. Tap here to open system settings.", fontFamily = RemindoFonts.ComicNeue, color = AppInk, fontSize = 13.sp)
                }
            }
        }

        if (apps.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No launchable apps were found.", color = AppInk, fontFamily = RemindoFonts.ComicNeue)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(apps, key = { it.packageName }) { app ->
                    Row(
                        modifier = Modifier.fillMaxWidth().background(AppCard, RoundedCornerShape(14.dp))
                            .clickable {
                                val next = if (app.packageName in selected) selected - app.packageName else selected + app.packageName
                                selected = next
                                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                                    .edit().putStringSet(SELECTED, next).apply()
                                if (next.isEmpty()) {
                                    context.stopService(Intent(context, AppOpeningMonitorService::class.java))
                                } else if (usageGranted) {
                                    ContextCompat.startForegroundService(context, Intent(context, AppOpeningMonitorService::class.java))
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            bitmap = remember(app.packageName) { app.icon.toAppBitmap().asImageBitmap() },
                            contentDescription = null,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            app.label,
                            modifier = Modifier.weight(1f).padding(start = 12.dp),
                            color = AppInk,
                            fontFamily = RemindoFonts.Sniglet,
                            fontSize = 16.sp
                        )
                        Checkbox(
                            checked = app.packageName in selected,
                            onCheckedChange = { checked ->
                                val next = if (checked) selected + app.packageName else selected - app.packageName
                                selected = next
                                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                                    .edit().putStringSet(SELECTED, next).apply()
                                if (next.isEmpty()) context.stopService(Intent(context, AppOpeningMonitorService::class.java))
                                else if (usageGranted) ContextCompat.startForegroundService(context, Intent(context, AppOpeningMonitorService::class.java))
                            }
                        )
                    }
                }
            }
        }
    }
}
