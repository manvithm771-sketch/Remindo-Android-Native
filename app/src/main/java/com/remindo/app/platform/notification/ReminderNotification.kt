package com.remindo.app.platform.notification

import android.content.Context
import androidx.core.app.NotificationCompat
import com.remindo.app.R

internal object ReminderNotification {
    fun createChannel(context: Context) {
        NotificationChannelManager.createChannel(context)
    }

    fun show(context: Context, title: String, message: String, stableKey: String) {
        showOnChannel(
            context,
            title,
            message,
            stableKey,
            NotificationConstants.REMINDER_CHANNEL_ID
        )
    }

    fun showHydration(context: Context, title: String, message: String, stableKey: String) {
        NotificationChannelManager.createHydrationChannel(context)
        showOnChannel(
            context,
            title,
            message,
            stableKey,
            NotificationConstants.HYDRATION_CHANNEL_ID
        )
    }

    private fun showOnChannel(
        context: Context,
        title: String,
        message: String,
        stableKey: String,
        channelId: String
    ) {
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.remindo_app_icon)
            .setContentTitle(title.ifBlank { "Remindo reminder" })
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        val id = NotificationConstants.REMINDER_NOTIFICATION_ID_BASE +
            (stableKey.hashCode() and 0x3FFF)
        NotificationManager.show(context, id, notification)
    }
}