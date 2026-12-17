package com.remindo.app.platform.tts.message

/** Builds the spoken message for hydration reminders. */
object HydrationSpeechMessageFactory {
    fun build(title: String, customSpokenMessage: String? = null): String =
        customSpokenMessage?.trim()?.takeIf { it.isNotEmpty() } ?: title.trim()
}