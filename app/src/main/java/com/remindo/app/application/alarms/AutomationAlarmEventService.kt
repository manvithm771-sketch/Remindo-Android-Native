package com.remindo.app.application.alarms

import android.content.Context
import com.remindo.app.application.di.RemindoAppContainer
import com.remindo.app.features.automation.domain.model.AutomationItem
import com.remindo.app.features.automation.domain.model.AutomationType
import kotlinx.coroutines.runBlocking

/** Application orchestration for automation alarm events. */
object AutomationAlarmEventService {
    const val TYPE_REMINDER = AutomationType.REMINDER
    const val TYPE_WEATHER = AutomationType.WEATHER

    private fun repository(context: Context) =
        RemindoAppContainer(context.applicationContext).automationRepository

    fun restoreAlarms(context: Context) {
        runBlocking { repository(context).reconcileAlarms() }
    }

    fun findById(context: Context, id: String): AutomationItem? =
        runBlocking { repository(context).getAll().firstOrNull { it.id == id } }
}
