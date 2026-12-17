package com.pixel.callreminderprototype.core.data.local.room

import android.content.ContentValues
import android.content.Context
import android.util.AtomicFile
import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pixel.callreminderprototype.core.data.local.DurableJsonStore
import com.pixel.callreminderprototype.features.automation.data.mapper.AutomationJsonCodec
import com.pixel.callreminderprototype.features.profile.data.local.ProfileLocalDataSource
import com.pixel.callreminderprototype.features.profile.data.mapper.ProfileJsonCodec
import com.pixel.callreminderprototype.features.reminders.data.mapper.ReminderJsonCodec
import com.pixel.callreminderprototype.features.todo.data.mapper.TodoJsonCodec
import com.pixel.callreminderprototype.features.weather.data.local.WeatherSettingsLocalDataSource
import java.io.File

/**
 * Imports the previous JSON/SharedPreferences stores exactly once.
 *
 * All inserts and the completion marker share one SQLite transaction. Legacy
 * files and preferences are removed only after SQLite confirms the transaction
 * committed, so an interrupted import can be safely retried.
 */
internal class LegacyStorageImporter(private val context: Context) {
    fun importIfNeeded(database: SupportSQLiteDatabase) {
        val marker = database.query(
            "SELECT value FROM storage_metadata WHERE key = ?",
            arrayOf(MARKER_KEY)
        ).use { cursor -> cursor.moveToFirst() && cursor.getString(0) == COMPLETE }
        if (marker) return

        database.beginTransaction()
        try {
            importReminders(database)
            importAutomations(database)
            importTodos(database)
            importProfile(database)
            importWeatherSettings(database)

            database.insert(
                "storage_metadata",
                android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE,
                ContentValues().apply {
                    put("key", MARKER_KEY)
                    put("value", COMPLETE)
                }
            )
            database.setTransactionSuccessful()
        } catch (error: Exception) {
            Log.e(TAG, "Legacy storage import failed; source data was retained for retry", error)
            return
        } finally {
            database.endTransaction()
        }

        removeLegacyStores()
    }

    private fun importReminders(database: SupportSQLiteDatabase) {
        val raw = DurableJsonStore.readWithLegacyPreferences(
            context, "reminders", "pixel_call_reminders", "items"
        )
        ReminderJsonCodec.decodeArrayStrict(raw).forEach { item ->
            database.insert("reminders", android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
                put("id", item.id); put("title", item.title); put("timeMillis", item.timeMillis)
                put("language", item.language); put("repeat", item.repeat); put("enabled", item.enabled)
                put("description", item.description); put("completedOccurrenceAt", item.completedOccurrenceAt)
                put("hiddenFromHome", item.hiddenFromHome); put("startAt", item.startAt)
            })
        }
    }

    private fun importAutomations(database: SupportSQLiteDatabase) {
        val raw = DurableJsonStore.readWithLegacyPreferences(
            context, "automations", "pixel_daily_automations", "items"
        )
        AutomationJsonCodec.decodeArrayStrict(raw).forEach { item ->
            database.insert("automations", android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
                put("id", item.id); put("type", item.type); put("title", item.title); put("city", item.city)
                put("hour", item.hour); put("minute", item.minute); put("language", item.language)
                put("enabled", item.enabled); put("category", item.category); put("subtitle", item.subtitle)
                put("mealTiming", item.mealTiming); put("days", item.days.joinToString(","))
                put("startAt", item.startAt)
            })
        }
    }

    private fun importTodos(database: SupportSQLiteDatabase) {
        val raw = DurableJsonStore.readWithLegacyPreferences(
            context, "todos", "pixel_call_todos", "items"
        )
        TodoJsonCodec.decodeArrayStrict(raw).forEach { item ->
            database.insert("todos", android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
                put("id", item.id); put("title", item.title); put("completed", item.completed)
                put("createdAt", item.createdAt); put("dueAt", item.dueAt); put("missed", item.missed)
            })
        }
    }

    private fun importProfile(database: SupportSQLiteDatabase) {
        val source = ProfileLocalDataSource(context)
        source.migrateLegacyPreferencesIfNeeded()
        val profile = ProfileJsonCodec.decode(source.readProfileDocument()) ?: return
        database.insert("user_profile", android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
            put("id", 1); put("name", profile.name); put("phoneNumber", profile.phoneNumber)
            put("email", profile.email); put("city", profile.city); put("createdAt", profile.createdAt)
        })
    }

    private fun importWeatherSettings(database: SupportSQLiteDatabase) {
        val settings = WeatherSettingsLocalDataSource.read(context)
        database.insert("weather_settings", android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE, ContentValues().apply {
            put("id", 1); put("city", settings.city); put("language", settings.language)
            put("enabled", settings.enabled)
        })
    }

    private fun removeLegacyStores() {
        val directory = File(context.filesDir, "remindo-data")
        listOf("reminders", "automations", "todos", "user-account").forEach { name ->
            AtomicFile(File(directory, "$name.json")).delete()
        }
        listOf(
            "pixel_call_reminders",
            "pixel_daily_automations",
            "pixel_call_todos",
            "call_reminder_user_account",
            "call_reminder_weather"
        ).forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
        }
        Log.i(TAG, "Legacy local storage imported and retired")
    }

    private companion object {
        const val TAG = "RemindoStorage"
        const val MARKER_KEY = "legacy_json_import_v1"
        const val COMPLETE = "complete"
    }
}
