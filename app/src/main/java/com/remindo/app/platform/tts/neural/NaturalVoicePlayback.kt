package com.remindo.app.platform.tts.neural

/** Plays synthesized audio without depending on the synthesis provider. */
interface NaturalVoicePlayback {
    fun play(audio: NaturalVoiceAudio, onCompleted: () -> Unit = {}, onError: (Throwable) -> Unit = {})
    fun stop()
    fun release()
}
