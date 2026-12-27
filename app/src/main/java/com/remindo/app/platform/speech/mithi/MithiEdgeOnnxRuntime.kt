package com.remindo.app.platform.speech.mithi

import android.content.Context
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.GZIPInputStream

/**
 * Owns the five Mithi Edge ONNX sessions and expands the verified compressed
 * graph assets into app cache. It intentionally does not fall back to Android TTS.
 */
class MithiEdgeOnnxRuntime(context: Context) : AutoCloseable {
    private val app = context.applicationContext
    private val downloader = MithiEdgePackDownloader(app)
    private val expanded = File(app.cacheDir, "mithi-edge-expanded")
    private val environment = OrtEnvironment.getEnvironment()
    private val sessions = linkedMapOf<String, OrtSession>()

    val isLoaded: Boolean get() = sessions.size == GRAPH_NAMES.size
    val graphNames: Set<String> get() = sessions.keys.toSet()

    suspend fun load(): Unit = withContext(Dispatchers.IO) {
        check(downloader.isInstalled()) { "Mithi v1 Edge voice pack is not installed or failed integrity verification." }
        check(!isLoaded) { "Mithi v1 Edge runtime is already loaded." }
        expanded.mkdirs()
        try {
            val source = downloader.modelDirectory()
            val required = listOf(
                "onnx/bert.onnx.gz", "onnx/reader.onnx.gz", "onnx/writer_mem.onnx.gz",
                "onnx/writer_kv.onnx.gz", "onnx/decoder.onnx.gz",
                "onnx/depth.bin.gz", "onnx/old2new.npy.gz", "onnx/spiece.model.gz"
            )
            required.forEach { relative ->
                val input = File(source, relative)
                check(input.isFile) { "Missing Mithi model component: " + relative }
                val outputName = relative.substringAfterLast('/').removeSuffix(".gz")
                val output = File(expanded, outputName)
                if (!output.isFile || output.length() == 0L) {
                    val temp = File(expanded, outputName + ".part")
                    temp.delete()
                    GZIPInputStream(input.inputStream().buffered()).use { gzip ->
                        temp.outputStream().buffered().use { out -> gzip.copyTo(out) }
                    }
                    check(temp.length() > 0L && temp.renameTo(output)) { "Could not expand " + relative }
                }
            }
            File(source, "onnx/depth.json").copyTo(File(expanded, "depth.json"), overwrite = true)
            File(source, "onnx/mithi.json").copyTo(File(expanded, "mithi.json"), overwrite = true)
            File(source, "onnx/voices.json").copyTo(File(expanded, "voices.json"), overwrite = true)
            File(source, "config.json").copyTo(File(expanded, "config.json"), overwrite = true)

            OrtSession.SessionOptions().use { options ->
                options.setIntraOpNumThreads(minOf(4, Runtime.getRuntime().availableProcessors()))
                // Mithi Edge's QLinear graph path is validated with optimizations disabled.
                options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.NO_OPT)
                GRAPH_NAMES.forEach { name ->
                    val graph = File(expanded, "$name.onnx")
                    check(graph.isFile && graph.length() > 0L) { "Expanded graph missing: $name" }
                    sessions[name] = environment.createSession(graph.absolutePath, options)
                }
            }
        } catch (failure: Throwable) {
            close()
            throw failure
        }
    }

    fun modelDataDirectory(): File = expanded

    fun session(name: String): OrtSession =
        sessions[name] ?: error("Mithi ONNX graph is not loaded: " + name)

    override fun close() {
        sessions.values.forEach { runCatching { it.close() } }
        sessions.clear()
    }

    companion object {
        private val GRAPH_NAMES = listOf("bert", "reader", "writer_mem", "writer_kv", "decoder")
    }
}