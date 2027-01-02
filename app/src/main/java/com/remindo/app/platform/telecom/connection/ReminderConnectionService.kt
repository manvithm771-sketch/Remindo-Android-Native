package com.remindo.app.platform.telecom.connection

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log
import com.remindo.app.platform.speech.kitten.KittenMiniCatalog
import com.remindo.app.platform.speech.kitten.KittenMiniPreferences
import com.remindo.app.R
import com.remindo.app.app.RemindoApplication
import com.remindo.app.app.alarm.ReminderAlarmEventService
import com.remindo.app.platform.telecom.voice.ReminderCallVoiceSession
import com.remindo.app.platform.telecom.contract.ReminderCallContract

/**
 * Owns Android Telecom connection lifecycle for Remindo's locally generated reminder calls.
 * Kitten Mini speech and on-device speech recognition provide a two-way local conversation after answer.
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
        private const val VOICE_CHANNEL_ID = "remindo_call_conversation"
        private const val VOICE_NOTIFICATION_ID = 7421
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
            private var voiceSession: ReminderCallVoiceSession? = null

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
                startMicrophoneForeground()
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
                val repository = (application as RemindoApplication).appContainer.reminderRepository
                voiceSession = ReminderCallVoiceSession(
                    context = this@ReminderConnectionService,
                    reminderTitle = title,
                    openingMessage = message,
                    reminderId = reminderId,
                    languageCode = language,
                    voiceName = voice,
                    reminderRepository = repository,
                    onConversationFinished = { endCall() }
                ).also { it.start() }
            }

            private fun startMicrophoneForeground() {
                try {
                    val manager = this@ReminderConnectionService.getSystemService(NotificationManager::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        manager?.createNotificationChannel(
                            NotificationChannel(
                                VOICE_CHANNEL_ID,
                                "Remindo reminder conversations",
                                NotificationManager.IMPORTANCE_LOW
                            )
                        )
                    }
                    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        Notification.Builder(this@ReminderConnectionService, VOICE_CHANNEL_ID)
                    } else {
                        @Suppress("DEPRECATION")
                        Notification.Builder(this@ReminderConnectionService)
                    }
                    val notification = builder
                        .setSmallIcon(R.drawable.remindo_app_icon)
                        .setContentTitle("Remindo reminder call")
                        .setContentText("Two-way voice conversation is active.")
                        .setCategory(Notification.CATEGORY_CALL)
                        .setPriority(Notification.PRIORITY_LOW)
                        .setOngoing(true)
                        .setOnlyAlertOnce(true)
                        .build()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        this@ReminderConnectionService.startForeground(
                            VOICE_NOTIFICATION_ID,
                            notification,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                        )
                    } else {
                        this@ReminderConnectionService.startForeground(VOICE_NOTIFICATION_ID, notification)
                    }
                } catch (error: Exception) {
                    Log.e(TAG, "Could not promote active reminder call for microphone access", error)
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
                voiceSession?.close()
                voiceSession = null
                if (answeredAtMs > 0L) this@ReminderConnectionService.stopForeground(android.app.Service.STOP_FOREGROUND_REMOVE)
            }

            private fun endCall() {
                if (connectionEnded) return
                releaseConnection()
                setDisconnected(DisconnectCause(DisconnectCause.LOCAL))
                destroy()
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
