package com.remindo.app.ui.dashboard.settings.screens.voice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.remindo.app.platform.tts.neural.NaturalVoiceConfig
import com.remindo.app.platform.tts.neural.NaturalVoiceModelState
import com.remindo.app.platform.tts.neural.NaturalVoiceRuntime
import kotlinx.coroutines.launch

/** Settings page for installing and testing Remindo's fully offline neural voice. */
@Composable
fun VoiceScreen() {
    val context = LocalContext.current
    val runtime = remember(context) { NaturalVoiceRuntime(context.applicationContext) }
    val scope = rememberCoroutineScope()

    var modelState by remember { mutableStateOf<NaturalVoiceModelState>(NaturalVoiceModelState.Checking) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var isGenerating by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var sampleText by remember { mutableStateOf("Hello! This is Remindo speaking with its new natural voice.") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(runtime) {
        modelState = runtime.engine.initialize()
    }
    DisposableEffect(runtime) {
        onDispose { runtime.release() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Natural Voice")
        Text("Remindo's neural voice runs on this phone. After the one-time model download, speech generation works offline.")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (val state = modelState) {
                    NaturalVoiceModelState.Checking -> {
                        CircularProgressIndicator()
                        Text("Checking installed voice model…")
                    }
                    NaturalVoiceModelState.NotInstalled -> {
                        Text("Kokoro Natural Voice is not installed.")
                        Text("One-time download: approximately 295 MB. Wi-Fi is recommended. No subscription or per-use fee.")
                    }
                    is NaturalVoiceModelState.Ready -> {
                        Text("Natural voice is ready.")
                        Text("${state.languages.sumOf { it.availableVoiceIds.size }} voices across ${state.languages.size} language and locale options are available.")
                        Text("Speech is generated locally. Reminder text is not sent to a voice server.")
                    }
                    is NaturalVoiceModelState.Unavailable -> Text(state.reason)
                    is NaturalVoiceModelState.Failed -> Text("Voice engine error: ${state.reason}")
                }

                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = downloadProgress,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Downloading model: ${(downloadProgress * 100).toInt()}%")
                }

                if (modelState is NaturalVoiceModelState.NotInstalled ||
                    modelState is NaturalVoiceModelState.Failed
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                isDownloading = true
                                downloadProgress = 0f
                                errorMessage = null
                                try {
                                    runtime.modelDownloader.downloadKokoro { downloaded, total ->
                                        if (total > 0L) {
                                            downloadProgress = (downloaded.toFloat() / total).coerceIn(0f, 1f)
                                        }
                                    }
                                    modelState = runtime.engine.initialize()
                                } catch (error: Exception) {
                                    errorMessage = error.message ?: "Could not download the voice model."
                                    modelState = NaturalVoiceModelState.Failed(errorMessage!!)
                                } finally {
                                    isDownloading = false
                                }
                            }
                        },
                        enabled = !isDownloading
                    ) {
                        Text(if (isDownloading) "Downloading…" else "Download Natural Voice")
                    }
                }
            }
        }

        if (modelState is NaturalVoiceModelState.Ready) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Test natural voice")
                    OutlinedTextField(
                        value = sampleText,
                        onValueChange = { sampleText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Sample speech") },
                        minLines = 3
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                isGenerating = true
                                errorMessage = null
                                try {
                                    val audio = runtime.engine.synthesize(
                                        sampleText,
                                        NaturalVoiceConfig()
                                    )
                                    isGenerating = false
                                    isPlaying = true
                                    runtime.playback.play(
                                        audio = audio,
                                        onCompleted = { isPlaying = false },
                                        onError = { error ->
                                            isPlaying = false
                                            errorMessage = error.message ?: "Audio playback failed."
                                        }
                                    )
                                } catch (error: Exception) {
                                    errorMessage = error.message ?: "Speech generation failed."
                                } finally {
                                    isGenerating = false
                                }
                            }
                        },
                        enabled = sampleText.isNotBlank() && !isGenerating && !isPlaying
                    ) {
                        Text(if (isGenerating) "Generating speech…" else "Play voice sample")
                    }
                    if (isPlaying) {
                        Button(onClick = {
                            runtime.playback.stop()
                            isPlaying = false
                        }) {
                            Text("Stop playback")
                        }
                    }
                }
            }
        }

        errorMessage?.let { Text(it) }
    }
}
