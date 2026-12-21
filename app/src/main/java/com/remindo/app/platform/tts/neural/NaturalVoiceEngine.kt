package com.remindo.app.platform.tts.neural

/**
 * Application-facing contract for natural, fully on-device speech synthesis.
 *
 * Reminder and automation features should depend on this interface rather than
 * directly on Android TextToSpeech or a specific neural model implementation.
 */
interface NaturalVoiceEngine {
    suspend fun initialize(): NaturalVoiceModelState

    suspend fun synthesize(
        text: String,
        config: NaturalVoiceConfig = NaturalVoiceConfig()
    ): NaturalVoiceAudio

    fun release()
}
