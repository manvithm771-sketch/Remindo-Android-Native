package com.pixel.callreminderprototype.platform.alarm

import android.content.Context
import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.domain.automation.scheduling.AutomationAlarmController

/** Android adapter that translates the automation feature contract to AlarmManager operations. */
class AndroidAutomationAlarmController(context: Context) : AutomationAlarmController {
    private val appContext = context.applicationContext
    override fun schedule(item: AutomationItem) = AutomationAlarmScheduler.schedule(appContext, item)
    override fun cancel(id: String) = AutomationAlarmScheduler.cancel(appContext, id)
}
