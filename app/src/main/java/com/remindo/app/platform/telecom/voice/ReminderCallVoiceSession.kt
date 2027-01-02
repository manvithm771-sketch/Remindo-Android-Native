package com.remindo.app.platform.telecom.voice

import android.Manifest
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.core.content.ContextCompat
import com.remindo.app.domain.reminder.repository.ReminderRepository
import com.remindo.app.platform.speech.kitten.KittenMiniAudioPlayer
import com.remindo.app.platform.speech.kitten.KittenMiniSpeechController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.Locale

/**
 * Two-way voice session attached to the existing Telecom reminder call.
 * Recognition is explicitly on-device; no cloud AI or audio upload is used.
 */
internal class ReminderCallVoiceSession(
    context: Context,
    private val reminderTitle: String,
    private val openingMessage: String,
    private val reminderId: String,
    private val languageCode: String,
    private val voiceName: String,
    reminderRepository: ReminderRepository,
    private val onConversationFinished: () -> Unit
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioPlayer = KittenMiniAudioPlayer()
    private val engine = ReminderCallConversationEngine(
        reminders = reminderRepository,
        currentReminderId = reminderId,
        currentReminderTitle = reminderTitle,
        languageCode = languageCode
    )
    private var speechController: KittenMiniSpeechController? = null
    private var androidSpeech: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null
    private var closed = false
    private var listening = false
    private var retryCount = 0

    fun start() {
        mainHandler.post {
            scope.launch {
                try {
                    speechController = KittenMiniSpeechController(appContext)
                    speak(openingMessage)
                    if (closed) return@launch

                    if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                        speak("To speak with me during reminder calls, please enable microphone permission in Remindo settings.")
                        finishConversation()
                        return@launch
                    }

                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                        !SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)
                    ) {
                        speak("Offline speech recognition is not available on this phone. I can still deliver your reminder, but I cannot listen to a reply yet.")
                        finishConversation()
                        return@launch
                    }

                    recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext).also {
                        it.setRecognitionListener(listener)
                    }
                    speak("You can speak now. Say done, ask me to remind you later, or create another reminder.")
                    listen()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Throwable) {
                    Log.e(TAG, "Could not start two-way reminder conversation", error)
                    finishConversation()
                }
            }
        }
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: android.os.Bundle?) {
            listening = true
        }

        override fun onBeginningOfSpeech() {
            listening = true
            retryCount = 0
        }

        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            listening = false
        }

        override fun onError(error: Int) {
            listening = false
            if (closed) return
            when (error) {
                SpeechRecognizer.ERROR_NO_MATCH,
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> scope.launch {
                    if (retryCount < 2) {
                        retryCount++
                        speak("I didn't catch that. Please say it again.")
                    }
                    if (!closed) listen()
                }
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> scope.launch {
                    delay(500)
                    if (!closed) listen()
                }
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> scope.launch {
                    speak("I don't have microphone permission, so I can't hear you.")
                    finishConversation()
                }
                SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> scope.launch {
                    speak("Offline speech recognition for this language is not available. Please install the language's offline speech pack.")
                    finishConversation()
                }
                else -> {
                    Log.w(TAG, "On-device speech recognition stopped with error=$error")
                    scope.launch {
                        speak("I can't hear clearly right now. Please try the reminder call again.")
                        finishConversation()
                    }
                }
            }
        }

        override fun onResults(results: android.os.Bundle?) {
            listening = false
            if (closed) return
            val spoken = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                .orEmpty()
            scope.launch {
                try {
                    val reply = engine.respond(spoken)
                    speak(reply.message)
                    if (reply.keepCallOpen && !closed) listen() else finishConversation()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Throwable) {
                    Log.e(TAG, "Reminder-call command failed", error)
                    speak("I couldn't complete that request. Please try again.")
                    if (!closed) listen()
                }
            }
        }

        override fun onPartialResults(partialResults: android.os.Bundle?) = Unit
        override fun onEvent(eventType: Int, params: android.os.Bundle?) = Unit
    }

    /**
     * Prefer the selected Kitten Mini voice. If its model pack, frontend or
     * ONNX runtime is unavailable, fall back to Android's installed TTS engine
     * so an answered reminder call never becomes silently dependent on Kitten.
     */
    private suspend fun speak(message: String) {
        if (closed || message.isBlank()) return
        try {
            val controller = speechController ?: KittenMiniSpeechController(appContext).also {
                speechController = it
            }
            val audio = controller.synthesize(
                text = message,
                languageCode = languageCode,
                voiceName = voiceName
            )
            if (!closed) audioPlayer.play(audio)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            Log.e(TAG, "Kitten Mini speech failed; falling back to Android TTS", error)
            if (!closed) speakWithAndroidTts(message)
        }
    }

    private suspend fun speakWithAndroidTts(message: String) {
        val engine = androidSpeech ?: run {
            val initialized = CompletableDeferred<TextToSpeech>()
            val created = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) initialized.complete(requireNotNull(androidSpeech))
                else initialized.completeExceptionally(IllegalStateException("Android TTS initialization failed: $status"))
            }
            androidSpeech = created
            initialized.await()
        }
        val locale = Locale.forLanguageTag(languageCode)
        val languageStatus = engine.setLanguage(locale)
        if (languageStatus == TextToSpeech.LANG_MISSING_DATA ||
            languageStatus == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            engine.setLanguage(Locale.getDefault())
        }
        engine.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        val completed = CompletableDeferred<Unit>()
        val utteranceId = "remindo-call-${UUID.randomUUID()}"
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(id: String?) {
                if (id == utteranceId) completed.complete(Unit)
            }
            @Deprecated("Deprecated by Android")
            override fun onError(id: String?) {
                if (id == utteranceId) completed.completeExceptionally(
                    IllegalStateException("Android TTS playback failed.")
                )
            }
            override fun onError(id: String?, errorCode: Int) {
                if (id == utteranceId) completed.completeExceptionally(
                    IllegalStateException("Android TTS playback failed: $errorCode")
                )
            }
        })
        val result = engine.speak(message, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        check(result == TextToSpeech.SUCCESS) { "Android TTS rejected the reminder message." }
        completed.await()
    }

    private fun listen() {
        if (closed || listening) return
        val speech = recognizer ?: return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.forLanguageTag(languageCode).toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, Locale.forLanguageTag(languageCode).toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            speech.startListening(intent)
        } catch (error: Exception) {
            Log.e(TAG, "Could not start on-device speech recognition", error)
            scope.launch {
                speak("I couldn't start listening. Please try again.")
                if (!closed) finishConversation()
            }
        }
    }

    private fun finishConversation() {
        if (closed) return
        onConversationFinished()
    }

    fun close() {
        if (closed) return
        closed = true
        runCatching { recognizer?.cancel() }
        runCatching { recognizer?.destroy() }
        recognizer = null
        audioPlayer.stop()
        speechController?.close()
        speechController = null
        androidSpeech?.stop()
        androidSpeech?.shutdown()
        androidSpeech = null
        scope.cancel()
    }

    private companion object {
        const val TAG = "ReminderCallVoice"
    }
}
