package com.remindo.app.platform.speech.kitten

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Plays Kitten Mini 24 kHz mono PCM and supports immediate cancellation. */
class KittenMiniAudioPlayer {
    private val activeTrack = AtomicReference<AudioTrack?>(null)

    suspend fun play(samples: FloatArray) = withContext(Dispatchers.IO) {
        require(samples.isNotEmpty()) { "Kitten Mini generated empty audio." }
        stop()
        val pcm = ShortArray(samples.size) { i ->
            (samples[i].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
        val minimum = AudioTrack.getMinBufferSize(
            KittenMiniCatalog.SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        check(minimum > 0) { "The device does not support Kitten Mini audio playback." }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(KittenMiniCatalog.SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minimum * 2, 8192))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        check(track.state == AudioTrack.STATE_INITIALIZED) {
            track.release()
            "Could not initialize Kitten Mini audio output."
        }
        activeTrack.set(track)
        try {
            track.play()
            var offset = 0
            while (offset < pcm.size) {
                check(activeTrack.get() === track) { "Kitten Mini playback was stopped." }
                val written = track.write(
                    pcm, offset, minOf(2048, pcm.size - offset), AudioTrack.WRITE_BLOCKING
                )
                check(written > 0) { "Kitten Mini audio output failed." }
                offset += written
            }
            while (activeTrack.get() === track &&
                track.playbackHeadPosition.toLong() < pcm.size.toLong()
            ) {
                Thread.sleep(12)
            }
            check(activeTrack.get() === track) { "Kitten Mini playback was stopped." }
        } finally {
            activeTrack.compareAndSet(track, null)
            runCatching { if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop() }
            track.release()
        }
    }

    fun stop() {
        activeTrack.getAndSet(null)?.let { track ->
            runCatching { if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop() }
            runCatching { track.release() }
        }
    }
}
