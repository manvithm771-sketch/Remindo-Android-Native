package com.pixel.callreminderprototype.platform.alarm

import android.content.Context
import com.remindo.app.domain.reminder.model.ReminderItem
import com.remindo.app.domain.reminder.scheduling.ReminderAlarmController

/** Android adapter that translates the reminder feature contract to AlarmManager operations. */
class AndroidReminderAlarmController(context: Context) : ReminderAlarmController {
    private val appContext = context.applicationContext
    override fun schedule(item: ReminderItem) = ReminderAlarmScheduler.schedule(appContext, item)
    override fun cancel(id: String) = ReminderAlarmScheduler.cancel(appContext, id)
}
