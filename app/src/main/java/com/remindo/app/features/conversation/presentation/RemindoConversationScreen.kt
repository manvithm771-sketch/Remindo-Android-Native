package com.remindo.app.features.conversation.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.features.conversation.domain.RemindoConversationEngine
import kotlinx.coroutines.launch
import java.util.Locale

private val Paper = Color(0xFFFADFB6)
private val Brown = Color(0xFF382315)
private val Mint = Color(0xFFCFF1D8)

/** User-started, foreground voice conversation. Android owns microphone permission and recognition UI. */
@Composable
fun RemindoConversationScreen(
    appContainer: RemindoAppContainer,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var heard by remember { mutableStateOf("Tap the microphone and speak naturally.") }
    var reply by remember { mutableStateOf("Hello. I can create, list and cancel reminders.") }
    var listening by remember { mutableStateOf(false) }
    var callStatus by remember { mutableStateOf("Phone call status is not being monitored.") }
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    val engine = remember(appContainer) { RemindoConversationEngine(appContainer.reminderRepository) }

    DisposableEffect(context) {
        val telephony = context.getSystemService(android.content.Context.TELEPHONY_SERVICE) as TelephonyManager
        val callListener = object : PhoneStateListener() {
            override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                callStatus = when (state) {
                    TelephonyManager.CALL_STATE_RINGING -> "Incoming phone call detected."
                    TelephonyManager.CALL_STATE_OFFHOOK -> "Phone call active. Android may limit microphone and speaker routing."
                    else -> "No active cellular call."
                }
            }
        }
        val canReadCallState = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
        if (canReadCallState) {
            telephony.listen(callListener, PhoneStateListener.LISTEN_CALL_STATE)
            callStatus = if (telephony.callState == TelephonyManager.CALL_STATE_IDLE) "No active cellular call." else "Phone call active. Android may limit microphone and speaker routing."
        }
        val speech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) tts?.language = Locale.getDefault()
        }
        tts = speech
        onDispose {
            if (canReadCallState) telephony.listen(callListener, PhoneStateListener.LISTEN_NONE)\n            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
            speechRecognizer = null
            speech.stop()
            speech.shutdown()
            tts = null
        }
    }

    val microphonePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val recognizer = if (Build.VERSION.SDK_INT >= 31 &&
                SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
            ) SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            else SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: android.os.Bundle?) { listening = true }
                override fun onBeginningOfSpeech() { listening = true }
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { listening = false }
                override fun onError(error: Int) {
                    listening = false
                    heard = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "I couldn't understand that. Please try again."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "I didn't hear anything. Try again."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                        else -> "Speech recognition stopped. Please try again."
                    }
                }
                override fun onResults(results: android.os.Bundle?) {
                    listening = false
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty()
                    heard = spoken
                    scope.launch {
                        val answer = engine.respond(spoken)
                        reply = answer
                        tts?.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "remindo-response")
                    }
                }
                override fun onPartialResults(partialResults: android.os.Bundle?) {}
                override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.startListening(intent)
        } else {
            reply = "Please allow microphone access to use voice conversations."
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Paper).padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = Brown)) {
                Text("Back")
            }
            Text(
                "Talk to Remindo",
                modifier = Modifier.weight(1f).padding(start = 14.dp),
                color = Brown,
                fontFamily = RemindoFonts.Fredoka,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            "Speak a reminder naturally. Remindo will understand it and save it in your reminders.",
            color = Brown,
            fontFamily = RemindoFonts.Sniglet,
            fontSize = 15.sp
        )
        Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.78f)), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOU SAID", color = Brown, fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(heard, color = Brown, fontFamily = RemindoFonts.Sniglet, fontSize = 16.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Mint), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("REMINDO", color = Brown, fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(reply, color = Brown, fontFamily = RemindoFonts.Sniglet, fontSize = 16.sp)
            }
        }
        Button(
            onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
                } else {
                    microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            modifier = Modifier.align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.buttonColors(containerColor = Brown),
            enabled = !listening
        ) {
            Text(if (listening) "Listening…" else "Start speaking", fontFamily = RemindoFonts.Sniglet)
        }
        Text(
            "Examples: “Remind me to drink water in 20 minutes”, “What reminders do I have?”, “Cancel my latest reminder”.",
            color = Brown.copy(alpha = 0.8f),
            fontFamily = RemindoFonts.Sniglet,
            fontSize = 13.sp
        )
        Text(
            "During a normal cellular call, Android or the phone manufacturer may restrict microphone access and audio routing. This screen does not record or inject audio into the phone call.",
            color = Brown.copy(alpha = 0.72f),
            fontSize = 11.sp
        )
    }
}
