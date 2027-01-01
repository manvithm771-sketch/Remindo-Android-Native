package com.remindo.app.platform.speech.mithi

import android.content.Context

/** Persistent voice and language selection shared by Remindo speech features. */
class MithiVoicePreferences(context: Context) {
    private val store = context.applicationContext.getSharedPreferences("mithi_voice", Context.MODE_PRIVATE)

    var voiceId: String
        get() = store.getString("voice_id", "charvi") ?: "charvi"
        set(value) {
            require(voices.any { it.id == value })
            store.edit().putString("voice_id", value).apply()
        }

    var languageCode: String
        get() {
            val saved = store.getString("language_code", DEFAULT_LANGUAGE_CODE) ?: DEFAULT_LANGUAGE_CODE
            return saved.takeIf { code -> languages.any { it.code == code } } ?: DEFAULT_LANGUAGE_CODE
        }
        set(value) {
            require(languages.any { it.code == value })
            store.edit().putString("language_code", value).apply()
        }

    data class Voice(val id: String, val name: String, val gender: String)
    data class Language(val code: String, val name: String)

    companion object {
        const val DEFAULT_LANGUAGE_CODE = "hi"

        val voices = listOf(
            Voice("satvik", "Satvik", "Male"),
            Voice("anirban", "Anirban", "Male"),
            Voice("nakul", "Nakul", "Male"),
            Voice("vasant", "Vasant", "Male"),
            Voice("siddhant", "Siddhant", "Male"),
            Voice("charvi", "Charvi", "Female"),
            Voice("ahana", "Ahana", "Female"),
            Voice("vaidehi", "Vaidehi", "Female"),
            Voice("malini", "Malini", "Female"),
            Voice("jahnavi", "Jahnavi", "Female")
        )

        /** Only the five Indian languages exposed by Remindo's Mithi voice settings. */
        val modelLanguages = listOf(
            Language("hi", "Hindi"),
            Language("kn", "Kannada"),
            Language("te", "Telugu"),
            Language("ta", "Tamil"),
            Language("bn", "Bengali")
        )

        val languages = modelLanguages
    }
}
