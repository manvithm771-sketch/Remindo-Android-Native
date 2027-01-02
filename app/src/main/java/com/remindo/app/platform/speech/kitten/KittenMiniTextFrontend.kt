package com.remindo.app.platform.speech.kitten

import android.content.Context
import com.nekospeak.tts.engine.EspeakWrapper
import com.remindo.app.platform.speech.mithi.EspeakDataInstaller
import com.remindo.app.platform.speech.mithi.EspeakG2pMapping
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Kitten TTS 2 Mini phonemizer.
 *
 * English uses the app's eSpeak fallback plus the Kitten/Misaki inventory fold.
 * The other 14 eSpeak languages use the same eSpeak-NG 1.52 language files and
 * v2 symbol folding used by Kitten's Mini frontend. Japanese is deliberately
 * rejected here: Kitten Mini requires Misaki's MeCab/Cutlet G2P and UniDic,
 * not eSpeak's Japanese voice. It must not be silently routed through the
 * wrong phonemizer.
 */
class KittenMiniTextFrontend(context: Context) {
    private val app = context.applicationContext
    private val espeak = EspeakWrapper()
    private val languageData = KittenMiniEspeakDataInstaller(app)
    private val japanese = KittenMiniJapaneseG2P()

    suspend fun phonemize(text: String, languageCode: String): List<String> =
        withContext(Dispatchers.IO) {
            val language = languageCode.lowercase()
            require(language in KittenMiniPreferences.FRONTEND_LANGUAGES) {
                "Kitten Mini text frontend does not support $language."
            }
            val source = text.trim()
            require(source.isNotEmpty()) { "Reminder text is empty." }
            require(source.length <= 4_000) { "Reminder text is too long." }

            if (language == "ja") {
                val japanesePhonemes = japanese.phonemize(source)
                check(japanesePhonemes.isNotBlank()) {
                    "Japanese G2P could not read this reminder. Try standard Japanese text."
                }
                return@withContext splitAtWordBoundaries(japanesePhonemes, MAX_PHONEMES)
            }

            EspeakDataInstaller(app).install()
            if (language != "en") languageData.ensure(language)
            check(espeak.initializeSafe(app.filesDir.resolve("espeak-ng-data").absolutePath) > 0) {
                "The offline eSpeak-NG phonemizer could not initialize."
            }

            val prepared = if (language == "hi") {
                source.replace("।", ".").replace("॥", ".")
            } else source
            val protected = EspeakG2pMapping.protectPunctuation(prepared)
            val voice = ESPEAK_VOICES[language] ?: "en-us"
            val mapped = EspeakG2pMapping.withClausePunctuation(protected) { clause ->
                val raw = espeak.textToPhonemesSafe(clause, voice, tie = true)
                check(raw.isNotBlank()) {
                    "eSpeak-NG returned no phonemes for part of this reminder ($language)."
                }
                if (language == "en") {
                    foldKittenV2(EspeakG2pMapping.english(raw, british = false, version2 = true))
                } else {
                    var result = foldKittenV2(mapMisakiEspeak(raw))
                    if (language == "hi") result = applyHindiV2Rules(result, clause)
                    result
                }
            }.let(EspeakG2pMapping::restoreParens)
                .replace(Regex("\\s+"), " ")
                .trim()
            check(mapped.isNotBlank()) { "The text frontend produced no Kitten Mini phonemes." }
            splitAtWordBoundaries(mapped, MAX_PHONEMES)
        }

    /** Misaki EspeakG2P.e2m, followed by Kitten phonemize_v2.FOLD. */
    private fun mapMisakiEspeak(raw: String): String {
        var result = raw
        for ((old, replacement) in E2M) result = result.replace(old, replacement)
        return result.replace("^", "").replace("-", "")
    }

    private fun foldKittenV2(input: String): String {
        var result = input
        for ((old, replacement) in FOLD_V2) result = result.replace(old, replacement)
        return result
    }

    private fun applyHindiV2Rules(input: String, original: String): String {
        var result = input.replace("r.h", "ɽʰ")
        result = result.replace(Regex("r\\.(?=[^\\s.,?!;:…])"), "ɽ")
        if (Regex("[ड़ढ़]|[डढ]़").containsMatchIn(original)) {
            result = result.replace("r.", "ɽ")
        }
        return result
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
        val ESPEAK_VOICES = mapOf(
            "de" to "de", "es" to "es", "it" to "it", "pt" to "pt-br",
            "ru" to "ru", "hi" to "hi", "fr" to "fr-fr", "da" to "da",
            "fi" to "fi", "nl" to "nl", "sv" to "sv", "sw" to "sw",
            "tr" to "tr", "ko" to "ko"
        )
        val E2M = listOf(
            "a^ɪ" to "I", "a^ʊ" to "W", "d^z" to "ʣ", "d^ʒ" to "ʤ",
            "e^ɪ" to "A", "o^ʊ" to "O", "s^s" to "S", "t^s" to "ʦ",
            "t^ʃ" to "ʧ", "ɔ^ɪ" to "Y", "ə^ʊ" to "Q"
        )
        val FOLD_V2 = listOf(
            "\u032a" to "", "\u0329" to "", "\u030d" to "", "\u032f" to "",
            "ɭ" to "l", "ɫ" to "l", "ɵ" to "ø", "ε" to "ɛ",
            "\u0005" to "", "\u0006" to "", "\u0007" to "", "\u0008" to "",
            "{" to "", "}" to "", "[" to "", "]" to "", "¿" to "", "¡" to "",
            "\u202f" to " ", "\u2009" to " ", "\t" to " ", "«" to "", "»" to "",
            "‘" to "", "’" to "", "'" to "", "~" to "", "·" to "", "#" to "", "g" to "ɡ"
        )
    }
}
