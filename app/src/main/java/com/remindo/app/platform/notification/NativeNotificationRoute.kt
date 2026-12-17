package com.remindo.app.platform.notification

import android.content.Intent
import com.remindo.app.core.navigation.RemindoDestination

/**
 * Validated native destination contract carried by reminder notification taps.
 * Only the existing Reminders root is currently exposed as a notification route.
 */
internal object NativeNotificationRoute {
    const val EXTRA_DESTINATION = "com.pixel.callreminderprototype.extra.NATIVE_DESTINATION"

    fun destinationFrom(intent: Intent?): String? =
        when (intent?.getStringExtra(EXTRA_DESTINATION)) {
            RemindoDestination.Reminders.route -> RemindoDestination.Reminders.route
            else -> null
        }
}
