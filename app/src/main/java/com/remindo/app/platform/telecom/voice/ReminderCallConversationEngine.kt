package com.remindo.app.platform.telecom.voice

import com.remindo.app.domain.reminder.model.ReminderItem
import com.remindo.app.domain.reminder.repository.ReminderRepository
import java.util.Locale
import java.util.UUID

/** Local, rule-based conversation for the existing Remindo reminder call. No cloud AI is used. */
internal class ReminderCallConversationEngine(
    private val reminders: ReminderRepository,
    private val currentReminderId: String,
    private val currentReminderTitle: String,
    private val languageCode: String
) {
    data class Reply(val message: String, val keepCallOpen: Boolean = true)

    private var awaitingSnoozeDuration = false
    private var awaitingNewReminderTitle = false
    private var awaitingNewReminderTime = false
    private var pendingReminderTitle = ""

    suspend fun respond(spokenText: String): Reply {
        val spoken = spokenText.trim()
        val text = spoken.lowercase(Locale.ROOT)
        if (text.isBlank()) return Reply("I didn't hear a command. Please say that again.")

        if (Regex("\\b(bye|goodbye|hang up|end the call|that's all|that is all|stop the call)\\b").containsMatchIn(text)) {
            return Reply("Okay. Take care. I'll remind you when you need me.", keepCallOpen = false)
        }

        if (Regex("\\b(repeat|say that again|what did you say)\\b").containsMatchIn(text)) {
            return Reply("Your reminder is: $currentReminderTitle. You can say done, remind me later, or ask me to create another reminder.")
        }

        if (Regex("\\b(what reminders|show reminders|list reminders|my reminders|reminders today)\\b").containsMatchIn(text)) {
            val active = reminders.getAll().filter { it.enabled }.sortedBy { it.timeMillis }
            if (active.isEmpty()) return Reply("You don't have any active reminders.")
            val summary = active.take(5).joinToString(". ") { item ->
                "${item.title}, ${java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(java.util.Date(item.timeMillis))}"
            }
            val suffix = if (active.size > 5) ". And ${active.size - 5} more." else "."
            return Reply("Here are your active reminders. $summary$suffix")
        }

        if (Regex("\\b(cancel|disable|stop)\\b.*\\b(this|current|today's|todays)\\b.*\\b(reminder|one)\\b").containsMatchIn(text) ||
            text == "cancel this reminder" || text == "cancel the reminder"
        ) {
            if (currentReminderId.isBlank()) return Reply("I can't identify which reminder to cancel.")
            reminders.setEnabled(currentReminderId, false)
            return Reply("I've turned off this reminder, including its future repeats. Would you like anything else?")
        }

        val durationMatch = DURATION.find(text)
        if (Regex("\\b(not now|later|remind me later|snooze|give me more time)\\b").containsMatchIn(text) &&
            durationMatch == null
        ) {
            awaitingSnoozeDuration = true
            return Reply("Of course. How many minutes should I wait before reminding you again?")
        }
        if (durationMatch != null && text.contains("snooze")) awaitingSnoozeDuration = true
        if (awaitingNewReminderTitle && durationMatch == null) {
            pendingReminderTitle = spoken.trim().trim('.', ',', '!', '?')
            awaitingNewReminderTitle = false
            awaitingNewReminderTime = true
            return Reply("Okay. I'll remind you about $pendingReminderTitle. When should I remind you?")
        }

        val isReminderRequest = Regex("\\b(remind me|set (a )?reminders?|create (a )?reminders?|add (a )?reminders?|snooze)\\b").containsMatchIn(text)
        if (awaitingNewReminderTime && durationMatch == null) {
            return Reply("Please tell me when, for example in 20 minutes or in 2 hours.")
        }

        if (durationMatch != null && (isReminderRequest || awaitingSnoozeDuration || awaitingNewReminderTime)) {
            val amount = durationMatch.groupValues[1].toLongOrNull()
                ?: return Reply("I couldn't understand that duration. Please try again.")
            val unit = durationMatch.groupValues[2]
            if (amount !in 1..720) return Reply("Please choose a duration from 1 minute to 12 hours.")
            val multiplier = if (unit.startsWith("hour") || unit.startsWith("hr")) 3_600_000L else 60_000L
            val delayMillis = amount * multiplier
            val extracted = if (awaitingNewReminderTime) pendingReminderTitle else extractTitle(spoken, durationMatch.range)
            val safeTitle = (if (awaitingSnoozeDuration) currentReminderTitle else extracted)
                .ifBlank { currentReminderTitle }.ifBlank { "Your reminder" }
            val dueAt = System.currentTimeMillis() + delayMillis
            reminders.save(
                ReminderItem(
                    id = UUID.randomUUID().toString(),
                    title = safeTitle,
                    timeMillis = dueAt,
                    language = languageCode,
                    repeat = "None",
                    enabled = true,
                    description = "Created during a Remindo reminder call",
                    startAt = dueAt
                )
            )
            awaitingSnoozeDuration = false
            awaitingNewReminderTitle = false
            awaitingNewReminderTime = false
            pendingReminderTitle = ""
            return Reply("Done. I'll remind you about $safeTitle in $amount $unit.")
        }

        if (isReminderRequest) {
            val title = extractRequestTitle(spoken)
            if (title.isBlank()) {
                awaitingNewReminderTitle = true
                return Reply("Sure. What should I remind you about?")
            }
            pendingReminderTitle = title
            awaitingNewReminderTime = true
            return Reply("Okay. I'll remind you about $title. When should I remind you?")
        }

        if (Regex("\\b(done|finished|completed|already did it|i did it|i have done it|i just drank|i have drunk|i drank|i drink|water done|task complete|yes, done)\\b").containsMatchIn(text)) {
            return Reply("Well done. I've recorded that you've completed this reminder. Is there anything else I can help with?")
        }

        if (Regex("\\b(thank you|thanks)\\b").containsMatchIn(text)) {
            return Reply("You're welcome. I'm here if you need another reminder.")
        }

        if (text.contains("what is this reminder") || text.contains("which reminder")) {
            return Reply("This reminder is for: $currentReminderTitle.")
        }

        return Reply("I can help with this reminder. You can say mark it done, remind me in 20 minutes, create a reminder to drink water in 20 minutes, repeat, or list my reminders.")
    }

    private fun extractRequestTitle(original: String): String {
        return original.trim()
            .replace(
                Regex("(?i)^(please[, ]*)?(remind me( to)?|set (a )?reminders?( to| for)?|create (a )?reminders?( to| for)?|add (a )?reminders?( to| for)?)([, ]*)"),
                ""
            )
            .replace(Regex("(?i)^to\\s+"), "")
            .trim().trim('.', ',', '!', '?')
    }

    private fun extractTitle(original: String, durationRange: IntRange): String {
        var title = original.removeRange(durationRange).trim().trim('.', ',', '!', '?')
        title = title.replace(
            Regex("(?i)^(please[, ]*)?(remind me( to)?|set (a )?reminders?( to| for)?|create (a )?reminders?( to| for)?|add (a )?reminders?( to| for)?|snooze)([, ]*)"),
            ""
        ).trim()
        title = title.replace(Regex("(?i)^(in|after)\\s+"), "")
            .replace(Regex("(?i)^to\\s+"), "")
            .replace(Regex("(?i)\\s+(in|after)$"), "")
            .trim().trim('.', ',', '!', '?')
        val cleaned = title.takeUnless { it.equals("in", true) || it.equals("after", true) }.orEmpty()
        return cleaned.ifBlank { currentReminderTitle }
    }

    private companion object {
        val DURATION = Regex("\\b(\\d{1,3})\\s*(minutes?|mins?|hours?|hrs?)\\b")
    }
}
