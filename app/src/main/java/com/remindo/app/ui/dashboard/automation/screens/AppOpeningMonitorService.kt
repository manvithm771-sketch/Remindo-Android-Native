package com.remindo.app.features.automation.presentation.digitaldetox

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.remindo.app.platform.telecom.gateway.ReminderTelecomGateway

internal class AppOpeningMonitorService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var lastQueryTime = 0L
    private var lastForegroundPackage: String? = null
    private val poll = object : Runnable {
        override fun run() {
            scanForegroundEvents()
            handler.postDelayed(this, POLL_INTERVAL_MS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        lastQueryTime = System.currentTimeMillis() - 5_000L
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val selected = selectedPackages()
        if (selected.isEmpty()) {
            stopSelf()
            return START_NOT_STICKY
        }
        handler.removeCallbacks(poll)
        handler.post(poll)
        return START_STICKY
    }

    private fun scanForegroundEvents() {
        val now = System.currentTimeMillis()
        val usage = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val events = usage.queryEvents(lastQueryTime, now)
        lastQueryTime = now
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val isForeground = if (Build.VERSION.SDK_INT >= 29) {
                event.eventType == UsageEvents.Event.ACTIVITY_RESUMED
            } else {
                @Suppress("DEPRECATION")
                event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
            }
            if (!isForeground) continue
            val packageName = event.packageName ?: continue
            if (packageName == lastForegroundPackage) continue
            lastForegroundPackage = packageName
            if (packageName !in selectedPackages() || packageName == packageNameOfSelf()) continue
            val appName = runCatching {
                packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
            }.getOrDefault("the selected app")
            ReminderTelecomGateway.requestIncomingCall(
                context = this,
                title = "App Opening Reminder",
                callerName = "Remindo",
                spokenMessage = "You opened $appName. Take a moment and use it mindfully.",
                speechLanguage = "en"
            )
        }
    }

    private fun selectedPackages(): Set<String> =
        getSharedPreferences("digital_detox_app_opening", Context.MODE_PRIVATE)
            .getStringSet("selected_packages", emptySet())?.toSet().orEmpty()

    private fun packageNameOfSelf() = applicationContext.packageName

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "App Opening Monitoring", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun buildNotification(): Notification =
        if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("App Opening Reminder is active")
                .setContentText("Remindo is checking only the apps you selected.")
                .setOngoing(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("App Opening Reminder is active")
                .setContentText("Remindo is checking only the apps you selected.")
                .setOngoing(true)
                .build()
        }

    override fun onDestroy() {
        handler.removeCallbacks(poll)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "app_opening_monitor"
        private const val NOTIFICATION_ID = 7412
        private const val POLL_INTERVAL_MS = 1_500L
    }
}
