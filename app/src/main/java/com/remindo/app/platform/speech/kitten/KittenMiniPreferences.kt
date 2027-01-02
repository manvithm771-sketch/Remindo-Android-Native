package com.remindo.app.platform.speech.kitten

import android.content.Context

/** Persisted Kitten Mini language and voice selection. */
class KittenMiniPreferences(context: Context) {
    private val store = context.applicationContext.getSharedPreferences("kitten_mini_voice", Context.MODE_PRIVATE)

    var languageCode: String
        get() = store.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE)?.takeIf { it in FRONTEND_LANGUAGES }
            ?: DEFAULT_LANGUAGE
        set(value) {
            require(value in FRONTEND_LANGUAGES) {
                if (value == "ja") "Japanese G2P is not integrated yet." else "Unsupported Kitten Mini text frontend: $value."
            }
            store.edit().putString(KEY_LANGUAGE, value).apply()
            val voices = KittenMiniCatalog.language(value).voices
            if (voiceName !in voices) voiceName = KittenMiniCatalog.language(value).defaultVoice
        }

    var voiceName: String
        get() {
            val language = KittenMiniCatalog.language(languageCode)
            return store.getString(KEY_VOICE, language.defaultVoice)
                ?.takeIf { saved -> language.voices.any { it.equals(saved, true) } }
                ?: language.defaultVoice
        }
        set(value) {
            val language = KittenMiniCatalog.language(languageCode)
            require(language.voices.any { it.equals(value, true) })
            store.edit().putString(KEY_VOICE, value).apply()
        }

    companion object {
        const val DEFAULT_LANGUAGE = "en"
        /** All 16 Kitten Mini languages: English, 14 eSpeak languages, and Japanese G2P. */
        val FRONTEND_LANGUAGES = setOf(
            "en", "de", "es", "it", "pt", "ru", "hi", "fr",
            "da", "fi", "ja", "ko", "nl", "sv", "sw", "tr"
        )
        private const val KEY_LANGUAGE = "language"
        private const val KEY_VOICE = "voice"
    }
}
