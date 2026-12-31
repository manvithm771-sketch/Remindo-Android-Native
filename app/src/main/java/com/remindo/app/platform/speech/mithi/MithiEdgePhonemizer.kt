package com.remindo.app.platform.speech.mithi

import android.content.Context
import com.nekospeak.tts.engine.EspeakWrapper
import java.text.Normalizer
import java.util.Locale

/**
 * Mithi Edge's text frontend: eSpeak-NG converts each language segment to IPA,
 * then the Mithi/Kokoro phoneme inventory adapter maps IPA into model tokens.
 * This deliberately throws on missing native/data support; raw spelling is never
 * passed to the acoustic model as if it were phonemes.
 */
internal class MithiEdgePhonemizer(context: Context) {
    private val app = context.applicationContext
    private val espeak = EspeakWrapper()
    @Volatile private var ready = false

    @Synchronized
    fun initialize() {
        if (ready) return
        EspeakDataInstaller(app).install()
        check(espeak.initializeSafe(app.filesDir.absolutePath) > 0) {
            "The bundled eSpeak-NG phonemizer could not initialize."
        }
        ready = true
    }

    fun phonemize(text: String, language: String): String {
        check(ready) { "Mithi phonemizer is not initialized." }
        val lang = language.lowercase(Locale.ROOT)
        require(MithiVoicePreferences.modelLanguages.any { it.code == lang }) { "Unsupported Mithi language: $lang" }
        val normalized = Normalizer.normalize(text, Normalizer.Form.NFC)
            .replace('।', '.').replace('॥', '.')
        val tokenPattern = Regex("[A-Za-z]+(?:['’][A-Za-z]+)*|[\\p{L}\\p{M}]+|[0-9]+|[^\\p{L}\\p{M}\\d\\s]+")
        val output = StringBuilder()
        var cursor = 0
        for (match in tokenPattern.findAll(normalized)) {
            if (match.range.first > cursor) output.append(normalized.substring(cursor, match.range.first))
            val token = match.value
            val mapped = when {
                token.all { it.isLetter() && it.code < 128 } -> {
                    val raw = espeak.textToPhonemesSafe(token, "en-us", tie = true)
                    check(raw.isNotBlank()) { "English phonemization failed." }
                    EspeakG2pMapping.english(raw, british = false)
                }
                token.any { it.isLetterOrDigit() } -> {
                    val raw = espeak.textToPhonemesSafe(
                        EspeakG2pMapping.protectPunctuation(token), lang, tie = true
                    )
                    check(raw.isNotBlank()) { "Phonemization failed for $lang." }
                    var phones = EspeakG2pMapping.generic(raw)
                    if (lang == "hi") phones = phones.replace("r.", "ɽ").replace(".", "")
                    EspeakG2pMapping.restoreParens(phones)
                }
                else -> token
            }
            output.append(mapped)
            cursor = match.range.last + 1
        }
        if (cursor < normalized.length) output.append(normalized.substring(cursor))
        val result = output.toString().replace(Regex("\\s+"), " ").trim()
        check(result.any { it.isLetter() }) { "No readable phonemes were produced for $lang." }
        return result
    }
}
