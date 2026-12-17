package com.remindo.app.platform.notification

import android.app.NotificationChannel
import android.app.NotificationManager as AndroidNotificationManager
import android.content.Context
import android.os.Build

internal object NotificationChannelManager {
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(AndroidNotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            NotificationConstants.REMINDER_CHANNEL_ID,
            NotificationConstants.REMINDER_CHANNEL_NAME,
            AndroidNotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Scheduled Remindo reminders and daily automations"
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }
}