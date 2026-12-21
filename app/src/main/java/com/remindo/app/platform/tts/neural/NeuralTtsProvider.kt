package com.remindo.app.platform.tts.neural

/**
 * Adapter boundary for an on-device neural TTS runtime.
 *
 * A concrete implementation will be added only after selecting and validating
 * an Android-compatible model and its commercial-use licence.
 */
interface NeuralTtsProvider {
    suspend fun initialize(): NaturalVoiceModelState

    suspend fun synthesize(
        text: String,
        config: NaturalVoiceConfig
    ): NaturalVoiceAudio

    fun release()
}

/** Audio returned by the neural provider, ready for the playback layer. */
data class NaturalVoiceAudio(
    val bytes: ByteArray,
    val mimeType: String,
    val sampleRateHz: Int
) {
    init {
        require(bytes.isNotEmpty()) { "Audio data must not be empty" }
        require(mimeType.isNotBlank()) { "mimeType must not be blank" }
        require(sampleRateHz > 0) { "sampleRateHz must be positive" }
    }
}
