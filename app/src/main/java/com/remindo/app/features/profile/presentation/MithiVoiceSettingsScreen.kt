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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindo.app.R
import com.remindo.app.common.designsystem.theme.RemindoFonts
import com.remindo.app.platform.speech.mithi.MithiEdgePackDownloader
import com.remindo.app.platform.speech.mithi.MithiVoicePreferences
import com.remindo.app.platform.speech.mithi.MithiEdgeOnnxRuntime
import com.remindo.app.platform.speech.mithi.MithiEdgeSpeechEngine
import com.remindo.app.platform.speech.mithi.MithiEdgePreviewPlayer
import kotlinx.coroutines.launch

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
    val previewCache = remember { mutableStateMapOf<String, FloatArray>() }

    var previewingVoice by remember { mutableStateOf<String?>(null) }
    var preparingVoice by remember { mutableStateOf<String?>(null) }
    var previewStatus by remember { mutableStateOf("Loading the offline voice engine…") }
    var installed by remember { mutableStateOf(false) }
    var engineReady by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("Checking voice pack…") }
    var voice by remember { mutableStateOf(preferences.voiceId) }
    var language by remember { mutableStateOf(preferences.languageCode) }
    val scope = rememberCoroutineScope()

    val readyPreviewIds = remember(previewCache.keys.toList(), language) {
        previewCache.keys
            .filter { it.startsWith("$language:") }
            .map { it.substringAfter(":") }
            .toSet()
    }

    DisposableEffect(runtime, previewPlayer) {
        onDispose {
            previewPlayer.stop()
            runtime.close()
        }
    }

    val previewVoice: (MithiVoicePreferences.Voice) -> Unit = { item ->
        val key = "$language:${item.id}"
        if (previewingVoice == null && preparingVoice == null) {
            scope.launch {
                previewingVoice = item.id
                try {
                    val audio = previewCache[key] ?: speechEngine.synthesizePreview(
                        item.id,
                        language,
                        previewSamples.getValue(language)
                    ).also { previewCache[key] = it }
                    previewStatus = "Playing ${item.name}…"
                    previewPlayer.play(audio)
                    previewStatus = "${item.name} preview completed."
                } catch (error: Throwable) {
                    previewStatus = "Preview failed: " + (error.localizedMessage ?: "Mithi could not generate audio.")
                } finally {
                    previewingVoice = null
                }
            }
        }
    }

    LaunchedEffect(downloader, runtime, speechEngine) {
        try {
            installed = downloader.installBundledAssets()
            status = "Voice pack verified. Starting the offline voice engine…"
            runtime.load()
            speechEngine.initialize()
            engineReady = true
            status = "Offline voice engine ready · 6 voices · 5 Indian languages."
            previewStatus = "Preparing the selected voice preview…"
        } catch (error: Exception) {
            installed = false
            engineReady = false
            status = "Voice engine setup failed: " + (error.localizedMessage ?: "Please reinstall the app.")
            previewStatus = status
        } finally {
            checking = false
        }
    }

    LaunchedEffect(engineReady, voice, language) {
        if (!engineReady) return@LaunchedEffect
        val key = "$language:$voice"
        if (previewCache.containsKey(key)) {
            preparingVoice = null
            previewStatus = "Preview ready. Tap Preview to play instantly."
            return@LaunchedEffect
        }

        preparingVoice = voice
        previewStatus = "Preparing ${MithiVoicePreferences.voices.first { it.id == voice }.name} preview…"
        try {
            val audio = speechEngine.synthesizePreview(
                voice,
                language,
                previewSamples.getValue(language)
            )
            previewCache[key] = audio
            previewStatus = "Preview ready. Tap Preview to play instantly."
        } catch (error: Throwable) {
            previewStatus = "Preview preparation failed: " + (error.localizedMessage ?: "Mithi could not generate audio.")
        } finally {
            preparingVoice = null
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Image(
            painter = painterResource(R.drawable.universe_dust),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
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
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                    previewEnabled = installed && engineReady && !checking && preparingVoice == null,
                    readyPreviewIds = readyPreviewIds,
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
                    previewEnabled = installed && engineReady && !checking && preparingVoice == null,
                    readyPreviewIds = readyPreviewIds,
                    onPreview = previewVoice
                )
            }

            Spacer(Modifier.height(18.dp))
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(VoicePanel)
                    .border(1.dp, VoiceBorder, RoundedCornerShape(20.dp))
                    .padding(15.dp)
            ) {
                Text("Voice pack", color = VoiceWhite, fontSize = 18.sp, fontFamily = RemindoFonts.Fredoka)
                Text(
                    "6 Mithi voices · 5 Indian languages",
                    color = VoiceMuted,
                    fontFamily = RemindoFonts.Sniglet,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(10.dp))
                if (checking) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFB9E8C5)
                    )
                }
                Text(status, color = Color(0xFFD4F0DB), fontFamily = RemindoFonts.Sniglet, fontSize = 13.sp)
            }

            Spacer(Modifier.height(10.dp))
            Text(
                previewStatus,
                color = if (
                    previewStatus.startsWith("Preview failed") ||
                    previewStatus.startsWith("Preview preparation failed")
                ) Color(0xFFFFB4AB) else VoiceMuted,
                fontFamily = RemindoFonts.Sniglet,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(18.dp))
            KittenMiniVoiceCard()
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
        modifier.height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) VoiceSelected else VoicePanel)
            .border(
                1.dp,
                if (selected) Color(0xFFB9E8C5) else VoiceBorder,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 3.dp),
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
    readyPreviewIds: Set<String>,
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
                Modifier.fillMaxWidth()
                    .padding(bottom = 7.dp)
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
                    enabled = previewEnabled && previewingVoice == null && readyPreviewIds.contains(item.id),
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

