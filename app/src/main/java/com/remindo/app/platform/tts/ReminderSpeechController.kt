package com.remindo.app.platform.tts

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

/**
 * Speaks reminder announcements using Android's installed text-to-speech engine.
 * No neural model or additional voice download is required by Remindo.
 */
class ReminderSpeechController(context: Context) {
    companion object {
        private const val TAG = "ReminderTelecomTest"
    }

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(AudioManager::class.java)
    private var reminderTts: TextToSpeech? = null
    @Volatile private var reminderTtsReady = false
    @Volatile private var released = false
    private var preparationCallback: (() -> Unit)? = null
    private var previousAnnouncementVolume: Int? = null
    private var announcementAudioFocus: AudioFocusRequest? = null

    fun prepare(onReady: () -> Unit) {
        if (released) return
        preparationCallback = onReady
        ReminderTtsPreloader.prepare(
            appContext,
            onReady = { engine -> attachReminderTts(engine) },
            onFailure = { error ->
                Log.e(TAG, "Shared Android TTS initialization failed", error)
            }
        )
    }

    private fun attachReminderTts(engine: TextToSpeech) {
        if (released) return
        reminderTts = engine
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                Log.i(TAG, "Android TTS reminder playback started")
            }

            override fun onDone(utteranceId: String?) {
                Log.i(TAG, "Android TTS reminder playback completed")
                restoreCallVolume()
            }

            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                Log.w(TAG, "Android TTS reminder playback stopped; interrupted=$interrupted")
                restoreCallVolume()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                Log.e(TAG, "Android TTS reminder playback failed")
                restoreCallVolume()
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.e(TAG, "Android TTS reminder playback failed: error=$errorCode")
                restoreCallVolume()
            }
        })
        reminderTtsReady = true
        val callback = preparationCallback
        preparationCallback = null
        callback?.invoke()
    }

    fun speak(spokenText: String): Boolean {
        if (released || !reminderTtsReady || spokenText.isBlank()) return false
        val engine = reminderTts ?: return false
        raiseCallVolumeForAnnouncement()
        val result = engine.speak(
            spokenText,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "remindo-reminder-${System.currentTimeMillis()}"
        )
        if (result == TextToSpeech.ERROR) {
            Log.e(TAG, "Android TTS rejected reminder announcement")
            restoreCallVolume()
            return false
        }
        return true
    }

    private fun raiseCallVolumeForAnnouncement() {
        try {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attributes)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener { change ->
                    Log.i(TAG, "Reminder speech audio focus changed: $change")
                }
                .build()
            announcementAudioFocus = focusRequest
            val focusResult = audioManager.requestAudioFocus(focusRequest)
            Log.i(TAG, "Reminder speech audio focus request result=$focusResult")
            if (previousAnnouncementVolume == null) {
                previousAnnouncementVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            }
            val maximum = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maximum, 0)
            Log.i(TAG, "Telecom audio mode=${audioManager.mode}; raised media volume to $maximum")
        } catch (error: Exception) {
            Log.w(TAG, "Could not raise in-call volume; using current phone volume", error)
        }
    }

    private fun restoreCallVolume() {
        val previous = previousAnnouncementVolume ?: return
        try {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, previous, 0)
            Log.i(TAG, "Restored previous call volume")
        } catch (error: Exception) {
            Log.w(TAG, "Could not restore previous call volume", error)
        } finally {
            previousAnnouncementVolume = null
            announcementAudioFocus?.let { audioManager.abandonAudioFocusRequest(it) }
            announcementAudioFocus = null
        }
    }

    fun release() {
        if (released) return
        released = true
        reminderTts?.stop()
        reminderTts = null
        reminderTtsReady = false
        preparationCallback = null
        restoreCallVolume()
    }
}
