package com.remindo.app.platform.tts.neural

/** Runtime/model availability; downloading is intentionally not part of this offline contract. */
sealed interface NaturalVoiceModelState {
    data object NotInstalled : NaturalVoiceModelState
    data object Checking : NaturalVoiceModelState
    data class Ready(
        val modelId: String,
        val languages: List<NaturalVoiceLanguage>
    ) : NaturalVoiceModelState
    data class Unavailable(val reason: String) : NaturalVoiceModelState
    data class Failed(val reason: String) : NaturalVoiceModelState
}
