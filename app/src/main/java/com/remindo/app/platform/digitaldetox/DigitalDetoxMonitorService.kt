package com.remindo.app.platform.digitaldetox

import android.app.AppOpsManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.Process
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.pm.ServiceInfo
import android.util.Log
import com.remindo.app.R
import com.remindo.app.platform.telecom.gateway.ReminderTelecomGateway

/**
 * User-enabled, on-device foreground monitor. Usage Access is queried locally;
 * only a selected app transition or configured elapsed-time threshold can place
 * a request through Remindo's existing Telecom calling account.
 */
class DigitalDetoxMonitorService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var lastQueryTime = 0L
    private var foregroundPackage: String? = null
    private var sessionStartedAt = 0L
    private val firedThisSession = mutableSetOf<String>()

    private val poller = object : Runnable {
        override fun run() {
            pollUsage()
            handler.postDelayed(this, POLL_INTERVAL_MS)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.remindo_app_icon)
            .setContentTitle("Digital Detox is active")
            .setContentText("Monitoring only the apps and limits you selected.")
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        if (!hasUsageAccess()) {
            stopSelf()
            return START_NOT_STICKY
        }
        lastQueryTime = (System.currentTimeMillis() - 5_000L).coerceAtLeast(0L)
        handler.removeCallbacks(poller)
        handler.post(poller)
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun pollUsage() {
        if (!DigitalDetoxPreferences.hasAnyRule(this)) {
            stopSelf()
            return
        }
        val power = getSystemService(PowerManager::class.java)
        if (power?.isInteractive == false) {
            foregroundPackage = null
            sessionStartedAt = 0L
            firedThisSession.clear()
            lastQueryTime = System.currentTimeMillis()
            return
        }

        val usage = getSystemService(UsageStatsManager::class.java) ?: return
        val now = System.currentTimeMillis()
        val events = usage.queryEvents(lastQueryTime + 1L, now)
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val packageName = event.packageName ?: continue
            val isForeground = event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND ||
                (Build.VERSION.SDK_INT >= 29 && event.eventType == UsageEvents.Event.ACTIVITY_RESUMED)
            if (!isForeground || packageName == this.packageName) continue

            if (foregroundPackage != packageName) {
                foregroundPackage = packageName
                sessionStartedAt = event.timeStamp
                firedThisSession.clear()
                if (DigitalDetoxPreferences.isOpeningEnabled(this, packageName)) {
                    fireOnce("open:$packageName", packageName, "You just opened")
                }
            }
        }
        lastQueryTime = now

        val current = foregroundPackage ?: return
        val elapsedMinutes = ((now - sessionStartedAt).coerceAtLeast(0L) / 60_000L).toInt()
        val usageLimit = DigitalDetoxPreferences.usageMinutes(this, current)
        if (usageLimit > 0 && elapsedMinutes >= usageLimit) {
            fireOnce("usage:$current", current, "Your app usage limit has been reached for")
        }

        val isShortVideoApp = current == INSTAGRAM_PACKAGE || current == YOUTUBE_PACKAGE
        if (isShortVideoApp && DigitalDetoxPreferences.isDoomEnabled(this) &&
            elapsedMinutes >= DigitalDetoxPreferences.doomMinutes(this)
        ) {
            fireOnce("doom:$current", current, "You've been using")
        }
    }

    private fun fireOnce(key: String, packageName: String, prefix: String) {
        if (!firedThisSession.add(key)) return
        val appName = runCatching {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        }.getOrDefault("this app")
        val message = "$prefix $appName. Take a moment and decide whether you want to continue."
        val accepted = ReminderTelecomGateway.requestIncomingCall(
            context = this,
            title = "Digital Detox",
            callerName = "Remindo",
            spokenMessage = message
        )
        if (!accepted) Log.w(TAG, "Digital Detox call request was not accepted for $packageName")
    }

    private fun hasUsageAccess(): Boolean {
        val appOps = getSystemService(AppOpsManager::class.java) ?: return false
        return appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            packageName
        ) == AppOpsManager.MODE_ALLOWED
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Digital Detox monitoring", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    companion object {
        private const val TAG = "DigitalDetoxMonitor"
        private const val CHANNEL_ID = "digital_detox_monitor"
        private const val NOTIFICATION_ID = 7403
        private const val POLL_INTERVAL_MS = 1_000L
        private const val INSTAGRAM_PACKAGE = "com.instagram.android"
        private const val YOUTUBE_PACKAGE = "com.google.android.youtube"

        fun sync(context: Context) {
            val appContext = context.applicationContext
            val intent = Intent(appContext, DigitalDetoxMonitorService::class.java)
            if (DigitalDetoxPreferences.hasAnyRule(appContext)) {
                if (Build.VERSION.SDK_INT >= 26) appContext.startForegroundService(intent)
                else appContext.startService(intent)
            } else {
                appContext.stopService(intent)
            }
        }
    }
}
