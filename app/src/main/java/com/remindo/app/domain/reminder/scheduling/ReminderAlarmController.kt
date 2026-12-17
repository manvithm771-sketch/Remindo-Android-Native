package com.remindo.app.domain.reminder.scheduling

import com.remindo.app.domain.reminder.model.ReminderItem

/** Feature-facing contract for scheduling a reminder with the host platform. */
interface ReminderAlarmController {
    fun schedule(item: ReminderItem)
    fun cancel(id: String)
}
