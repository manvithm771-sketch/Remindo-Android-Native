package com.remindo.app.platform.speech.mithi

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Offline French text-to-speech engine backed by the bundled eSpeak-NG French
 * phoneme table and pronunciation dictionary. This is deliberately separate
 * from Mithi Edge: Mithi's acoustic model does not contain French.
 */
class FrenchSpeechEngine(context: Context) {
    private val app = context.applicationContext
    private val espeak = com.nekospeak.tts.engine.EspeakWrapper()
    @Volatile private var initialized = false
    @Volatile private var outputSampleRate = 22050

    data class Audio(val samples: ShortArray, val sampleRate: Int)

    suspend fun initialize() = withContext(Dispatchers.IO) {
        if (initialized) return@withContext
        EspeakDataInstaller(app).install()
        outputSampleRate = espeak.initializeSafe(app.filesDir.absolutePath)
        check(outputSampleRate > 0) {
            "The offline eSpeak-NG speech engine could not initialize."
        }

        val dataDirectory = File(app.filesDir, "espeak-ng-data")
        val dictionary = File(dataDirectory, "fr_dict")
        val compiledMarker = File(dataDirectory, ".remindo-french-dictionary-v1")
        if (!dictionary.isFile || dictionary.length() == 0L || !compiledMarker.isFile) {
            val sourceDirectory = File(dataDirectory, "dictsource")
            check(espeak.compileDictionary("fr", sourceDirectory.absolutePath)) {
                "Could not compile the French pronunciation dictionary."
            }
            check(dictionary.isFile && dictionary.length() > 0L) {
                "French dictionary compilation completed without producing fr_dict."
            }
            compiledMarker.writeText("French eSpeak-NG dictionary v1")
        }
        initialized = true
    }

    suspend fun synthesize(text: String, rate: Int = 175): Audio = withContext(Dispatchers.IO) {
        check(initialized) { "French speech engine is not initialized." }
        require(text.isNotBlank()) { "French text is empty." }
        require(text.length <= 4000) { "French text is too long for one synthesis request." }
        val pcm = espeak.readAloud(text, "fr", rate)
            ?: error("French eSpeak-NG synthesis failed. Check the installed French language data.")
        check(pcm.isNotEmpty()) { "French speech engine returned empty audio." }
        Audio(pcm, outputSampleRate)
    }
}
