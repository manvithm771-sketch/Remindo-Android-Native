package com.remindo.app.platform.speech.mithi

/**
 * Candidate language catalogue for Mithi Global.
 *
 * These entries are intentionally NOT added to MithiVoicePreferences.languages yet.
 * Mithi v1 Edge's acoustic model metadata currently gates the supported language
 * IDs. A candidate must not be exposed as selectable until a compatible offline
 * synthesis model, phonemizer path, speaker mapping and preview tests are present.
 */
internal object MithiGlobalLanguageCatalog {
    enum class Readiness { MODEL_REQUIRED }

    data class Candidate(
        val code: String,
        val name: String,
        val locale: String,
        val previewText: String,
        val readiness: Readiness = Readiness.MODEL_REQUIRED
    )

    val candidates = listOf(
        Candidate("es", "Spanish", "es-ES", "Hola. Esta es una prueba de voz de Mithi."),
        Candidate("fr", "French", "fr-FR", "Bonjour. Ceci est un test vocal de Mithi."),
        Candidate("de", "German", "de-DE", "Hallo. Dies ist ein Mithi-Sprachtest."),
        Candidate("pt", "Portuguese", "pt-PT", "Olá. Este é um teste de voz do Mithi."),
        Candidate("ar", "Arabic", "ar", "مرحباً. هذا اختبار صوت ميـثي."),
        Candidate("ja", "Japanese", "ja-JP", "こんにちは。これはミティの音声テストです。"),
        Candidate("ko", "Korean", "ko-KR", "안녕하세요. 미티 음성 테스트입니다."),
        Candidate("zh", "Mandarin Chinese", "zh-CN", "你好。这是 Mithi 的语音测试。"),
        Candidate("id", "Indonesian", "id-ID", "Halo. Ini adalah tes suara Mithi."),
        Candidate("ru", "Russian", "ru-RU", "Здравствуйте. Это голосовой тест Mithi."),
        Candidate("it", "Italian", "it-IT", "Ciao. Questo è un test vocale di Mithi."),
        Candidate("nl", "Dutch", "nl-NL", "Hallo. Dit is een Mithi-spraaktest."),
        Candidate("tr", "Turkish", "tr-TR", "Merhaba. Bu bir Mithi ses testidir."),
        Candidate("th", "Thai", "th-TH", "สวัสดี นี่คือการทดสอบเสียงของ Mithi"),
        Candidate("vi", "Vietnamese", "vi-VN", "Xin chào. Đây là bài kiểm tra giọng nói Mithi.")
    )

    /** Stable Mithi voice IDs; global models must map all ten identities. */
    val requiredVoiceIds = listOf(
        "satvik", "anirban", "nakul", "vasant", "siddhant",
        "charvi", "ahana", "vaidehi", "malini", "jahnavi"
    )
}
