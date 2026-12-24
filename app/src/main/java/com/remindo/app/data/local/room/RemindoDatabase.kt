package com.remindo.app.core.data.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class RemindoRoomConverters {
    @TypeConverter
    fun encodeIntList(values: List<Int>): String = values.joinToString(",")

    @TypeConverter
    fun decodeIntList(value: String): List<Int> =
        value.split(",").mapNotNull { it.toIntOrNull() }
}

@Database(
    entities = [
        ReminderEntity::class,
        AutomationEntity::class,
        TodoEntity::class,
        UserProfileEntity::class,
        WeatherSettingsEntity::class,
        StorageMetadataEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(RemindoRoomConverters::class)
abstract class RemindoDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
    abstract fun automationDao(): AutomationDao
    abstract fun todoDao(): TodoDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun weatherSettingsDao(): WeatherSettingsDao
}

object RemindoDatabaseProvider {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE reminders ADD COLUMN followUpMinutes TEXT NOT NULL DEFAULT ''")
        }
    }

    @Volatile
    private var instance: RemindoDatabase? = null

    fun get(context: Context): RemindoDatabase =
        instance ?: synchronized(this) {
            instance ?: build(context.applicationContext).also { instance = it }
        }

    @Synchronized
    fun resetForTests() {
        instance?.close()
        instance = null
    }

    private fun build(context: Context): RemindoDatabase {
        val importer = LegacyStorageImporter(context)
        return Room.databaseBuilder(
            context,
            RemindoDatabase::class.java,
            "remindo-local.db"
        )
            .addMigrations(MIGRATION_1_2)
            .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
            .addCallback(object : RoomDatabase.Callback() {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    importer.importIfNeeded(db)
                }
            })
            .build()
    }
}
