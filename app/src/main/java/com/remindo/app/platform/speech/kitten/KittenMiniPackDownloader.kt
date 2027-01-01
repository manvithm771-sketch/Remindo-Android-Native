package com.remindo.app.platform.speech.kitten

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * On-demand, resumeless, atomic Kitten Mini asset installer.
 *
 * Only the shared 47.5 MB INT4 graph and the selected language's voice pack
 * are fetched. Other language voice packs are not downloaded until selected.
 * Every transfer is bounded, written to a temporary file and atomically
 * renamed only after its HTTP length checks pass.
 */
class KittenMiniPackDownloader(context: Context) {
    private val app = context.applicationContext
    private val root = File(app.filesDir, "speech/kitten-tts-2-mini")
    private val baseUrl =
        "https://huggingface.co/${KittenMiniCatalog.MODEL_ID}/resolve/${KittenMiniCatalog.REVISION}/"

    data class Progress(
        val fileName: String,
        val downloadedBytes: Long,
        val totalBytes: Long
    )

    fun isInstalled(languageCode: String): Boolean {
        val language = KittenMiniCatalog.language(languageCode)
        val marker = File(root, ".complete-${language.code}")
        if (!marker.isFile) return false
        val recorded = marker.readLines().mapNotNull { line ->
            val separator = line.indexOf('=')
            if (separator <= 0) null else line.substring(0, separator) to line.substring(separator + 1)
        }.toMap()
        val model = File(root, KittenMiniCatalog.MODEL_FILE)
        val voice = File(root, language.voicePackFile)
        return validFile(KittenMiniCatalog.MODEL_FILE, MIN_MODEL_BYTES, MAX_MODEL_BYTES) &&
            validFile(KittenMiniCatalog.CONFIG_FILE, MIN_CONFIG_BYTES, MAX_CONFIG_BYTES) &&
            validFile(KittenMiniCatalog.VOCAB_FILE, MIN_VOCAB_BYTES, MAX_VOCAB_BYTES) &&
            validFile(language.voicePackFile, MIN_VOICE_BYTES, MAX_VOICE_BYTES) &&
            recorded["modelSha256"] == sha256(model) &&
            recorded["voiceSha256"] == sha256(voice)
    }

    suspend fun install(
        languageCode: String,
        onProgress: (Progress) -> Unit = {}
    ) = withContext(Dispatchers.IO) {
        val language = KittenMiniCatalog.language(languageCode)
        check(!isInstalled(language.code)) { "Kitten Mini assets for ${language.name} are already installed." }
        check(root.mkdirs() || root.isDirectory) { "Could not create Kitten Mini model directory." }
        val previousMarker = File(root, ".complete-${language.code}")
        if (previousMarker.exists()) {
            previousMarker.delete()
            listOf(
                KittenMiniCatalog.CONFIG_FILE,
                KittenMiniCatalog.VOCAB_FILE,
                KittenMiniCatalog.MODEL_FILE,
                language.voicePackFile
            ).forEach { File(root, it).delete() }
        }

        downloadIfMissing(
            KittenMiniCatalog.CONFIG_FILE, MIN_CONFIG_BYTES, MAX_CONFIG_BYTES, onProgress
        )
        downloadIfMissing(
            KittenMiniCatalog.VOCAB_FILE, MIN_VOCAB_BYTES, MAX_VOCAB_BYTES, onProgress
        )
        downloadIfMissing(
            KittenMiniCatalog.MODEL_FILE, MIN_MODEL_BYTES, MAX_MODEL_BYTES, onProgress
        )
        downloadIfMissing(
            language.voicePackFile, MIN_VOICE_BYTES, MAX_VOICE_BYTES, onProgress
        )

        val marker = File(root, ".complete-${language.code}")
        marker.writeText(
            "model=${KittenMiniCatalog.MODEL_ID}\n" +
                "revision=${KittenMiniCatalog.REVISION}\n" +
                "weights=int4\nlanguage=${language.code}\n" +
                "modelSha256=${sha256(File(root, KittenMiniCatalog.MODEL_FILE))}\n" +
                "voiceSha256=${sha256(File(root, language.voicePackFile))}\n"
        )
        check(isInstalled(language.code)) {
            "Kitten Mini assets failed final installation validation."
        }
        true
    }

    fun modelDirectory(): File = root
    fun modelFile(): File = File(root, KittenMiniCatalog.MODEL_FILE)
    fun configFile(): File = File(root, KittenMiniCatalog.CONFIG_FILE)
    fun vocabFile(): File = File(root, KittenMiniCatalog.VOCAB_FILE)
    fun voicePackFile(languageCode: String): File =
        File(root, KittenMiniCatalog.language(languageCode).voicePackFile)

    private suspend fun downloadIfMissing(
        name: String,
        minBytes: Long,
        maxBytes: Long,
        onProgress: (Progress) -> Unit
    ) {
        val target = File(root, name)
        if (target.isFile && target.length() in minBytes..maxBytes) return
        target.delete()
        val temporary = File(root, "$name.part")
        temporary.delete()
        val connection = (URL(baseUrl + name + "?download=true").openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 120_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Remindo-Android")
        }
        try {
            connection.connect()
            check(connection.responseCode in 200..299) {
                "Kitten Mini download failed (HTTP ${connection.responseCode}) for $name."
            }
            val declaredLength = connection.contentLengthLong
            check(declaredLength < 0L || declaredLength in minBytes..maxBytes) {
                "Unexpected Kitten Mini file size for $name."
            }
            var received = 0L
            connection.inputStream.buffered().use { input ->
                temporary.outputStream().buffered().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        received += count
                        check(received <= maxBytes) { "Kitten Mini file exceeded the size limit: $name." }
                        output.write(buffer, 0, count)
                        onProgress(Progress(name, received, declaredLength.coerceAtLeast(0L)))
                    }
                    output.flush()
                }
            }
            check(received in minBytes..maxBytes) { "Incomplete or invalid Kitten Mini file: $name." }
            check(declaredLength < 0L || received == declaredLength) {
                "Kitten Mini transfer length mismatch for $name."
            }
            check(temporary.renameTo(target)) { "Could not install Kitten Mini file: $name." }
        } finally {
            connection.disconnect()
            temporary.delete()
        }
    }

    private fun validFile(name: String, minBytes: Long, maxBytes: Long): Boolean =
        File(root, name).let { it.isFile && it.length() in minBytes..maxBytes }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val MIN_CONFIG_BYTES = 8_000L
        const val MAX_CONFIG_BYTES = 64_000L
        const val MIN_VOCAB_BYTES = 500L
        const val MAX_VOCAB_BYTES = 16_000L
        const val MIN_MODEL_BYTES = 45_000_000L
        const val MAX_MODEL_BYTES = 52_000_000L
        const val MIN_VOICE_BYTES = 500_000L
        const val MAX_VOICE_BYTES = 8_000_000L
    }
}
