package com.remindo.app.platform.speech.mithi

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Plays Mithi's native 24 kHz mono float PCM without invoking Android TextToSpeech. */
class MithiEdgePreviewPlayer {
    private val activeTrack = AtomicReference<AudioTrack?>(null)

    suspend fun play(samples: FloatArray) = withContext(Dispatchers.IO) {
        require(samples.isNotEmpty()) { "Mithi returned an empty audio preview." }
        stop()
        val pcm = ShortArray(samples.size) { index ->
            (samples[index].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
        val minimum = AudioTrack.getMinBufferSize(
            SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        check(minimum > 0) { "This device cannot initialize 24 kHz audio playback." }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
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
            while (offset < pcm.size) {
                check(activeTrack.get() === track) { "Preview playback was stopped." }
                val count = minOf(2048, pcm.size - offset)
                val written = track.write(pcm, offset, count, AudioTrack.WRITE_BLOCKING)
                check(written > 0) { "AudioTrack failed while playing the Mithi preview." }
                offset += written
            }
            while (activeTrack.get() === track && track.playbackHeadPosition.toLong() < pcm.size.toLong()) {
                Thread.sleep(12)
            }
            check(activeTrack.get() === track) { "Preview playback was stopped." }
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

    companion object { private const val SAMPLE_RATE = 24000 }
}
