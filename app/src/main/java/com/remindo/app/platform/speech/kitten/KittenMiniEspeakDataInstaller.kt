package com.remindo.app.platform.speech.kitten

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Installs the language-specific eSpeak-NG 1.52.0 files used by Kitten Mini.
 * The common phoneme tables and English dictionary come from Remindo's existing
 * eSpeak bundle; language dictionaries/voice definitions are fetched on demand.
 *
 * eSpeak-NG is GPL-3.0-or-later. Keep its licence and source notices in the app's
 * third-party notices before distributing builds containing these files.
 */
internal class KittenMiniEspeakDataInstaller(context: Context) {
    private val root = File(context.applicationContext.filesDir, "espeak-ng-data")
    private val baseUrl =
        "https://huggingface.co/datasets/dewan-sl/kitten-tts-2-text/resolve/main/espeak-ng-data/"

    suspend fun ensure(language: String) = withContext(Dispatchers.IO) {
        val spec = LANGUAGES[language]
            ?: throw IllegalArgumentException("No Kitten Mini eSpeak frontend for $language.")
        check(root.isDirectory) { "The base eSpeak-NG data has not been installed." }

        // These shared dictionaries are opened by eSpeak even for otherwise
        // single-language text (English words and Greek-letter names).
        listOf("en_dict", "el_dict", spec.voice, spec.dictionary).forEach { relative ->
            val target = File(root, relative)
            if (target.isFile && target.length() > 0L) return@forEach
            download(relative, target)
        }
        check(listOf(spec.voice, spec.dictionary, "el_dict").all {
            File(root, it).let { file -> file.isFile && file.length() > 0L }
        }) { "Kitten Mini eSpeak data for $language is incomplete." }
    }

    private fun download(relative: String, target: File) {
        target.parentFile?.mkdirs()
        val temporary = File(target.parentFile, target.name + ".part")
        temporary.delete()
        val connection = (URL(baseUrl + relative + "?download=true")
            .openConnection() as HttpURLConnection).apply {
            connectTimeout = 25_000
            readTimeout = 90_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Remindo-Android-KittenMini")
        }
        try {
            connection.connect()
            check(connection.responseCode in 200..299) {
                "Could not download Kitten Mini language data ($relative): HTTP ${connection.responseCode}."
            }
            val declared = connection.contentLengthLong
            check(declared <= MAX_FILE_BYTES) { "Kitten Mini language data is unexpectedly large: $relative." }
            var received = 0L
            connection.inputStream.buffered().use { input ->
                temporary.outputStream().buffered().use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        received += count
                        check(received <= MAX_FILE_BYTES) { "Kitten Mini language data exceeded its size limit." }
                        output.write(buffer, 0, count)
                    }
                }
            }
            check(received > 0L && (declared < 0L || received == declared)) {
                "Kitten Mini language data download was incomplete: $relative."
            }
            check(temporary.renameTo(target)) { "Could not install Kitten Mini language data: $relative." }
        } finally {
            connection.disconnect()
            temporary.delete()
        }
    }

    private data class LanguageFiles(val voice: String, val dictionary: String)

    private companion object {
        const val MAX_FILE_BYTES = 12L * 1024L * 1024L
        val LANGUAGES = mapOf(
            "de" to LanguageFiles("lang/gmw/de", "de_dict"),
            "es" to LanguageFiles("lang/roa/es", "es_dict"),
            "it" to LanguageFiles("lang/roa/it", "it_dict"),
            "pt" to LanguageFiles("lang/roa/pt-BR", "pt_dict"),
            "ru" to LanguageFiles("lang/zle/ru", "ru_dict"),
            "hi" to LanguageFiles("lang/inc/hi", "hi_dict"),
            "fr" to LanguageFiles("lang/roa/fr", "fr_dict"),
            "da" to LanguageFiles("lang/gmq/da", "da_dict"),
            "fi" to LanguageFiles("lang/urj/fi", "fi_dict"),
            "nl" to LanguageFiles("lang/gmw/nl", "nl_dict"),
            "sv" to LanguageFiles("lang/gmq/sv", "sv_dict"),
            "sw" to LanguageFiles("lang/bnt/sw", "sw_dict"),
            "tr" to LanguageFiles("lang/trk/tr", "tr_dict"),
            "ko" to LanguageFiles("lang/ko", "ko_dict")
        )
    }
}
