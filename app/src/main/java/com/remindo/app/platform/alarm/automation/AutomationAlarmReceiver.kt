package com.remindo.app.platform.alarm.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.remindo.app.app.alarm.AutomationAlarmEventService
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.domain.automation.policy.AutomationSpeechMessageFactory
import com.remindo.app.platform.notification.ReminderNotification
import com.remindo.app.platform.telecom.gateway.ReminderTelecomGateway

/** Delivers daily automations while delegating persistence coordination to application services. */
class AutomationAlarmReceiver : BroadcastReceiver() {
    companion object {
        const val EXTRA_ID = "automation_id"
        private const val TAG = "DailyAutomation"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                AutomationAlarmEventService.restoreAlarms(context)
                return
            }
        }

        val id = intent.getStringExtra(EXTRA_ID) ?: return
        val item = AutomationAlarmEventService.findById(context, id) ?: return
        if (!item.enabled) return
        AutomationAlarmScheduler.schedule(context, item)

        when (item.type) {
            AutomationAlarmEventService.TYPE_REMINDER -> deliverReminder(context, item)
            AutomationAlarmEventService.TYPE_WEATHER -> {
                val pendingResult = goAsync()
                WeatherAlarmReceiver.fetchAndCall(context, item.city, item.language, pendingResult)
            }
            else -> Log.w(TAG, "Unknown automation type: ${item.type}")
        }
    }

    private fun deliverReminder(context: Context, item: AutomationItem) {
        val spoken = AutomationSpeechMessageFactory.build(item)
        try {
            val callerName = when (item.category.lowercase()) {
                "tablets" -> "Tablet"
                "hydration" -> "Water"
                else -> item.title.trim().ifBlank { "Reminder" }
            }
            if (item.category.equals("hydration", ignoreCase = true)) {
                ReminderNotification.showHydration(context, item.title, spoken, "automation:${item.id}")
            } else {
                ReminderNotification.show(context, item.title, spoken, "automation:${item.id}")
            }
            check(ReminderTelecomGateway.requestIncomingCall(
                context = context,
                title = item.title,
                callerName = callerName,
                speechLanguage = item.language,
                spokenMessage = spoken
            )) { "Android Telecom did not accept the automation call request" }
            Log.i(TAG, "Daily reminder call requested: ${item.title}")
        } catch (error: Exception) {
            Log.e(TAG, "Could not request daily reminder call", error)
        }
    }
}
