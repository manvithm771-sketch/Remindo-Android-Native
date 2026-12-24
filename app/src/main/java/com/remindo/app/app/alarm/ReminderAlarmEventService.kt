package com.remindo.app.app.alarm

import android.content.Context
import com.remindo.app.di.RemindoAppContainer
import kotlinx.coroutines.runBlocking

/**
 * Application orchestration for reminder alarm events.
 * Persistence and alarm lifecycle details remain behind ReminderRepository.
 */
object ReminderAlarmEventService {
    private fun repository(context: Context) =
        RemindoAppContainer(context.applicationContext).reminderRepository

    fun restoreAlarms(context: Context) {
        runBlocking { repository(context).reconcileAlarms() }
    }

    fun hideOneTimeReminderFromHome(context: Context, reminderId: String) {
        runBlocking { repository(context).hideOneTimeReminderFromHome(reminderId) }
    }

    fun rescheduleRecurringReminder(context: Context, reminderId: String) {
        runBlocking { repository(context).rescheduleRecurringReminder(reminderId) }
    }

    fun isOccurrenceCompleted(context: Context, reminderId: String, occurrenceTimeMillis: Long): Boolean =
        runBlocking {
            repository(context).getAll().firstOrNull { it.id == reminderId }
                ?.completedOccurrenceAt?.let { it >= occurrenceTimeMillis } ?: false
        }

    fun markOccurrenceCompleted(context: Context, reminderId: String, occurrenceTimeMillis: Long) {
        runBlocking {
            repository(context).markOccurrenceCompleted(reminderId, occurrenceTimeMillis)
        }
    }
}
