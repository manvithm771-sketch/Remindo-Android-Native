package com.pixel.callreminderprototype

import android.content.Context
import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabaseProvider
import java.io.File

/** Isolates each instrumentation test from previously persisted app data. */
internal object InstrumentedTestData {
    fun clear(context: Context) {
        RemindoDatabaseProvider.resetForTests()
        context.deleteDatabase("remindo-local.db")
        listOf(
            "pixel_call_reminders",
            "pixel_daily_automations",
            "pixel_call_todos",
            "call_reminder_user_account",
            "call_reminder_weather"
        ).forEach { context.deleteSharedPreferences(it) }

        File(context.filesDir, "remindo-data").deleteRecursively()
    }
}
