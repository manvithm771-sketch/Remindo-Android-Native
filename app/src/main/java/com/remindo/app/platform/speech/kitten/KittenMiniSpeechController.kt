package com.remindo.app.platform.speech.kitten

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Raw-text to waveform entry point for Kitten Mini's integrated frontends. */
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
        require(languageCode in KittenMiniPreferences.FRONTEND_LANGUAGES) {
            if (languageCode == "ja") "Japanese G2P is not integrated yet." else "Unsupported Kitten Mini language: $languageCode."
        }
        val phonemes = frontend.phonemize(text, languageCode)
        engine.load(languageCode, voiceName, onProgress)
        engine.synthesizePhonemes(languageCode, voiceName, phonemes, speed)
    }

    override fun close() {
        engine.close()
    }
}
