package com.remindo.app.platform.speech.kitten

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Complete text-to-waveform entry point for the language frontends currently
 * shipped in Remindo. The caller owns and closes this controller.
 */
class KittenMiniSpeechController(context: Context) : AutoCloseable {
    private val frontend = KittenMiniTextFrontend(context)
    private val engine = KittenMiniOnnxEngine(context)

    suspend fun synthesize(
        text: String,
        languageCode: String,
        voiceName: String = KittenMiniCatalog.language(languageCode).defaultVoice,
        speed: Float = 1.0f,
        onProgress: (KittenMiniPackDownloader.Progress) -> Unit = {}
    ): FloatArray = withContext(Dispatchers.Default) {
        require(languageCode == "en" || languageCode == "hi") {
            "Kitten Mini speech is currently enabled for English and Hindi only."
        }
        val phonemes = frontend.phonemize(text, languageCode)
        engine.load(languageCode, voiceName, onProgress)
        engine.synthesizePhonemes(languageCode, voiceName, phonemes, speed)
    }

    override fun close() {
        engine.close()
    }
}
