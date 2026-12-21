package com.remindo.app.platform.tts.neural

/**
 * User-selectable synthesis settings.
 *
 * Values are deliberately provider-neutral so the neural runtime can be replaced
 * without changing reminder features or persisted settings.
 */
data class NaturalVoiceConfig(
    val languageTag: String = "en-US",
    val voiceId: String? = null,
    val speakingRate: Float = 1.0f
) {
    init {
        require(languageTag.isNotBlank()) { "languageTag must not be blank" }
        require(speakingRate in 0.5f..2.0f) { "speakingRate must be between 0.5 and 2.0" }
    }
}
