package com.remindo.app.platform.alarm.reminder

import com.remindo.app.domain.reminder.model.ReminderItem
import com.remindo.app.domain.reminder.policy.ReminderOccurrencePolicy

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/**
 * Owns Android AlarmManager/PendingIntent operations for normal reminders.
 * Reminder data and repeat policy remain owned by the reminders feature.
 */
object ReminderAlarmScheduler {
    fun schedule(context: Context, item: ReminderItem) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        val occurrenceTimeMillis = ReminderOccurrencePolicy.nextOccurrence(
            timeMillis = item.timeMillis,
            repeat = item.repeat,
            completedOccurrenceAt = item.completedOccurrenceAt,
            nowMillis = now
        )
        if (occurrenceTimeMillis == null) {
            cancel(context, item.id)
            return
        }
        cancelFollowUps(context, item.id)
        val calendar = Calendar.getInstance().apply { timeInMillis = occurrenceTimeMillis }
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = "com.pixel.callreminderprototype.REMINDER_${item.id}"
            putExtra("id", item.id)
            putExtra("title", item.title)
            putExtra("language", item.language)
            putExtra("repeat", item.repeat)
            putExtra("description", item.description)
            putExtra("occurrenceTimeMillis", occurrenceTimeMillis)
        }
        val pending = PendingIntent.getBroadcast(
            context, item.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
                alarm.canScheduleExactAlarms()
            ) {
                alarm.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    occurrenceTimeMillis,
                    pending
                )
            } else {
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, occurrenceTimeMillis, pending)
                android.util.Log.w("ReminderStore", "Exact alarm access unavailable; scheduled an inexact fallback")
            }
            scheduleFollowUps(context, item, occurrenceTimeMillis)
            android.util.Log.i("ReminderStore", "Scheduled reminder id=${item.id} at ${calendar.time}")
        } catch (error: SecurityException) {
            android.util.Log.e("ReminderStore", "Alarm scheduling failed for ${item.id}", error)
        }
    }

    private fun scheduleFollowUps(context: Context, item: ReminderItem, occurrenceTimeMillis: Long) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        item.followUpMinutes.filter { it in 5..30 && it % 5 == 0 }.distinct().forEach { offset ->
            val followUpAt = occurrenceTimeMillis + offset * 60_000L
            val intent = Intent(context, ReminderFollowUpAlarmReceiver::class.java).apply {
                action = "com.remindo.app.FOLLOW_UP_${item.id}_$offset"
                putExtra("id", item.id)
                putExtra("title", item.title)
                putExtra("description", item.description)
                putExtra("language", item.language)
                putExtra("occurrenceTimeMillis", occurrenceTimeMillis)
                putExtra("offsetMinutes", offset)
            }
            val pending = PendingIntent.getBroadcast(
                context, 31 * item.id.hashCode() + offset, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S && alarm.canScheduleExactAlarms()) {
                    alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, followUpAt, pending)
                } else {
                    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, followUpAt, pending)
                }
            } catch (error: SecurityException) {
                android.util.Log.e("ReminderStore", "Could not schedule follow-up for ${item.id}", error)
            }
        }
    }

    private fun cancelFollowUps(context: Context, id: String) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        (1..6).forEach { step ->
            val offset = step * 5
            val intent = Intent(context, ReminderFollowUpAlarmReceiver::class.java)
                .setAction("com.remindo.app.FOLLOW_UP_${id}_$offset")
            val pending = PendingIntent.getBroadcast(
                context, 31 * id.hashCode() + offset, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarm.cancel(pending)
            pending.cancel()
        }
    }

    fun cancel(context: Context, id: String) {
        cancelFollowUps(context, id)
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
            .setAction("com.pixel.callreminderprototype.REMINDER_$id")
        val pending = PendingIntent.getBroadcast(
            context, id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java)?.cancel(pending)
        pending.cancel()
    }
}
