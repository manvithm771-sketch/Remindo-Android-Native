package com.remindo.app.platform.speech.kitten

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.zip.GZIPInputStream

/**
 * Installs the exact eSpeak-NG 1.52.0 data files used by Kitten Mini.
 * The upstream text-pack manifest supplies raw/compressed sizes and SHA-256
 * digests. Large files are downloaded in gzip form and verified both before
 * and after decompression. Only files needed by the selected language are kept.
 *
 * eSpeak-NG is GPL-3.0-or-later; see app assets/THIRD_PARTY_NOTICES.txt.
 */
internal class KittenMiniEspeakDataInstaller(context: Context) {
    private val root = File(context.applicationContext.filesDir, "espeak-ng-data")
    private val repositoryUrl =
        "https://huggingface.co/datasets/dewan-sl/kitten-tts-2-text/resolve/main/"
    private var cachedManifest: JSONObject? = null

    suspend fun ensure(language: String) = withContext(Dispatchers.IO) {
        val spec = LANGUAGES[language]
            ?: throw IllegalArgumentException("No Kitten Mini eSpeak frontend for $language.")
        check(root.isDirectory) { "The base eSpeak-NG data has not been installed." }

        val manifest = loadManifest()
        val paths = BASE_FILES + listOf("en_dict", "el_dict", spec.voice, spec.dictionary)
        paths.forEach { relative ->
            ensureVerifiedFile(manifest, "espeak-ng-data/$relative", File(root, relative))
        }
        check(paths.all { relative ->
            File(root, relative).isFile && File(root, relative).length() > 0L
        }) { "Kitten Mini eSpeak data for $language is incomplete." }
    }

    private fun loadManifest(): JSONObject {
        cachedManifest?.let { return it }
        val connection = (URL(repositoryUrl + "manifest.json?download=true")
            .openConnection() as HttpURLConnection).apply {
            connectTimeout = 25_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Remindo-Android-KittenMini")
        }
        try {
            connection.connect()
            check(connection.responseCode in 200..299) {
                "Could not load Kitten Mini language-data manifest (HTTP ${connection.responseCode})."
            }
            val output = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    check(output.size() + count <= MAX_MANIFEST_BYTES) {
                        "Kitten Mini language-data manifest is unexpectedly large."
                    }
                    output.write(buffer, 0, count)
                }
            }
            return JSONObject(output.toString(Charsets.UTF_8.name())).also {
                check(it.optString("name") == "kitten-tts-2-text") {
                    "Unexpected Kitten Mini language-data manifest."
                }
                cachedManifest = it
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun ensureVerifiedFile(manifest: JSONObject, relative: String, target: File) {
        val files = manifest.getJSONObject("files")
        val entry = files.optJSONObject(relative)
            ?: error("Kitten Mini manifest does not contain $relative.")
        val rawSize = entry.getLong("size")
        val rawSha = entry.getString("sha256")
        if (target.isFile && target.length() == rawSize && sha256(target) == rawSha) return

        target.parentFile?.mkdirs()
        val gzip = entry.optJSONObject("gzip")
        val downloadPath = if (gzip != null) "$relative.gz" else relative
        val downloadSize = gzip?.getLong("size") ?: rawSize
        val downloadSha = gzip?.getString("sha256") ?: rawSha
        val downloaded = File(target.parentFile, target.name + ".download")
        val unpacked = File(target.parentFile, target.name + ".part")
        downloaded.delete()
        unpacked.delete()
        try {
            downloadVerified(downloadPath, downloaded, downloadSize, downloadSha)
            val input = if (gzip != null) {
                GZIPInputStream(downloaded.inputStream().buffered())
            } else {
                downloaded.inputStream().buffered()
            }
            val digest = MessageDigest.getInstance("SHA-256")
            var written = 0L
            input.use { source ->
                unpacked.outputStream().buffered().use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        written += count
                        check(written <= rawSize) { "Unpacked Kitten Mini data exceeded its expected size: $relative." }
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                    }
                }
            }
            val actualSha = digest.digest().toHex()
            check(written == rawSize && actualSha == rawSha) {
                "Kitten Mini language data failed SHA-256 validation: $relative."
            }
            check(unpacked.renameTo(target)) { "Could not install Kitten Mini language data: $relative." }
        } finally {
            downloaded.delete()
            unpacked.delete()
        }
    }

    private fun downloadVerified(
        relative: String,
        target: File,
        expectedSize: Long,
        expectedSha: String
    ) {
        check(expectedSize in 1L..MAX_FILE_BYTES) {
            "Kitten Mini language data size is outside the allowed range: $relative."
        }
        val connection = (URL(repositoryUrl + relative + "?download=true")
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
            check(declared < 0L || declared == expectedSize) {
                "Unexpected transfer size for Kitten Mini data: $relative."
            }
            val digest = MessageDigest.getInstance("SHA-256")
            var received = 0L
            connection.inputStream.buffered().use { input ->
                target.outputStream().buffered().use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        received += count
                        check(received <= expectedSize) {
                            "Kitten Mini language data exceeded its expected size: $relative."
                        }
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                    }
                }
            }
            check(received == expectedSize && digest.digest().toHex() == expectedSha) {
                "Kitten Mini language data download failed integrity validation: $relative."
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(32 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().toHex()
    }

    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(it) }

    private data class LanguageFiles(val voice: String, val dictionary: String)

    private companion object {
        const val MAX_FILE_BYTES = 12L * 1024L * 1024L
        const val MAX_MANIFEST_BYTES = 2 * 1024 * 1024
        val BASE_FILES = listOf("phontab", "phonindex", "phondata", "intonations")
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
