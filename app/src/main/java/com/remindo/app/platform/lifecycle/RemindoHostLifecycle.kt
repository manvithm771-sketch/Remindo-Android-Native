package com.remindo.app.platform.lifecycle

import android.content.Context
import com.remindo.app.app.alarm.AlarmReconciliationService
import com.remindo.app.platform.identity.InstallIdentity
import com.remindo.app.platform.notification.ReminderNotification
import com.remindo.app.platform.tts.ReminderTtsPreloader

/** Coordinates platform initialization and host-resume behavior. */
object RemindoHostLifecycle {
    fun initialize(context: Context) {
        val appContext = context.applicationContext
        InstallIdentity.initialize(appContext)
        ReminderTtsPreloader.prepare(appContext)
        ReminderNotification.createChannel(appContext)
    }

    fun onHostResumed(context: Context) {
        AlarmReconciliationService.reconcileAll(context.applicationContext)
    }
}
