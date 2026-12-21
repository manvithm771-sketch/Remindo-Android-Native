package com.remindo.app.platform.tts.neural

import java.io.File

/**
 * Local-only access to neural model files.
 *
 * Implementations must resolve models from app-managed local storage and must
 * not perform network requests or silently fetch model assets.
 */
interface NaturalVoiceModelStore {
    suspend fun findInstalledModel(modelId: String): File?
    suspend fun listInstalledModelIds(): List<String>
}
