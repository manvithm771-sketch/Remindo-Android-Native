package com.remindo.app.platform.notification

import android.app.NotificationChannel
import android.app.NotificationManager as AndroidNotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import com.remindo.app.R

internal object NotificationChannelManager {
    fun createChannel(context: Context) {
        create(context, NotificationConstants.REMINDER_CHANNEL_ID, NotificationConstants.REMINDER_CHANNEL_NAME, null)
    }

    fun createHydrationChannel(context: Context) {
        val soundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.hydration_notification_sound}")
        create(
            context,
            NotificationConstants.HYDRATION_CHANNEL_ID,
            NotificationConstants.HYDRATION_CHANNEL_NAME,
            soundUri
        )
    }

    private fun create(context: Context, id: String, name: String, soundUri: Uri?) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(AndroidNotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            id,
            name,
            AndroidNotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = if (soundUri == null) {
                "Scheduled Remindo reminders and daily automations"
            } else {
                "Dedicated sound for hydration reminders"
            }
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            if (soundUri != null) {
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                setSound(soundUri, audioAttributes)
            }
        }
        manager.createNotificationChannel(channel)
    }
}