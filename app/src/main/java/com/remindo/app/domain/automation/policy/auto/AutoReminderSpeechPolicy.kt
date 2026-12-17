package com.remindo.app.domain.automation.policy.auto

import com.remindo.app.domain.automation.model.AutomationItem

/** Speech wording policy for the generic daily auto-reminder category. */
internal object AutoReminderSpeechPolicy {
    fun build(item: AutomationItem): String {
        val reminderText = item.subtitle.trim().ifBlank { item.title.trim() }
        return listOf(reminderText, "Believe in your efforts, move forward.")
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }
}
