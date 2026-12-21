package com.remindo.app.platform.tts.neural

import android.content.Context
import java.io.File

/** Stores the neural model inside private app storage. */
class FileNaturalVoiceModelStore(context: Context) : NaturalVoiceModelStore {
    private val modelDirectory = File(context.applicationContext.filesDir, "natural_voice")

    override suspend fun findInstalledModel(modelId: String): File? {
        val fileName = modelFileName(modelId)
        return File(modelDirectory, fileName).takeIf { it.isFile && it.length() >= MIN_MODEL_BYTES }
    }

    override suspend fun listInstalledModelIds(): List<String> =
        SUPPORTED_MODELS.keys.filter { modelId ->
            File(modelDirectory, modelFileName(modelId)).let {
                it.isFile && it.length() >= MIN_MODEL_BYTES
            }
        }

    internal fun destinationFor(modelId: String): File {
        require(modelId in SUPPORTED_MODELS) { "Unsupported natural voice model: $modelId" }
        if (!modelDirectory.exists() && !modelDirectory.mkdirs()) {
            error("Could not create natural voice model directory")
        }
        return File(modelDirectory, modelFileName(modelId))
    }

    private fun modelFileName(modelId: String): String =
        SUPPORTED_MODELS[modelId] ?: error("Unsupported natural voice model: $modelId")

    companion object {
        const val KOKORO_82M_CPU = "kokoro_82m_cpu"
        const val KOKORO_MODEL_FILE = "kokoro_int8_fp16.litertlm"
        const val MIN_MODEL_BYTES = 200L * 1024L * 1024L

        private val SUPPORTED_MODELS = mapOf(
            KOKORO_82M_CPU to KOKORO_MODEL_FILE
        )
    }
}
