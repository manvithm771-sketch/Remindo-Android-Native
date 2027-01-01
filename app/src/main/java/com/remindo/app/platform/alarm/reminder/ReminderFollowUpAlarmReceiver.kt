package com.remindo.app.platform.alarm.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.remindo.app.app.alarm.ReminderAlarmEventService
import com.remindo.app.platform.notification.ReminderNotification
import com.remindo.app.platform.telecom.gateway.ReminderTelecomGateway

/** Delivers a selected five-minute follow-up only while the original occurrence is unacknowledged. */
class ReminderFollowUpAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra("id") ?: return
        val occurrenceTime = intent.getLongExtra("occurrenceTimeMillis", 0L)
        if (occurrenceTime <= 0L) return

        try {
            if (ReminderAlarmEventService.isOccurrenceCompleted(context, id, occurrenceTime)) {
                Log.i("ReminderFollowUp", "Skipping acknowledged reminder follow-up id=$id")
                return
            }

            val title = intent.getStringExtra("title") ?: "Reminder"
            val description = intent.getStringExtra("description").orEmpty().trim()
            val reminderText = description.ifBlank { title }
            val offset = intent.getIntExtra("offsetMinutes", 0)
            ReminderNotification.show(
                context,
                "If you missed the reminder",
                reminderText,
                "reminder-follow-up:$id:$occurrenceTime:$offset"
            )
            ReminderTelecomGateway.requestIncomingCall(
                context = context,
                title = title,
                spokenMessage = "$reminderText. This is your reminder again.",
                reminderId = id,
                occurrenceTimeMillis = occurrenceTime,
                speechLanguage = intent.getStringExtra("language") ?: "hi"
            )
        } catch (error: Exception) {
            Log.e("ReminderFollowUp", "Could not deliver reminder follow-up id=$id", error)
        }
    }
}
