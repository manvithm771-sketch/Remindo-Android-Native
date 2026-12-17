package com.remindo.app.platform.tts.message

/** Builds the spoken weather briefing independently from the shared TTS engine. */
object WeatherSpeechMessageFactory {
    fun build(weatherReport: String): String = weatherReport.trim()
}