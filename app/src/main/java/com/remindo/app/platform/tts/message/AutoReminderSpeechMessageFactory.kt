package com.remindo.app.platform.tts.message

/** Builds the spoken message for recurring Auto Reminders. */
object AutoReminderSpeechMessageFactory {
    fun build(title: String, customSpokenMessage: String? = null): String =
        customSpokenMessage?.trim()?.takeIf { it.isNotEmpty() } ?: title.trim()
}