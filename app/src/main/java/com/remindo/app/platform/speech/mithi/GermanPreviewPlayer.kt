package com.remindo.app.platform.speech.mithi

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Plays 16-bit mono PCM returned by the independent German eSpeak-NG engine. */
class GermanPreviewPlayer {
    private val activeTrack = AtomicReference<AudioTrack?>(null)

    suspend fun play(samples: ShortArray, sampleRate: Int) = withContext(Dispatchers.IO) {
        require(samples.isNotEmpty()) { "German engine returned empty audio." }
        require(sampleRate in 8000..48000) { "Unsupported German audio sample rate: $sampleRate" }
        stop()
        val minimum = AudioTrack.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        check(minimum > 0) { "This device cannot initialize German audio playback." }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minimum * 2, 8192))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        activeTrack.set(track)
        try {
            track.play()
            var offset = 0
            while (offset < samples.size) {
                check(activeTrack.get() === track) { "German preview playback was stopped." }
                val count = minOf(2048, samples.size - offset)
                val written = track.write(samples, offset, count, AudioTrack.WRITE_BLOCKING)
                check(written > 0) { "AudioTrack failed while playing German audio." }
                offset += written
            }
            while (activeTrack.get() === track && track.playbackHeadPosition.toLong() < samples.size.toLong()) {
                Thread.sleep(12)
            }
            check(activeTrack.get() === track) { "German preview playback was stopped." }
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
