package com.remindo.app.platform.tts.neural

import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * One-time model installer. The downloaded model runs fully offline afterward.
 * The URL is pinned to the official LiteRT Community Hugging Face repository.
 */
class NaturalVoiceModelDownloader(
    private val modelStore: FileNaturalVoiceModelStore
) {
    suspend fun downloadKokoro(
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): File = withContext(Dispatchers.IO) {
        val destination = modelStore.destinationFor(FileNaturalVoiceModelStore.KOKORO_82M_CPU)
        if (destination.isFile && destination.length() >= FileNaturalVoiceModelStore.MIN_MODEL_BYTES) {
            return@withContext destination
        }

        val temporary = File(destination.parentFile, "${destination.name}.download")
        val connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            requestMethod = "GET"
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Remindo-Android")
        }

        try {
            connection.connect()
            check(connection.responseCode == HttpURLConnection.HTTP_OK) {
                "Model download failed with HTTP ${connection.responseCode}"
            }
            val totalBytes = connection.contentLengthLong
            if (totalBytes > 0L) {
                check(totalBytes >= FileNaturalVoiceModelStore.MIN_MODEL_BYTES) {
                    "Downloaded model is smaller than the expected Kokoro model"
                }
            }

            var downloaded = 0L
            BufferedInputStream(connection.inputStream).use { input ->
                FileOutputStream(temporary).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE * 16)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        downloaded += count
                        onProgress(downloaded, totalBytes)
                    }
                    output.fd.sync()
                }
            }

            check(downloaded >= FileNaturalVoiceModelStore.MIN_MODEL_BYTES) {
                "Kokoro model download is incomplete"
            }
            if (destination.exists() && !destination.delete()) {
                error("Could not replace an incomplete voice model")
            }
            check(temporary.renameTo(destination)) {
                "Could not install the downloaded Kokoro model"
            }
            destination
        } catch (error: Throwable) {
            temporary.delete()
            throw error
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val MODEL_URL =
            "https://huggingface.co/litert-community/Kokoro-82M/resolve/main/kokoro_int8_fp16.litertlm"
        private const val CONNECT_TIMEOUT_MS = 30_000
        private const val READ_TIMEOUT_MS = 60_000
    }
}
