package com.remindo.app.platform.tts.neural

/**
 * Concrete application engine backed by the offline Kokoro neural provider.
 * The caller explicitly installs the model before initialization; reminders
 * never trigger a large download unexpectedly.
 */
class KokoroNaturalVoiceEngine(
    private val provider: NeuralTtsProvider
) : NaturalVoiceEngine {
    @Volatile private var initialized = false

    override suspend fun initialize(): NaturalVoiceModelState {
        val state = provider.initialize()
        initialized = state is NaturalVoiceModelState.Ready
        return state
    }

    override suspend fun synthesize(
        text: String,
        config: NaturalVoiceConfig
    ): NaturalVoiceAudio {
        check(initialized) { "Natural voice is not ready. Install the voice model and initialize it first." }
        return provider.synthesize(text, config)
    }

    override fun release() {
        initialized = false
        provider.release()
    }
}
