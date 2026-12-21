package com.remindo.app.platform.tts.neural

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/** Plays neural model float32 PCM through Android AudioTrack. */
class AudioTrackNaturalVoicePlayback : NaturalVoicePlayback {
    private val executor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "remindo-natural-voice-playback")
    }
    @Volatile private var activeTrack: AudioTrack? = null
    @Volatile private var released = false

    override fun play(
        audio: NaturalVoiceAudio,
        onCompleted: () -> Unit,
        onError: (Throwable) -> Unit
    ) {
        if (released) {
            onError(IllegalStateException("Natural voice playback has been released"))
            return
        }
        stop()
        executor.execute {
            var track: AudioTrack? = null
            try {
                val bufferBytes = audio.samples.size * java.lang.Float.BYTES
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                            .setSampleRate(audio.sampleRateHz)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                check(track.state == AudioTrack.STATE_INITIALIZED) {
                    "Android could not initialize the natural voice audio track"
                }
                activeTrack = track
                val written = track.write(
                    audio.samples,
                    0,
                    audio.samples.size,
                    AudioTrack.WRITE_BLOCKING
                )
                check(written == audio.samples.size) { "Could not queue all natural voice audio samples" }

                track.setNotificationMarkerPosition(audio.samples.size)
                track.setPlaybackPositionUpdateListener(
                    object : AudioTrack.OnPlaybackPositionUpdateListener {
                        override fun onMarkerReached(audioTrack: AudioTrack) {
                            if (activeTrack === audioTrack) activeTrack = null
                            audioTrack.release()
                            onCompleted()
                        }

                        override fun onPeriodicNotification(audioTrack: AudioTrack) = Unit
                    }
                )
                track.play()
            } catch (error: Throwable) {
                if (activeTrack === track) activeTrack = null
                runCatching { track?.release() }
                onError(error)
            }
        }
    }

    override fun stop() {
        val track = activeTrack ?: return
        activeTrack = null
        runCatching {
            track.pause()
            track.flush()
            track.release()
        }
    }

    override fun release() {
        if (released) return
        released = true
        stop()
        executor.shutdownNow()
    }
}
