package com.remindo.app.features.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.platform.speech.mithi.MithiEdgePackDownloader
import com.remindo.app.platform.speech.mithi.MithiVoicePreferences
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MithiVoiceSettingsScreen() {
    val context = LocalContext.current
    val preferences = remember { MithiVoicePreferences(context) }
    val downloader = remember { MithiEdgePackDownloader(context) }
    var installed by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(true) }
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf(if (installed) "Verified and ready" else "Download the voice pack to use offline speech") }
    var voice by remember { mutableStateOf(preferences.voiceId) }
    var language by remember { mutableStateOf(preferences.languageCode) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(downloader) {
        installed = withContext(Dispatchers.IO) { downloader.isInstalled() }
        checking = false
        status = if (installed) "Verified and ready" else "Download the voice pack to use offline speech"
    }

    Column(Modifier.fillMaxSize().background(Color(0xFF09090B)).padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text("Voice", color = Color.White, fontSize = 27.sp, fontFamily = RemindoFonts.Fredoka)
        Spacer(Modifier.height(6.dp))
        Text("Mithi v1 Edge · On-device voice generation", color = Color(0xFFD5D5D5), fontFamily = RemindoFonts.Sniglet)
        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth().background(Color(0xFF202023), RoundedCornerShape(20.dp)).padding(16.dp)) {
            Text("Complete voice pack", color = Color.White, fontSize = 18.sp, fontFamily = RemindoFonts.Fredoka)
            Text("About 37.6 MB · 10 voices · 11 languages · offline after download", color = Color(0xFFD0D0D0), fontFamily = RemindoFonts.Sniglet)
            Spacer(Modifier.height(12.dp))
            if (downloading) LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Text(status, color = Color(0xFFBFE9C9), fontFamily = RemindoFonts.Sniglet)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    scope.launch {
                        downloading = true
                        status = "Downloading and verifying model files…"
                        try {
                            downloader.download { done, total -> progress = done.toFloat() / total.toFloat() }
                            installed = true
                            status = "Installed and verified. Ready for offline use."
                        } catch (error: Exception) {
                            status = "Download failed: " + (error.localizedMessage ?: "Please retry")
                        } finally { downloading = false }
                    }
                },
                enabled = !checking && !downloading && !installed,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB9E8C5), contentColor = Color(0xFF173B25))
            ) {
                Text(if (checking) "Checking voice pack…" else if (installed) "Voice pack installed" else if (downloading) "Downloading…" else "Download voice pack", fontFamily = RemindoFonts.Sniglet)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Language", color = Color.White, fontSize = 19.sp, fontFamily = RemindoFonts.Fredoka)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(MithiVoicePreferences.languages) { item ->
                VoiceChoiceRow(item.name, language == item.code) {
                    language = item.code
                    preferences.languageCode = item.code
                }
            }
            item { Spacer(Modifier.height(8.dp)); Text("Choose a voice", color = Color.White, fontSize = 19.sp, fontFamily = RemindoFonts.Fredoka) }
            items(MithiVoicePreferences.voices) { item ->
                VoiceChoiceRow(item.name + " · " + item.gender, voice == item.id) {
                    voice = item.id
                    preferences.voiceId = item.id
                }
            }
        }
        Text("Preview will be enabled when the ONNX inference and phonemizer runtime is connected.", color = Color(0xFFBDBDC2), fontFamily = RemindoFonts.Sniglet, fontSize = 13.sp)
    }
}

@Composable
private fun VoiceChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .background(if (selected) Color(0xFF244A31) else Color(0xFF1D1D20), RoundedCornerShape(13.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontFamily = RemindoFonts.Sniglet, modifier = Modifier.weight(1f))
        RadioButton(selected = selected, onClick = onClick)
    }
}