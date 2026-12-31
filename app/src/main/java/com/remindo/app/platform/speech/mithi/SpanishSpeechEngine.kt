package com.remindo.app.platform.speech.mithi

import android.content.Context
import java.io.File
import java.text.Normalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Offline Spanish text-to-speech engine backed by the bundled eSpeak-NG Spanish
 * phoneme table and pronunciation dictionary. This is deliberately separate
 * from Mithi Edge: Mithi's acoustic model does not contain Spanish.
 */
class SpanishSpeechEngine(context: Context) {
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
        val dictionary = File(dataDirectory, "es_dict")
        val compiledMarker = File(dataDirectory, ".remindo-spanish-dictionary-v1")
        if (!dictionary.isFile || dictionary.length() == 0L || !compiledMarker.isFile) {
            val sourceDirectory = File(dataDirectory, "dictsource")
            check(espeak.compileDictionary("es", sourceDirectory.absolutePath)) {
                "Could not compile the Spanish pronunciation dictionary."
            }
            check(dictionary.isFile && dictionary.length() > 0L) {
                "Spanish dictionary compilation completed without producing es_dict."
            }
            compiledMarker.writeText("Spanish eSpeak-NG dictionary v1")
        }
        initialized = true
    }

    /** Returns eSpeak-NG's Spanish IPA output for pronunciation diagnostics. */
    fun phonemize(text: String): String {
        check(initialized) { "Spanish speech engine is not initialized." }
        require(text.isNotBlank()) { "Spanish text is empty." }
        val normalized = Normalizer.normalize(text, Normalizer.Form.NFC)
        val phonemes = espeak.textToPhonemesSafe(normalized, "es", tie = true)
        check(phonemes.isNotBlank()) { "Spanish phonemization failed." }
        return phonemes
    }

    /**
     * Synthesize arbitrarily long Spanish passages in safe UTF-8 chunks. The
     * native JNI bridge intentionally limits each request, so split on sentence
     * and word boundaries rather than truncating or splitting accented letters.
     */
    suspend fun synthesize(text: String, rate: Int = 175): Audio = withContext(Dispatchers.IO) {
        check(initialized) { "Spanish speech engine is not initialized." }
        require(text.isNotBlank()) { "Spanish text is empty." }
        val normalized = Normalizer.normalize(text, Normalizer.Form.NFC).trim()
        val chunks = splitForNative(normalized)
        val parts = chunks.map { chunk ->
            espeak.readAloud(chunk, "es", rate)
                ?: error("Spanish eSpeak-NG synthesis failed for a text segment.")
        }
        check(parts.isNotEmpty() && parts.all { it.isNotEmpty() }) {
            "Spanish speech engine returned empty audio."
        }
        val pause = (outputSampleRate * 0.14f).toInt()
        val total = parts.sumOf { it.size } + pause * (parts.size - 1)
        val output = ShortArray(total)
        var offset = 0
        parts.forEachIndexed { index, samples ->
            samples.copyInto(output, offset)
            offset += samples.size
            if (index != parts.lastIndex) offset += pause
        }
        Audio(output, outputSampleRate)
    }

    private fun splitForNative(text: String, maxUtf8Bytes: Int = 1000): List<String> {
        val sentences = text.split(Regex("(?<=[.!?;:])\\s+")).filter { it.isNotBlank() }
        val chunks = ArrayList<String>()
        var current = StringBuilder()

        fun flush() {
            if (current.isNotEmpty()) {
                chunks += current.toString().trim()
                current = StringBuilder()
            }
        }

        for (sentence in sentences) {
            val candidate = if (current.isEmpty()) sentence else current.toString() + " " + sentence
            if (candidate.toByteArray(Charsets.UTF_8).size <= maxUtf8Bytes) {
                if (current.isNotEmpty()) current.append(' ')
                current.append(sentence)
                continue
            }

            flush()
            val words = sentence.split(Regex("\\s+")).filter { it.isNotBlank() }
            for (word in words) {
                val next = if (current.isEmpty()) word else current.toString() + " " + word
                require(word.toByteArray(Charsets.UTF_8).size <= maxUtf8Bytes) {
                    "A Spanish token is too large for native synthesis."
                }
                if (next.toByteArray(Charsets.UTF_8).size > maxUtf8Bytes) flush()
                if (current.isNotEmpty()) current.append(' ')
                current.append(word)
            }
            flush()
        }
        flush()
        return chunks
    }
}
