package com.remindo.app.platform.tts.neural

/** Runtime and local model availability for the offline neural voice feature. */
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
