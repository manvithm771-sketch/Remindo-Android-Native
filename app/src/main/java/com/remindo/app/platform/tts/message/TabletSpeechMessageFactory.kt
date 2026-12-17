package com.remindo.app.platform.tts.message

/** Builds the spoken message for a tablet reminder. */
object TabletSpeechMessageFactory {
    fun build(title: String, customSpokenMessage: String? = null): String =
        customSpokenMessage?.trim()?.takeIf { it.isNotEmpty() } ?: title.trim()
}