private val kittenMiniPreviewSamples = mapOf(
    "en" to "Hello. This is a Kitten Mini voice preview from Remindo.",
    "de" to "Hallo. Dies ist eine Sprachprobe von Remindo.",
    "es" to "Hola. Esta es una muestra de voz de Remindo.",
    "it" to "Ciao. Questo è un esempio di voce di Remindo.",
    "pt" to "Olá. Esta é uma amostra de voz do Remindo.",
    "ru" to "Здравствуйте. Это пример голоса Remindo.",
    "hi" to "नमस्ते। यह रेमिंडो की किटन मिनी आवाज़ का नमूना है।",
    "ja" to "こんにちは。これはレミンドの音声サンプルです。",
    "fr" to "Bonjour. Voici un aperçu de la voix de Remindo.",
    "da" to "Hej. Dette er en stemmeprøve fra Remindo.",
    "fi" to "Hei. Tämä on Remindon äänen esittely.",
    "ko" to "안녕하세요. Remindo 음성 미리 듣기입니다.",
    "nl" to "Hallo. Dit is een stemvoorbeeld van Remindo.",
    "sv" to "Hej. Det här är ett röstprov från Remindo.",
    "sw" to "Habari. Huu ni mfano wa sauti ya Remindo.",
    "tr" to "Merhaba. Bu, Remindo sesinin bir örneğidir."
)

private val previewSamples = mapOf(
    "hi" to "नमस्ते, यह रेमिंडो की आवाज़ का नमूना है।",
    "kn" to "ನಮಸ್ಕಾರ, ಇದು ರೆಮಿಂಡೋ ಧ್ವನಿಯ ಮಾದರಿಯಾಗಿದೆ.",
    "te" to "నమస్కారం, ఇది రెమిండో స్వర నమూనా.",
    "ta" to "வணக்கம், இது ரெமிண்டோ குரலின் மாதிரி.",
    "bn" to "নমস্কার, এটি রেমিন্ডোর কণ্ঠের নমুনা."
)


@Composable
private fun KittenMiniVoiceCard() {
    val context = LocalContext.current
    val preferences = remember(context) {
        com.remindo.app.platform.speech.kitten.KittenMiniPreferences(context)
    }
    var language by remember { mutableStateOf(preferences.languageCode) }
    var voice by remember { mutableStateOf(preferences.voiceName) }
    var menuExpanded by remember { mutableStateOf(false) }
    var languageMenuExpanded by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("On-device Kitten Mini · 16 language frontends available") }
    val scope = rememberCoroutineScope()

    val languageInfo = com.remindo.app.platform.speech.kitten.KittenMiniCatalog.language(language)
    val player = remember { com.remindo.app.platform.speech.kitten.KittenMiniAudioPlayer() }
    DisposableEffect(player) {
        onDispose { player.stop() }
    }

    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(VoicePanel)
            .border(1.dp, VoiceBorder, RoundedCornerShape(20.dp))
            .padding(15.dp)
    ) {
        Text("Kitten Mini", color = VoiceWhite, fontSize = 20.sp, fontFamily = RemindoFonts.Fredoka)
        Text(
            "Lightweight offline voice engine · 24 kHz · model downloads on first use",
            color = VoiceMuted,
            fontFamily = RemindoFonts.Sniglet,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(12.dp))
        Box {
            OutlinedButton(
                onClick = { languageMenuExpanded = true },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VoiceWhite)
            ) {
                Text("Language: ${languageInfo.name}", fontFamily = RemindoFonts.Sniglet)
            }
            DropdownMenu(
                expanded = languageMenuExpanded,
                onDismissRequest = { languageMenuExpanded = false }
            ) {
                com.remindo.app.platform.speech.kitten.KittenMiniPreferences.FRONTEND_LANGUAGES
                    .sorted()
                    .forEach { code ->
                        val item = com.remindo.app.platform.speech.kitten.KittenMiniCatalog.language(code)
                        DropdownMenuItem(
                            text = { Text(item.name) },
                            onClick = {
                                language = code
                                preferences.languageCode = code
                                voice = preferences.voiceName
                                languageMenuExpanded = false
                                status = "Selected ${item.name}. Its text frontend and voice pack load on first preview or reminder."
                            }
                        )
                    }
            }
        }
        Spacer(Modifier.height(10.dp))
        Box {
            OutlinedButton(
                onClick = { menuExpanded = true },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VoiceWhite)
            ) {
                Text("Voice: $voice", fontFamily = RemindoFonts.Sniglet)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                languageInfo.voices.forEach { name ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            voice = name
                            preferences.voiceName = name
                            menuExpanded = false
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                if (!busy) {
                    scope.launch {
                        busy = true
                        status = "Preparing Kitten Mini model and $voice voice pack…"
                        val controller = com.remindo.app.platform.speech.kitten.KittenMiniSpeechController(context)
                        try {
                            val sample = kittenMiniPreviewSamples[language]
                                ?: "Hello. This is a Kitten Mini voice preview from Remindo."
                            val audio = controller.synthesize(sample, language, voice)
                            status = "Playing $voice preview…"
                            player.play(audio)
                            status = "$voice preview completed."
                        } catch (error: Throwable) {
                            status = "Kitten Mini failed: " + (error.localizedMessage ?: "Unknown error")
                        } finally {
                            controller.close()
                            busy = false
                        }
                    }
                }
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFB9E8C5),
                contentColor = Color(0xFF173B25)
            )
        ) {
            Text(if (busy) "Preparing…" else "Preview Kitten Mini voice", fontFamily = RemindoFonts.Sniglet)
        }
        Spacer(Modifier.height(8.dp))
        Text(status, color = Color(0xFFD4F0DB), fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp)
    }
}
