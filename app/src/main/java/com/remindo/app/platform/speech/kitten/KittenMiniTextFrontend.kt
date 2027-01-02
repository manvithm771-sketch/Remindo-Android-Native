package com.remindo.app.platform.speech.kitten

import android.content.Context
import com.nekospeak.tts.engine.EspeakWrapper
import com.remindo.app.platform.speech.mithi.EspeakDataInstaller
import com.remindo.app.platform.speech.mithi.EspeakG2pMapping
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Text frontend backed by Remindo's bundled eSpeak-NG data and the Misaki
 * eSpeak-to-model inventory mapping already used by the app.
 *
 * The currently bundled eSpeak data only contains English and Hindi. Other
 * Kitten acoustic voice packs are deliberately not exposed as text-capable
 * until their language frontend data is installed and validated.
 */
class KittenMiniTextFrontend(context: Context) {
    private val app = context.applicationContext
    private val espeak = EspeakWrapper()

    suspend fun phonemize(text: String, languageCode: String): List<String> =
        withContext(Dispatchers.IO) {
            val language = languageCode.lowercase()
            require(language == "en" || language == "hi") {
                "The installed Kitten Mini text frontend currently supports English and Hindi."
            }
            val source = text.trim()
            require(source.isNotEmpty()) { "Reminder text is empty." }
            require(source.length <= 4_000) { "Reminder text is too long." }

            EspeakDataInstaller(app).install()
            check(espeak.initializeSafe(app.filesDir.resolve("espeak-ng-data").absolutePath) > 0) {
                "The offline eSpeak-NG phonemizer could not initialize."
            }

            val prepared = EspeakG2pMapping.protectPunctuation(source)
            val mapped = EspeakG2pMapping.withClausePunctuation(prepared) { clause ->
                val raw = espeak.textToPhonemesSafe(
                    clause,
                    if (language == "en") "en-us" else "hi",
                    tie = true
                )
                check(raw.isNotBlank()) {
                    "eSpeak-NG returned no phonemes for part of this reminder."
                }
                if (language == "en") {
                    EspeakG2pMapping.english(raw, british = false)
                } else {
                    EspeakG2pMapping.generic(raw, version2 = false)
                }
            }.let(EspeakG2pMapping::restoreParens)
                .replace(Regex("\\s+"), " ")
                .trim()
            check(mapped.isNotBlank()) { "The text frontend produced no Kitten-compatible phonemes." }
            splitAtWordBoundaries(mapped, MAX_PHONEMES)
        }

    private fun splitAtWordBoundaries(phonemes: String, maximum: Int): List<String> {
        val words = phonemes.split(Regex("\\s+")).filter(String::isNotBlank)
        val chunks = ArrayList<String>()
        var current = StringBuilder()
        for (word in words) {
            require(word.length <= maximum) {
                "A phoneme word is too long for the Kitten Mini model."
            }
            if (current.isNotEmpty() && current.length + 1 + word.length > maximum) {
                chunks += current.toString()
                current = StringBuilder()
            }
            if (current.isNotEmpty()) current.append(' ')
            current.append(word)
        }
        if (current.isNotEmpty()) chunks += current.toString()
        return chunks
    }

    private companion object {
        const val MAX_PHONEMES = 350
    }
}
