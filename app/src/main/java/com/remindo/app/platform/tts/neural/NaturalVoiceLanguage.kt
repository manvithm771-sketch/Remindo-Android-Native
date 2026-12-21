package com.remindo.app.platform.tts.neural

/** Language metadata exposed by an installed neural voice model. */
data class NaturalVoiceLanguage(
    val languageTag: String,
    val displayName: String,
    val availableVoiceIds: List<String> = emptyList()
) {
    init {
        require(languageTag.isNotBlank())
        require(displayName.isNotBlank())
    }
}
