package com.remindo.app.domain.reminder.model

/** Native reminder record persisted by the reminders local data source. */
data class ReminderItem(
    val id: String,
    val title: String,
    val timeMillis: Long,
    val language: String,
    val repeat: String,
    val enabled: Boolean = true,
    val description: String = "",
    val completedOccurrenceAt: Long? = null,
    val hiddenFromHome: Boolean = false,
    val startAt: Long? = null,
    /** Follow-up offsets in minutes after the main reminder (only 5-minute steps, max 30). */
    val followUpMinutes: List<Int> = emptyList()
)
