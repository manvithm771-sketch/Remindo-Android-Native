package com.remindo.app.platform.lifecycle

import android.content.Context
import android.util.Log
import com.remindo.app.app.alarm.AlarmReconciliationService
import com.remindo.app.platform.identity.InstallIdentity
import com.remindo.app.platform.notification.ReminderNotification
import com.remindo.app.platform.tts.ReminderTtsPreloader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Coordinates platform initialization and host-resume behavior.
 *
 * Startup work is isolated: optional platform setup must not terminate the
 * launcher Activity. Alarm reconciliation runs off the main thread so a
 * storage or alarm-manager failure cannot crash the first-run navigation.
 */
object RemindoHostLifecycle {
    private const val TAG = "RemindoHostLifecycle"
    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val reconciliationRunning = AtomicBoolean(false)

    fun initialize(context: Context) {
        val appContext = context.applicationContext

        runStartupStep("installation identity") {
            InstallIdentity.initialize(appContext)
        }
        runStartupStep("TTS preload") {
            ReminderTtsPreloader.prepare(appContext)
        }
        runStartupStep("notification channel") {
            ReminderNotification.createChannel(appContext)
        }
    }

    fun onHostResumed(context: Context) {
        val appContext = context.applicationContext
        if (!reconciliationRunning.compareAndSet(false, true)) {
            Log.d(TAG, "Alarm reconciliation already running; skipping duplicate resume request")
            return
        }

        backgroundScope.launch {
            try {
                AlarmReconciliationService.reconcileAll(appContext)
                Log.i(TAG, "Alarm reconciliation completed")
            } catch (error: Exception) {
                Log.e(TAG, "Alarm reconciliation failed; keeping the app available", error)
            } finally {
                reconciliationRunning.set(false)
            }
        }
    }

    private inline fun runStartupStep(name: String, action: () -> Unit) {
        try {
            action()
        } catch (error: Exception) {
            Log.e(TAG, "Startup step failed: $name; continuing app startup", error)
        }
    }
}
