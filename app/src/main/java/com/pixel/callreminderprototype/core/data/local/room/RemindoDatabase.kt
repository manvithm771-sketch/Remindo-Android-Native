package com.pixel.callreminderprototype.core.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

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
        WeatherSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(RemindoRoomConverters::class)
abstract class RemindoDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
    abstract fun automationDao(): AutomationDao
    abstract fun todoDao(): TodoDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun weatherSettingsDao(): WeatherSettingsDao
}
