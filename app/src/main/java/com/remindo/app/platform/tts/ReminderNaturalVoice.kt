package com.remindo.app.platform.tts

import android.content.Context
import com.remindo.app.platform.tts.neural.NaturalVoiceAudio
import com.remindo.app.platform.tts.neural.NaturalVoiceConfig
import com.remindo.app.platform.tts.neural.NaturalVoiceModelState
import com.remindo.app.platform.tts.neural.NaturalVoiceRuntime
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Process-wide Kokoro runtime shared by all reminder connections.
 *
 * The model is never downloaded here. If the user has not installed it from
 * Settings > Voice, initialize() returns false and reminder speech uses Android TTS.
 */
internal object ReminderNaturalVoice {
    private val runtimeMutex = Mutex()
    @Volatile private var runtime: NaturalVoiceRuntime? = null

    suspend fun initialize(context: Context): Boolean = runtimeMutex.withLock {
        if (runtime != null) return@withLock true

        val candidate = NaturalVoiceRuntime(context.applicationContext)
        return@withLock when (val state = candidate.engine.initialize()) {
            is NaturalVoiceModelState.Ready -> {
                runtime = candidate
                true
            }
            else -> {
                candidate.release()
                false
            }
        }
    }

    suspend fun synthesize(text: String): NaturalVoiceAudio = runtimeMutex.withLock {
        val active = checkNotNull(runtime) {
            "Kokoro natural voice has not been initialized"
        }
        active.engine.synthesize(text, NaturalVoiceConfig())
    }

    fun play(
        audio: NaturalVoiceAudio,
        onCompleted: () -> Unit,
        onError: (Throwable) -> Unit
    ) {
        runtime?.playback?.play(audio, onCompleted, onError)
            ?: onError(IllegalStateException("Kokoro playback is not initialized"))
    }

    fun stop() {
        runtime?.playback?.stop()
    }
}
