package com.remindo.app.platform.notification

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.NotificationCompat

internal object NotificationManager {
    fun show(context: Context, id: Int, notification: android.app.Notification) {
        runCatching {
            NotificationManagerCompat.from(context.applicationContext).notify(id, notification)
        }
    }
}