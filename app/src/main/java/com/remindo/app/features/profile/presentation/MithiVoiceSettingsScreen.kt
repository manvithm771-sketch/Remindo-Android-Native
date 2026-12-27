package com.remindo.app.features.profile.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.platform.speech.mithi.MithiEdgePackDownloader
import com.remindo.app.platform.speech.mithi.MithiVoicePreferences
import com.remindo.app.platform.speech.mithi.MithiEdgeOnnxRuntime
import com.remindo.app.platform.speech.mithi.MithiEdgeSpeechEngine
import com.remindo.app.platform.speech.mithi.MithiEdgePreviewPlayer
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val VoiceWhite = Color.White
private val VoiceMuted = Color(0xFFD5D5D8)
private val VoicePanel = Color(0xD91B1B23)
private val VoiceSelected = Color(0xE52B583A)
private val VoiceBorder = Color(0x665F626B)

@Composable
fun MithiVoiceSettingsScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val preferences = remember { MithiVoicePreferences(context) }
    val downloader = remember { MithiEdgePackDownloader(context) }
    val runtime = remember(context) { MithiEdgeOnnxRuntime(context) }
    val speechEngine = remember(context) { MithiEdgeSpeechEngine(context, runtime) }
    val previewPlayer = remember { MithiEdgePreviewPlayer() }
    var previewingVoice by remember { mutableStateOf<String?>(null) }
    var previewStatus by remember { mutableStateOf("Choose a language, then tap Preview beside any voice.") }
    DisposableEffect(runtime, previewPlayer) {
        onDispose { previewPlayer.stop(); runtime.close() }
    }
    var installed by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(true) }
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf("Checking voice pack…") }
    var voice by remember { mutableStateOf(preferences.voiceId) }
    var language by remember { mutableStateOf(preferences.languageCode) }
    val scope = rememberCoroutineScope()
    val previewVoice: (MithiVoicePreferences.Voice) -> Unit = { item ->
        if (previewingVoice == null) {
            scope.launch {
                previewingVoice = item.id
                previewStatus = "Preparing " + item.name + " in " + MithiVoicePreferences.languages.first { it.code == language }.name + "…"
                try {
                    if (!runtime.isLoaded) runtime.load()
                    speechEngine.initialize()
                    val sample = previewSamples[language] ?: error("No preview phrase is configured for this language.")
                    val audio = speechEngine.synthesizePreview(item.id, language, sample)
                    previewPlayer.play(audio)
                    previewStatus = item.name + " preview completed."
                } catch (error: Throwable) {
                    previewStatus = "Preview failed: " + (error.localizedMessage ?: "Mithi could not generate audio.")
                } finally {
                    previewingVoice = null
                }
            }
        }
    }

    LaunchedEffect(downloader) {
        installed = withContext(Dispatchers.IO) { downloader.isInstalled() }
        checking = false
        status = if (installed) "Verified and ready" else "Download the voice pack to use offline speech"
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Image(
            painter = painterResource(R.drawable.universe_dust),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.fillMaxWidth().height(54.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Voice",
                    color = VoiceWhite,
                    fontSize = 29.sp,
                    fontFamily = RemindoFonts.Fredoka
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart).size(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = VoiceWhite,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                "Language",
                color = VoiceWhite,
                fontSize = 21.sp,
                fontFamily = RemindoFonts.Fredoka,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            MithiVoicePreferences.languages.chunked(3).forEach { rowItems ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { item ->
                        LanguageChoice(
                            name = item.name,
                            selected = language == item.code,
                            modifier = Modifier.weight(1f)
                        ) {
                            language = item.code
                            preferences.languageCode = item.code
                        }
                    }
                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                VoiceGenderColumn(
                    title = "Male voices",
                    voices = MithiVoicePreferences.voices.filter { it.gender.equals("male", true) },
                    selectedVoice = voice,
                    modifier = Modifier.weight(1f),
                    onSelect = { item ->
                        voice = item.id
                        preferences.voiceId = item.id
                    },
                    previewingVoice = previewingVoice,
                    previewEnabled = installed && !downloading && !checking,
                    onPreview = previewVoice
                )
                VoiceGenderColumn(
                    title = "Female voices",
                    voices = MithiVoicePreferences.voices.filter { it.gender.equals("female", true) },
                    selectedVoice = voice,
                    modifier = Modifier.weight(1f),
                    onSelect = { item ->
                        voice = item.id
                        preferences.voiceId = item.id
                    },
                    previewingVoice = previewingVoice,
                    previewEnabled = installed && !downloading && !checking,
                    onPreview = previewVoice
                )
            }

            Spacer(Modifier.height(18.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(VoicePanel).border(1.dp, VoiceBorder, RoundedCornerShape(20.dp))
                    .padding(15.dp)
            ) {
                Text("Voice pack", color = VoiceWhite, fontSize = 18.sp, fontFamily = RemindoFonts.Fredoka)
                Text(
                    "About 37.6 MB · 10 voices · 11 languages · offline after download",
                    color = VoiceMuted,
                    fontFamily = RemindoFonts.Sniglet,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(10.dp))
                if (downloading) LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFB9E8C5)
                )
                Text(status, color = Color(0xFFD4F0DB), fontFamily = RemindoFonts.Sniglet, fontSize = 13.sp)
                Spacer(Modifier.height(9.dp))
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
                            } finally {
                                downloading = false
                            }
                        }
                    },
                    enabled = !checking && !downloading && !installed,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB9E8C5),
                        contentColor = Color(0xFF173B25)
                    )
                ) {
                    Text(
                        if (checking) "Checking voice pack…" else if (installed) "Voice pack installed"
                        else if (downloading) "Downloading…" else "Download voice pack",
                        fontFamily = RemindoFonts.Sniglet
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                previewStatus,
                color = if (previewStatus.startsWith("Preview failed")) Color(0xFFFFB4AB) else VoiceMuted,
                fontFamily = RemindoFonts.Sniglet,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LanguageChoice(
    name: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier.height(42.dp).clip(RoundedCornerShape(12.dp))
            .background(if (selected) VoiceSelected else VoicePanel)
            .border(1.dp, if (selected) Color(0xFFB9E8C5) else VoiceBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).padding(horizontal = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name,
            color = VoiceWhite,
            fontFamily = RemindoFonts.Sniglet,
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun VoiceGenderColumn(
    title: String,
    voices: List<MithiVoicePreferences.Voice>,
    selectedVoice: String,
    modifier: Modifier = Modifier,
    previewingVoice: String?,
    previewEnabled: Boolean,
    onSelect: (MithiVoicePreferences.Voice) -> Unit,
    onPreview: (MithiVoicePreferences.Voice) -> Unit
) {
    Column(modifier) {
        Text(
            title,
            color = VoiceWhite,
            fontSize = 17.sp,
            fontFamily = RemindoFonts.Fredoka,
            maxLines = 1
        )
        Spacer(Modifier.height(8.dp))
        voices.forEach { item ->
            Row(
                Modifier.fillMaxWidth().padding(bottom = 7.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (selectedVoice == item.id) VoiceSelected else VoicePanel)
                    .border(
                        1.dp,
                        if (selectedVoice == item.id) Color(0xFFB9E8C5) else VoiceBorder,
                        RoundedCornerShape(13.dp)
                    )
                    .clickable { onSelect(item) }
                    .padding(horizontal = 8.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedVoice == item.id,
                    onClick = { onSelect(item) },
                    modifier = Modifier.size(24.dp),
                    colors = RadioButtonDefaults.colors(
                        selectedColor = Color(0xFFB9E8C5),
                        unselectedColor = VoiceMuted
                    )
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    item.name,
                    color = VoiceWhite,
                    fontFamily = RemindoFonts.Sniglet,
                    fontSize = 12.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onPreview(item) },
                    enabled = previewEnabled && previewingVoice == null,
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 0.dp),
                    modifier = Modifier.height(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB9E8C5),
                        contentColor = Color(0xFF173B25),
                        disabledContainerColor = Color(0x664A6652),
                        disabledContentColor = VoiceMuted
                    )
                ) {
                    Text(
                        if (previewingVoice == item.id) "Playing" else "Preview",
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private val previewSamples = mapOf(
    "hi" to "नमस्ते, यह रेमिंडो की आवाज़ का नमूना है।",
    "en" to "Hello, this is a preview of the Remindo voice.",
    "bn" to "নমস্কার, এটি রেমিন্ডোর কণ্ঠের নমুনা।",
    "gu" to "નમસ્તે, આ રેમિન્ડોના અવાજનો નમૂનો છે.",
    "kn" to "ನಮಸ್ಕಾರ, ಇದು ರೆಮಿಂಡೋ ಧ್ವನಿಯ ಮಾದರಿಯಾಗಿದೆ.",
    "ml" to "നമസ്കാരം, ഇത് റെമിൻഡോ ശബ്ദത്തിന്റെ ഒരു മാതൃകയാണ്.",
    "mr" to "नमस्कार, हा रेमिंडोच्या आवाजाचा नमुना आहे.",
    "or" to "ନମସ୍କାର, ଏହା ରେମିଣ୍ଡୋ ସ୍ୱରର ଏକ ନମୁନା।",
    "pa" to "ਸਤ ਸ੍ਰੀ ਅਕਾਲ, ਇਹ ਰੇਮਿੰਡੋ ਦੀ ਆਵਾਜ਼ ਦਾ ਨਮੂਨਾ ਹੈ।",
    "ta" to "வணக்கம், இது ரெமிண்டோ குரலின் மாதிரி.",
    "te" to "నమస్కారం, ఇది రెమిండో స్వర నమూనా."
)
