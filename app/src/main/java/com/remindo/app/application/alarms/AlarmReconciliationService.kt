package com.remindo.app.application.alarms

import android.content.Context
import com.remindo.app.application.di.RemindoAppContainer
import kotlinx.coroutines.runBlocking

/**
 * Cross-feature alarm restoration workflow owned by the application layer.
 * Feature repositories own their persistence and scheduling reconciliation.
 */
object AlarmReconciliationService {
    fun reconcileAll(context: Context) {
        val container = RemindoAppContainer(context.applicationContext)
        runBlocking {
            container.reminderRepository.reconcileAlarms()
            container.automationRepository.reconcileAlarms()
            container.weatherRepository.reconcileScheduledAlarm()
        }
    }
}
