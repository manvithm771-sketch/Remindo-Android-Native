package com.remindo.app.platform.speech.kitten

/**
 * Kitten TTS 2 Mini model metadata.
 *
 * The acoustic graph is shared by all 16 languages. Each selected language
 * requires its own voice-style pack. Model assets are downloaded to private
 * app storage on demand; they are not bundled into the APK.
 */
object KittenMiniCatalog {
    const val MODEL_ID = "KittenML/kitten-tts-2-mini"
    const val REVISION = "main"
    const val SAMPLE_RATE = 24_000
    const val MODEL_FILE = "kitten_tts_2_mini_int4.onnx"
    const val CONFIG_FILE = "config.json"
    const val VOCAB_FILE = "vocab.json"

    data class Language(
        val code: String,
        val name: String,
        val defaultVoice: String,
        val voices: List<String>
    ) {
        val voicePackFile: String get() = "voices_$code.npz"
    }

    // Voice IDs follow the official Kitten TTS 2 Mini model card.
    val languages = listOf(
        Language("en", "English", "Eleanor", listOf("Eleanor", "Martha", "Serena", "Iris", "Grace", "Edith", "Diana", "Otis", "Vincent", "Max", "Danny")),
        Language("de", "German", "Lena", listOf("Lena", "Greta", "Jonas", "Felix", "Eleanor", "Martha", "Serena", "Iris", "Grace", "Edith", "Diana", "Otis", "Vincent")),
        Language("es", "Spanish", "Lucia", listOf("Lucia", "Carmen", "Javier", "Diego", "Eleanor", "Martha", "Serena", "Iris", "Grace", "Edith", "Diana", "Otis", "Vincent")),
        Language("it", "Italian", "Giulia", listOf("Giulia", "Chiara", "Marco", "Luca", "Eleanor", "Martha", "Serena", "Iris", "Grace", "Edith", "Diana", "Otis", "Vincent")),
        Language("pt", "Portuguese (Brazil)", "Beatriz", listOf("Beatriz", "Camila", "Rafael", "Thiago", "Eleanor", "Martha", "Serena", "Iris", "Grace", "Edith", "Diana", "Otis", "Vincent")),
        Language("ru", "Russian", "Anastasia", listOf("Anastasia", "Natasha", "Dmitri", "Ivan", "Eleanor", "Martha", "Serena", "Iris", "Grace", "Edith", "Diana", "Otis", "Vincent")),
        Language("hi", "Hindi", "Priya", listOf("Priya", "Ananya", "Arjun", "Vikram")),
        Language("da", "Danish", "Freja", listOf("Freja", "Mads", "Rasmus")),
        Language("fi", "Finnish", "Aino", listOf("Aino", "Helmi", "Eero", "Juho", "Ville")),
        Language("fr", "French", "Camille", listOf("Camille", "Chloe", "Manon", "Louis", "Antoine", "Julien", "Mathis", "Etienne")),
        Language("ja", "Japanese", "Yuki", listOf("Yuki", "Sakura", "Haruka", "Aoi", "Haruto")),
        Language("ko", "Korean", "Seoyeon", listOf("Seoyeon", "Minjun", "Jihoon")),
        Language("nl", "Dutch", "Sanne", listOf("Sanne", "Fenna", "Daan", "Bram", "Joris")),
        Language("sv", "Swedish", "Astrid", listOf("Astrid", "Elsa", "Oskar")),
        Language("sw", "Swahili", "Zawadi", listOf("Zawadi", "Neema", "Baraka", "Juma")),
        Language("tr", "Turkish", "Elif", listOf("Elif", "Zeynep"))
    )

    fun language(code: String): Language =
        languages.firstOrNull { it.code == code }
            ?: throw IllegalArgumentException("Kitten Mini does not support language: $code")
}
