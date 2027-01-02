package com.remindo.app.features.conversation.domain

import com.remindo.app.domain.reminder.model.ReminderItem
import com.remindo.app.domain.reminder.repository.ReminderRepository
import java.util.Calendar
import java.util.Locale
import java.util.UUID

/** Small deterministic command layer. It never sends speech or reminder text to a server. */
class RemindoConversationEngine(private val reminders: ReminderRepository) {
    suspend fun respond(rawText: String): String {
        val text = rawText.trim()
        if (text.isBlank()) return "I didn't catch that. Please try again."
        val normalized = text.lowercase(Locale.ROOT)

        if (normalized.matches(Regex(".*\\b(what reminders|show reminders|my reminders|reminders today|list reminders)\\b.*"))) {
            val active = reminders.getAll().filter { it.enabled }.sortedBy { it.timeMillis }
            if (active.isEmpty()) return "You have no active reminders."
            return "You have ${active.size} active reminders. " +
                active.take(5).joinToString(". ") { "${it.title}, ${formatTime(it.timeMillis)}" } +
                if (active.size > 5) ". And ${active.size - 5} more." else "."
        }

        if (normalized.matches(Regex(".*\\b(i drank water|i just drank water|i have drunk water|i drink water|water done)\\b.*"))) {
            return "Great. I've understood that you've had water."
        }

        if (normalized.matches(Regex(".*\\b(cancel|delete|remove)\\b.*\\b(last|latest|most recent)\\b.*reminder.*")) ||
            normalized.matches(Regex(".*\\b(cancel|delete|remove)\\b.*\\breminder\\b.*"))) {
            val active = reminders.getAll().filter { it.enabled }.sortedByDescending { it.timeMillis }
            val target = active.firstOrNull() ?: return "There isn't an active reminder to cancel."
            reminders.delete(target.id)
            return "I've cancelled the reminder: ${target.title}."
        }

        val duration = Regex("\\b(\\d{1,3})\\s*(minutes?|mins?|hours?|hrs?)\\b").find(normalized)
        val isReminderRequest = normalized.contains("remind") || normalized.contains("reminder") ||
            normalized.contains("don't let me forget") || normalized.contains("dont let me forget")
        if (isReminderRequest && duration != null) {
            val amount = duration.groupValues[1].toLongOrNull()
                ?: return "I couldn't understand that time. Please say it again."
            val unit = duration.groupValues[2]
            val millis = amount * if (unit.startsWith("hour") || unit.startsWith("hr")) 3_600_000L else 60_000L
            if (amount !in 1..1000 || millis > 30L * 24 * 60 * 60 * 1000) {
                return "Please choose a reminder time within the next 30 days."
            }
            val title = extractReminderTitle(text, duration.range)
            val whenMillis = System.currentTimeMillis() + millis
            val item = ReminderItem(
                id = UUID.randomUUID().toString(),
                title = title,
                timeMillis = whenMillis,
                language = "en",
                repeat = "None",
                enabled = true,
                description = "Created by Remindo voice assistant",
                startAt = whenMillis
            )
            reminders.save(item)
            return "Okay. I'll remind you to $title in ${amount} ${unit}."
        }

        if (normalized.startsWith("hello") || normalized.startsWith("hi ") || normalized == "hi") {
            return "Hello. I can create reminders, list your reminders, and cancel a reminder. What would you like?"
        }
        return "I can help with reminders. Try saying, remind me to drink water in 20 minutes."
    }

    private fun extractReminderTitle(text: String, durationRange: IntRange): String {
        var title = text.substring(0, durationRange.first).trim()
        title = title.replace(Regex("(?i)^(remindo[, ]*|please[, ]*)"), "")
        title = title.replace(Regex("(?i)^(remind me to|remind me|set a reminder to|set reminder to|set a reminder for|reminder for|don't let me forget to|dont let me forget to)\\s*"), "")
        title = title.replace(Regex("(?i)\\\\s+(in|after)$"), "").trim().trimEnd('.', ',', '!', '?')
        return title.ifBlank { "complete your task" }.replaceFirstChar { it.lowercase() }
    }

    private fun formatTime(millis: Long): String =
        java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(java.util.Date(millis))
}
