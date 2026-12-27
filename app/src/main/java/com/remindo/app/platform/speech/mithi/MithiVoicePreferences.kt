package com.remindo.app.platform.speech.mithi

import android.content.Context

/** Persistent voice and language selection shared by Remindo speech features. */
class MithiVoicePreferences(context: Context) {
    private val store = context.applicationContext.getSharedPreferences("mithi_voice", Context.MODE_PRIVATE)
    var voiceId: String
        get() = store.getString("voice_id", "charvi") ?: "charvi"
        set(value) { require(voices.any { it.id == value }); store.edit().putString("voice_id", value).apply() }
    var languageCode: String
        get() = store.getString("language_code", "en") ?: "en"
        set(value) { require(languages.any { it.code == value }); store.edit().putString("language_code", value).apply() }

    data class Voice(val id: String, val name: String, val gender: String)
    data class Language(val code: String, val name: String)
    companion object {
        val voices = listOf(
            Voice("satvik","Satvik","Male"), Voice("anirban","Anirban","Male"),
            Voice("nakul","Nakul","Male"), Voice("vasant","Vasant","Male"),
            Voice("siddhant","Siddhant","Male"), Voice("charvi","Charvi","Female"),
            Voice("ahana","Ahana","Female"), Voice("vaidehi","Vaidehi","Female"),
            Voice("malini","Malini","Female"), Voice("jahnavi","Jahnavi","Female")
        )
        val languages = listOf(
            Language("hi","Hindi"), Language("en","English"), Language("bn","Bengali"),
            Language("gu","Gujarati"), Language("kn","Kannada"), Language("ml","Malayalam"),
            Language("mr","Marathi"), Language("or","Odia"), Language("pa","Punjabi"),
            Language("ta","Tamil"), Language("te","Telugu")
        )
    }
}