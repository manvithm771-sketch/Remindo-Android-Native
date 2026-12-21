package com.remindo.app.platform.tts

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Uses the downloaded Kokoro neural model for reminder announcements.
 * Android TTS remains initialized as a fallback if Kokoro is unavailable.
 */
class ReminderSpeechController(context: Context) {
    companion object {
        private const val TAG = "ReminderTelecomTest"
    }

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(AudioManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val speechScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var reminderTts: TextToSpeech? = null
    private var fallbackTtsEngine: TextToSpeech? = null
    private var reminderTtsReady = false
    @Volatile private var neuralVoiceReady = false
    @Volatile private var neuralInitializationFinished = false
    @Volatile private var released = false
    private var preparationCallback: (() -> Unit)? = null
    private var previousAnnouncementVolume: Int? = null
    private var announcementAudioFocus: AudioFocusRequest? = null

    fun prepare(onReady: () -> Unit) {
        if (released) return
        preparationCallback = onReady

        // Keep Android TTS ready as a fallback even when Kokoro is installed.
        ReminderTtsPreloader.prepare(
            appContext,
            onReady = { engine -> attachReminderTts(engine) },
            onFailure = {
                Log.e(TAG, "Shared Android TTS initialization failed; creating a connection-local fallback")
                initializeFallbackReminderTts()
            }
        )

        // Initialize only an installed model. Reminder delivery never downloads 295 MB.
        speechScope.launch(Dispatchers.IO) {
            neuralVoiceReady = try {
                ReminderNaturalVoice.initialize(appContext)
            } catch (error: Exception) {
                Log.w(TAG, "Kokoro unavailable; Android TTS will be used", error)
                false
            }
            neuralInitializationFinished = true
            Log.i(TAG, "Kokoro initialization finished; ready=$neuralVoiceReady")
            completePreparationIfReady()
        }
    }

    private fun completePreparationIfReady() {
        if (released || !neuralInitializationFinished || (!neuralVoiceReady && !reminderTtsReady)) return
        mainHandler.post {
            if (released || (!neuralVoiceReady && !reminderTtsReady)) return@post
            val callback = preparationCallback ?: return@post
            preparationCallback = null
            callback()
        }
    }

    private fun initializeFallbackReminderTts() {
        if (released) return
        try {
            TextToSpeech(appContext) { status ->
                if (released) return@TextToSpeech
                if (status != TextToSpeech.SUCCESS) {
                    Log.e(TAG, "Connection-local Android TTS fallback failed: status=$status")
                    return@TextToSpeech
                }
                val fallback = fallbackTtsEngine ?: run {
                    Log.e(TAG, "Connection-local Android TTS fallback was not retained")
                    return@TextToSpeech
                }
                try {
                    fallback.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setLegacyStreamType(AudioManager.STREAM_MUSIC)
                            .build()
                    )
                    val languageResult = fallback.setLanguage(Locale("en", "IN"))
                    if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
                        languageResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) fallback.setLanguage(Locale.ENGLISH)
                    fallback.setPitch(0.88f)
                    fallback.setSpeechRate(0.96f)
                    attachReminderTts(fallback)
                    Log.i(TAG, "Connection-local Android TTS fallback is ready")
                } catch (error: Exception) {
                    Log.e(TAG, "Could not configure Android TTS fallback", error)
                }
            }.also { fallbackTtsEngine = it }
        } catch (error: Exception) {
            Log.e(TAG, "Could not create Android TTS fallback", error)
        }
    }

    private fun attachReminderTts(engine: TextToSpeech) {
        if (released) {
            if (engine === fallbackTtsEngine) engine.shutdown()
            return
        }
        reminderTts = engine
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                Log.i(TAG, "Android TTS fallback playback started")
            }
            override fun onDone(utteranceId: String?) {
                Log.i(TAG, "Android TTS fallback playback completed")
                restoreCallVolume()
            }
            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                Log.w(TAG, "Android TTS fallback playback stopped; interrupted=$interrupted")
                restoreCallVolume()
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                Log.e(TAG, "Android TTS fallback playback failed")
                restoreCallVolume()
            }
            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.e(TAG, "Android TTS fallback playback failed: error=$errorCode")
                restoreCallVolume()
            }
        })
        reminderTtsReady = true
        completePreparationIfReady()
    }

    fun speak(spokenText: String): Boolean {
        if (released || (!neuralVoiceReady && !reminderTtsReady) || spokenText.isBlank()) return false
        raiseCallVolumeForAnnouncement()

        if (!neuralVoiceReady) {
            return speakWithAndroidFallback(spokenText, volumeAlreadyRaised = true)
        }

        Log.i(TAG, "Generating Kokoro reminder speech; textLength=\${spokenText.length}")
        speechScope.launch(Dispatchers.IO) {
            try {
                val audio = ReminderNaturalVoice.synthesize(spokenText)
                if (released) return@launch
                ReminderNaturalVoice.play(
                    audio = audio,
                    onCompleted = { restoreCallVolume() },
                    onError = { error ->
                        Log.e(TAG, "Kokoro playback failed; using Android TTS fallback", error)
                        if (!released) mainHandler.post { speakWithAndroidFallback(spokenText, volumeAlreadyRaised = true) }
                    }
                )
            } catch (error: Exception) {
                Log.e(TAG, "Kokoro synthesis failed; using Android TTS fallback", error)
                if (!released) mainHandler.post { speakWithAndroidFallback(spokenText, volumeAlreadyRaised = true) }
            }
        }
        return true
    }

    private fun speakWithAndroidFallback(spokenText: String, volumeAlreadyRaised: Boolean): Boolean {
        if (released || !reminderTtsReady || spokenText.isBlank()) return false
        val engine = reminderTts ?: return false
        if (!volumeAlreadyRaised) raiseCallVolumeForAnnouncement()
        val result = engine.speak(
            spokenText,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "remindo-reminder-\${System.currentTimeMillis()}"
        )
        if (result == TextToSpeech.ERROR) {
            Log.e(TAG, "Android TTS fallback rejected reminder announcement")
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
            Log.i(TAG, "Telecom audio mode=\${audioManager.mode}; raised media volume to $maximum")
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
        speechScope.cancel()
        mainHandler.removeCallbacksAndMessages(null)
        ReminderNaturalVoice.stop()
        reminderTts?.stop()
        reminderTts = null
        fallbackTtsEngine?.shutdown()
        fallbackTtsEngine = null
        reminderTtsReady = false
        preparationCallback = null
        restoreCallVolume()
    }
}
