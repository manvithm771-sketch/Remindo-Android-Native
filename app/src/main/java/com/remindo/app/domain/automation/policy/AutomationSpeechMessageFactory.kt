package com.remindo.app.domain.automation.policy

import com.remindo.app.domain.automation.model.AutomationItem
import com.remindo.app.domain.automation.policy.auto.AutoReminderSpeechPolicy
import com.remindo.app.domain.automation.policy.hydration.HydrationSpeechPolicy
import com.remindo.app.domain.automation.policy.tablets.TabletSpeechPolicy

/**
 * Dispatches speech generation to the policy owned by each automation category.
 * Keep category wording stable unless a separately approved product change is made.
 */
object AutomationSpeechMessageFactory {
    fun build(item: AutomationItem): String =
        when (item.category.lowercase()) {
            "auto" -> AutoReminderSpeechPolicy.build(item)
            "tablets" -> TabletSpeechPolicy.build(item)
            "hydration" -> HydrationSpeechPolicy.build(item)
            else -> listOf(
                item.title.trim(),
                "Don't push it to tomorrow; you can do it today."
            ).filter { it.isNotBlank() }.joinToString(" ")
        }
}
