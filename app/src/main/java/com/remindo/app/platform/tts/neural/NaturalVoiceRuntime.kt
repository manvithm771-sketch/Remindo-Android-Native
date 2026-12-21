package com.remindo.app.platform.tts.neural

import android.content.Context

/** Small composition root for the offline natural voice feature. */
class NaturalVoiceRuntime(context: Context) {
    private val modelStore = FileNaturalVoiceModelStore(context.applicationContext)

    val modelDownloader = NaturalVoiceModelDownloader(modelStore)
    val engine: NaturalVoiceEngine = KokoroNaturalVoiceEngine(
        MediaPipeKokoroProvider(context.applicationContext, modelStore)
    )
    val playback: NaturalVoicePlayback = AudioTrackNaturalVoicePlayback()

    fun release() {
        engine.release()
        playback.release()
    }
}
