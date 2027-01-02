package com.remindo.app.platform.telecom.connection

import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log
import com.remindo.app.platform.speech.kitten.KittenMiniAudioPlayer
import com.remindo.app.platform.speech.kitten.KittenMiniCatalog
import com.remindo.app.platform.speech.kitten.KittenMiniPreferences
import com.remindo.app.platform.speech.kitten.KittenMiniSpeechController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import com.remindo.app.app.alarm.ReminderAlarmEventService
import com.remindo.app.platform.telecom.contract.ReminderCallContract

/**
 * Owns Android Telecom connection lifecycle for Remindo's locally generated reminder calls.
 * Kitten Mini speech is synthesized locally after the user answers the reminder call.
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
        val reminderId = request.extras?.getString(ReminderCallContract.EXTRA_REMINDER_ID).orEmpty()
        val occurrenceTimeMillis = request.extras?.getLong(
            ReminderCallContract.EXTRA_OCCURRENCE_TIME,
            System.currentTimeMillis()
        ) ?: System.currentTimeMillis()
        Log.i(TAG, "Local reminder alert created; titleLength=${title.length}")

        return object : Connection() {
            private var connectionEnded = false
            private var answeredAtMs = 0L
            private var completionHandled = false
            private val speechScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
            private val speechPlayer = KittenMiniAudioPlayer()
            private var speechController: KittenMiniSpeechController? = null

            init {
                setCallerDisplayName(callerName, TelecomManager.PRESENTATION_ALLOWED)
                setAudioModeIsVoip(true)
                Log.i(TAG, "Requested Telecom VoIP audio mode for reminder connection")
                setRinging()
            }

            override fun onAnswer() {
                if (connectionEnded) return
                answeredAtMs = System.currentTimeMillis()
                markReminderOccurrenceCompleted()
                setActive()
                val message = request.extras
                    ?.getString(ReminderCallContract.EXTRA_SPOKEN_MESSAGE)
                    ?.trim()
                    .orEmpty()
                    .ifBlank { title }
                val requestedLanguage = request.extras
                    ?.getString(ReminderCallContract.EXTRA_SPEECH_LANGUAGE)
                    ?.lowercase()
                    .orEmpty()
                val preferences = KittenMiniPreferences(this@ReminderConnectionService)
                val language = requestedLanguage.takeIf {
                    it in KittenMiniPreferences.FRONTEND_LANGUAGES
                } ?: preferences.languageCode
                val voice = if (preferences.languageCode == language) {
                    preferences.voiceName
                } else {
                    KittenMiniCatalog.language(language).defaultVoice
                }
                speechScope.launch {
                    try {
                        val controller = KittenMiniSpeechController(this@ReminderConnectionService)
                        speechController = controller
                        val audio = controller.synthesize(
                            text = message,
                            languageCode = language,
                            voiceName = voice
                        )
                        if (!connectionEnded) speechPlayer.play(audio)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Throwable) {
                        Log.e(TAG, "Kitten Mini reminder speech failed", error)
                    } finally {
                        speechController?.close()
                        speechController = null
                    }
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

            private fun releaseConnection() {
                connectionEnded = true
                speechScope.cancel()
                speechPlayer.stop()
                speechController?.close()
                speechController = null
            }

            override fun onReject() {
                markReminderOccurrenceCompleted()
                releaseConnection()
                setDisconnected(DisconnectCause(DisconnectCause.REJECTED))
                destroy()
            }

            override fun onDisconnect() {
                if (answeredAtMs > 0L) markReminderOccurrenceCompleted()
                releaseConnection()
                setDisconnected(DisconnectCause(DisconnectCause.LOCAL))
                destroy()
            }

            override fun onAbort() {
                releaseConnection()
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
