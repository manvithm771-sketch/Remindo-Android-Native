package com.remindo.app.platform.speech.mithi

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** Downloads model files to private storage; SHA-256 and byte length are checked before atomic install. */
class MithiEdgePackDownloader(context: Context) {
    private val app = context.applicationContext
    private val root = File(app.filesDir, "speech/mithi-v1-edge")
    fun isInstalled(): Boolean = File(root, ".complete").isFile &&
        MithiEdgeCatalog.parts.all { part ->
            File(root, part.path).let { file ->
                file.isFile && file.length() == part.bytes && runCatching { sha256(file) == part.sha256 }.getOrDefault(false)
            }
        }

    /** Copies the build-verified model pack bundled in the APK into private app storage. */
    suspend fun installBundledAssets() = withContext(Dispatchers.IO) {
        if (isInstalled()) return@withContext true
        root.mkdirs()
        for (part in MithiEdgeCatalog.parts) {
            val target = File(root, part.path)
            target.parentFile?.mkdirs()
            if (target.isFile && target.length() == part.bytes && sha256(target) == part.sha256) continue
            val temporary = File(target.parentFile, target.name + ".part")
            temporary.delete()
            try {
                val bundledPath = if (part.path.endsWith(".gz")) {
                    "mithi-v1-edge/" + part.path.removeSuffix(".gz") + ".gzasset"
                } else {
                    "mithi-v1-edge/" + part.path
                }
                app.assets.open(bundledPath).use { input ->
                    temporary.outputStream().buffered().use { output -> input.copyTo(output) }
                }
                check(temporary.length() == part.bytes) { "Bundled Mithi asset length mismatch: " + part.path }
                check(sha256(temporary) == part.sha256) { "Bundled Mithi asset SHA-256 mismatch: " + part.path }
                target.delete()
                check(temporary.renameTo(target)) { "Could not install bundled Mithi asset: " + part.path }
            } finally {
                temporary.delete()
            }
        }
        File(root, ".complete").writeText("revision=" + MithiEdgeCatalog.REVISION + "\nbundled=true")
        check(isInstalled()) { "Bundled Mithi voice pack did not pass final integrity verification." }
        true
    }

    suspend fun download(onProgress: (Long, Long) -> Unit = { _, _ -> }) = withContext(Dispatchers.IO) {
        root.mkdirs()
        var completed = 0L
        for (part in MithiEdgeCatalog.parts) {
            val target = File(root, part.path)
            target.parentFile?.mkdirs()
            if (target.isFile && target.length() == part.bytes && sha256(target) == part.sha256) {
                completed += part.bytes
                onProgress(completed, MithiEdgeCatalog.totalBytes)
                continue
            }
            target.delete()
            val temp = File(target.parentFile, target.name + ".part")
            temp.delete()
            val connection = (URL(MithiEdgeCatalog.BASE_URL + part.path).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20000
                readTimeout = 60000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Remindo-Android")
            }
            try {
                connection.connect()
                check(connection.responseCode in 200..299) { "Model download HTTP " + connection.responseCode + " for " + part.path }
                connection.inputStream.use { input ->
                    temp.outputStream().buffered().use { output ->
                        val buffer = ByteArray(65536)
                        var count = 0L
                        while (true) {
                            val n = input.read(buffer)
                            if (n < 0) break
                            count += n
                            check(count <= part.bytes) { "Unexpected model file length: " + part.path }
                            output.write(buffer, 0, n)
                        }
                        output.flush()
                        check(count == part.bytes) { "Incomplete model file: " + part.path }
                    }
                }
                check(sha256(temp) == part.sha256) { "Model SHA-256 mismatch: " + part.path }
                check(temp.renameTo(target)) { "Could not install model file: " + part.path }
            } finally {
                connection.disconnect()
                temp.delete()
            }
            completed += part.bytes
            onProgress(completed, MithiEdgeCatalog.totalBytes)
        }
        File(root, ".complete").writeText("revision=" + MithiEdgeCatalog.REVISION)
        true
    }

    fun modelDirectory(): File = root
    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(65536)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}