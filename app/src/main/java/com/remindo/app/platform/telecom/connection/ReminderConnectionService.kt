package com.remindo.app.platform.telecom.connection

import android.os.Handler
import android.os.Looper
import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log
import com.remindo.app.platform.tts.ReminderSpeechController
import com.remindo.app.platform.tts.message.ReminderSpeechMessageFactory
import com.remindo.app.app.alarm.ReminderAlarmEventService
import com.remindo.app.platform.telecom.contract.ReminderCallContract

/**
 * Owns Android Telecom connection lifecycle for Remindo's locally generated reminder calls.
 * Speech playback and reminder completion are delegated to their existing platform/application services.
 */
class ReminderConnectionService : ConnectionService() {
    companion object {
        const val EXTRA_REMINDER_TITLE = ReminderCallContract.EXTRA_REMINDER_TITLE
        const val EXTRA_CALLER_NAME = ReminderCallContract.EXTRA_CALLER_NAME
        const val EXTRA_SPEECH_LANGUAGE = ReminderCallContract.EXTRA_SPEECH_LANGUAGE
        const val EXTRA_SPOKEN_MESSAGE = ReminderCallContract.EXTRA_SPOKEN_MESSAGE
        const val EXTRA_REMINDER_ID = ReminderCallContract.EXTRA_REMINDER_ID
        const val EXTRA_OCCURRENCE_TIME = ReminderCallContract.EXTRA_OCCURRENCE_TIME
        private const val TAG = "ReminderTelecom"
    }

    override fun onCreateIncomingConnection(
        connectionManagerPhoneAccount: PhoneAccountHandle,
        request: ConnectionRequest
    ): Connection {
        val title = request.extras?.getString(ReminderCallContract.EXTRA_REMINDER_TITLE) ?: "Reminder"
        val callerName = request.extras?.getString(ReminderCallContract.EXTRA_CALLER_NAME)
            ?.trim().orEmpty().ifBlank { title }
        val customSpokenMessage = request.extras?.getString(ReminderCallContract.EXTRA_SPOKEN_MESSAGE)
        val reminderId = request.extras?.getString(ReminderCallContract.EXTRA_REMINDER_ID).orEmpty()
        val occurrenceTimeMillis = request.extras?.getLong(
            ReminderCallContract.EXTRA_OCCURRENCE_TIME,
            System.currentTimeMillis()
        ) ?: System.currentTimeMillis()
        Log.i(TAG, "Local reminder alert created; titleLength=${title.length}")

        return object : Connection() {
            private val mainHandler = Handler(Looper.getMainLooper())
            private var connectionEnded = false
            private var answeredAtMs = 0L
            private var answerHandled = false
            private var completionHandled = false
            private var answerDelayElapsed = false
            private var reminderTtsReady = false
            private var reminderSpeechStarted = false
            private val speechController = ReminderSpeechController(this@ReminderConnectionService)

            init {
                setCallerDisplayName(callerName, TelecomManager.PRESENTATION_ALLOWED)
                setAudioModeIsVoip(true)
                Log.i(TAG, "Requested Telecom VoIP audio mode for reminder connection")
                initializeReminderTts()
                setRinging()
            }

            override fun onAnswer() {
                if (answerHandled || connectionEnded) return
                answerHandled = true
                answeredAtMs = System.currentTimeMillis()
                markReminderOccurrenceCompleted()
                Log.i(TAG, "Reminder answered; speech scheduled 1000ms after answer")
                setActive()
                mainHandler.postDelayed({
                    answerDelayElapsed = true
                    Log.i(TAG, "Post-answer delay elapsed; TTS ready=$reminderTtsReady")
                    startReminderSpeechIfReady()
                }, 1_000L)
            }

            private fun initializeReminderTts() {
                speechController.prepare {
                    if (connectionEnded) return@prepare
                    reminderTtsReady = true
                    Log.i(TAG, "Android TTS reminder speech is ready")
                    startReminderSpeechIfReady()
                }
            }

            private fun startReminderSpeechIfReady() {
                if (connectionEnded || !answerDelayElapsed || !reminderTtsReady || reminderSpeechStarted) return
                reminderSpeechStarted = true
                val spokenText = ReminderSpeechMessageFactory.build(
                    title = title,
                    customSpokenMessage = customSpokenMessage
                )
                if (spokenText.isBlank()) {
                    Log.e(TAG, "Reminder speech received an empty reminder message")
                    return
                }
                if (!speechController.speak(spokenText)) {
                    Log.e(TAG, "Could not queue reminder announcement")
                }
            }

            private fun markReminderOccurrenceCompleted() {
                if (completionHandled || reminderId.isBlank() || occurrenceTimeMillis <= 0L) return
                completionHandled = true
                ReminderAlarmEventService.markOccurrenceCompleted(
                    this@ReminderConnectionService,
                    reminderId,
                    occurrenceTimeMillis
                )
            }

            private fun releaseSpeech() {
                connectionEnded = true
                mainHandler.removeCallbacksAndMessages(null)
                speechController.release()
            }

            private fun schedulePostCallPromotion() {
                // Wait briefly for Android's in-call UI to close before showing the promotion.
                mainHandler.postDelayed({
                    PostCallPromotionOverlay.show(applicationContext)
                }, 650L)
            }

            override fun onReject() {
                markReminderOccurrenceCompleted()
                releaseSpeech()
                setDisconnected(DisconnectCause(DisconnectCause.REJECTED))
                schedulePostCallPromotion()
                destroy()
            }

            override fun onDisconnect() {
                if (answeredAtMs > 0L) markReminderOccurrenceCompleted()
                releaseSpeech()
                setDisconnected(DisconnectCause(DisconnectCause.LOCAL))
                schedulePostCallPromotion()
                destroy()
            }

            override fun onAbort() {
                releaseSpeech()
                setDisconnected(DisconnectCause(DisconnectCause.CANCELED))
                destroy()
            }
        }
    }

    override fun onCreateIncomingConnectionFailed(
        connectionManagerPhoneAccount: PhoneAccountHandle,
        request: ConnectionRequest
    ) {
        Log.e(TAG, "Android Telecom rejected local reminder-call request")
        super.onCreateIncomingConnectionFailed(connectionManagerPhoneAccount, request)
    }
}
