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
import com.remindo.app.platform.speech.mithi.FrenchSpeechEngine
import com.remindo.app.platform.speech.mithi.FrenchPreviewPlayer
import com.remindo.app.platform.speech.mithi.SpanishSpeechEngine
import com.remindo.app.platform.speech.mithi.SpanishPreviewPlayer
import com.remindo.app.platform.speech.mithi.GermanSpeechEngine
import com.remindo.app.platform.speech.mithi.GermanPreviewPlayer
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
    val frenchSpeechEngine = remember(context) { FrenchSpeechEngine(context) }
    val frenchPreviewPlayer = remember { FrenchPreviewPlayer() }
    val spanishSpeechEngine = remember(context) { SpanishSpeechEngine(context) }
    val spanishPreviewPlayer = remember { SpanishPreviewPlayer() }
    val germanSpeechEngine = remember(context) { GermanSpeechEngine(context) }
    val germanPreviewPlayer = remember { GermanPreviewPlayer() }
    val previewCache = remember { mutableStateMapOf<String, FloatArray>() }
    var previewingVoice by remember { mutableStateOf<String?>(null) }
    var preparingVoice by remember { mutableStateOf<String?>(null) }
    var previewStatus by remember { mutableStateOf("Loading the offline voice engine…") }
    var frenchReady by remember { mutableStateOf(false) }
    var frenchPreviewing by remember { mutableStateOf(false) }
    var spanishReady by remember { mutableStateOf(false) }
    var spanishPreviewing by remember { mutableStateOf(false) }
    var germanReady by remember { mutableStateOf(false) }
    var germanPreviewing by remember { mutableStateOf(false) }
    DisposableEffect(runtime, previewPlayer, frenchPreviewPlayer, spanishPreviewPlayer, germanPreviewPlayer) {
        onDispose { previewPlayer.stop(); frenchPreviewPlayer.stop(); spanishPreviewPlayer.stop(); germanPreviewPlayer.stop(); runtime.close() }
    }
    var installed by remember { mutableStateOf(false) }
    var engineReady by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("Checking voice pack…") }
    var voice by remember { mutableStateOf(preferences.voiceId) }
    var language by remember { mutableStateOf(preferences.languageCode) }
    val scope = rememberCoroutineScope()
    val readyPreviewIds = remember(previewCache.keys.toList(), language) {
        previewCache.keys.filter { it.startsWith("$language:") }.map { it.substringAfter(":") }.toSet()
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
                        previewSamples[language] ?: error("No preview phrase is configured for this language.")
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

    LaunchedEffect(frenchSpeechEngine) {
        try {
            frenchSpeechEngine.initialize()
            frenchReady = true
            if (language == "fr") previewStatus = "French offline voice ready. Tap Preview French voice."
        } catch (error: Exception) {
            frenchReady = false
            if (language == "fr") previewStatus = "French engine setup failed: " + (error.localizedMessage ?: "Check the French language data.")
        }
    }

    LaunchedEffect(spanishSpeechEngine) {
        try {
            spanishSpeechEngine.initialize()
            spanishReady = true
            if (language == "es") previewStatus = "Spanish offline voice ready. Tap Preview Spanish voice."
        } catch (error: Exception) {
            spanishReady = false
            if (language == "es") previewStatus = "Spanish engine setup failed: " + (error.localizedMessage ?: "Check the Spanish language data.")
        }
    }

    LaunchedEffect(germanSpeechEngine) {
        try {
            germanSpeechEngine.initialize()
            germanReady = true
            if (language == "de") previewStatus = "German offline voice ready. Tap Preview German voice."
        } catch (error: Exception) {
            germanReady = false
            if (language == "de") previewStatus = "German engine setup failed: " + (error.localizedMessage ?: "Check the German language data.")
        }
    }

    // Load the five ONNX sessions before the user presses Preview. Previously this
    // expensive cold-start work happened inside the Preview click handler.
    LaunchedEffect(downloader, runtime, speechEngine) {
        try {
            installed = downloader.installBundledAssets()
            status = "Voice pack verified. Starting the offline voice engine…"
            runtime.load()
            speechEngine.initialize()
            engineReady = true
            status = "Offline voice engine ready · 10 voices · 6 languages."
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

    // Warm the currently selected voice/language in the background. Changing either
    // selection starts preparing its clip before the user taps Preview.
    LaunchedEffect(engineReady, voice, language) {
        if (language == "fr" || language == "es" || language == "de" || !engineReady) return@LaunchedEffect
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
                previewSamples[language] ?: error("No preview phrase is configured for this language.")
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
            if (language == "fr") {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(VoicePanel).border(1.dp, VoiceBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Text("French offline voice", color = VoiceWhite, fontSize = 19.sp, fontFamily = RemindoFonts.Fredoka)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Dedicated French pronunciation rules and dictionary · eSpeak-NG synthesis",
                        color = VoiceMuted,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                frenchPreviewing = true
                                try {
                                    val audio = frenchSpeechEngine.synthesize(previewSamples.getValue("fr"))
                                    previewStatus = "Playing French voice preview…"
                                    frenchPreviewPlayer.play(audio.samples, audio.sampleRate)
                                    previewStatus = "French voice preview completed."
                                } catch (error: Throwable) {
                                    previewStatus = "French preview failed: " + (error.localizedMessage ?: "French synthesis failed.")
                                } finally {
                                    frenchPreviewing = false
                                }
                            }
                        },
                        enabled = frenchReady && !frenchPreviewing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB9E8C5),
                            contentColor = Color(0xFF173B25)
                        )
                    ) {
                        Text(if (frenchPreviewing) "Playing…" else "Preview French voice", fontFamily = RemindoFonts.Sniglet)
                    }
                    if (!frenchReady) {
                        Text("Preparing French pronunciation data…", color = VoiceMuted, fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp)
                    }
                }
            } else if (language == "es") {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(VoicePanel).border(1.dp, VoiceBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Text("Spanish offline voice", color = VoiceWhite, fontSize = 19.sp, fontFamily = RemindoFonts.Fredoka)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Spanish (Spain) pronunciation rules and dictionary · eSpeak-NG synthesis",
                        color = VoiceMuted,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                spanishPreviewing = true
                                try {
                                    val audio = spanishSpeechEngine.synthesize(previewSamples.getValue("es"))
                                    previewStatus = "Playing Spanish voice preview…"
                                    spanishPreviewPlayer.play(audio.samples, audio.sampleRate)
                                    previewStatus = "Spanish voice preview completed."
                                } catch (error: Throwable) {
                                    previewStatus = "Spanish preview failed: " + (error.localizedMessage ?: "Spanish synthesis failed.")
                                } finally {
                                    spanishPreviewing = false
                                }
                            }
                        },
                        enabled = spanishReady && !spanishPreviewing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB9E8C5),
                            contentColor = Color(0xFF173B25)
                        )
                    ) {
                        Text(if (spanishPreviewing) "Playing…" else "Preview Spanish voice", fontFamily = RemindoFonts.Sniglet)
                    }
                    if (!spanishReady) {
                        Text("Preparing Spanish pronunciation data…", color = VoiceMuted, fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp)
                    }
                }
            } else if (language == "de") {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(VoicePanel).border(1.dp, VoiceBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Text("German offline voice", color = VoiceWhite, fontSize = 19.sp, fontFamily = RemindoFonts.Fredoka)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "German pronunciation rules and dictionary · eSpeak-NG synthesis",
                        color = VoiceMuted,
                        fontFamily = RemindoFonts.Sniglet,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                germanPreviewing = true
                                try {
                                    val audio = germanSpeechEngine.synthesize(previewSamples.getValue("de"))
                                    previewStatus = "Playing German voice preview…"
                                    germanPreviewPlayer.play(audio.samples, audio.sampleRate)
                                    previewStatus = "German voice preview completed."
                                } catch (error: Throwable) {
                                    previewStatus = "German preview failed: " + (error.localizedMessage ?: "German synthesis failed.")
                                } finally {
                                    germanPreviewing = false
                                }
                            }
                        },
                        enabled = germanReady && !germanPreviewing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB9E8C5),
                            contentColor = Color(0xFF173B25)
                        )
                    ) {
                        Text(if (germanPreviewing) "Playing…" else "Preview German voice", fontFamily = RemindoFonts.Sniglet)
                    }
                    if (!germanReady) {
                        Text("Preparing German pronunciation data…", color = VoiceMuted, fontFamily = RemindoFonts.Sniglet, fontSize = 12.sp)
                    }
                }
            } else {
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
            }

            Spacer(Modifier.height(18.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(VoicePanel).border(1.dp, VoiceBorder, RoundedCornerShape(20.dp))
                    .padding(15.dp)
            ) {
                Text("Voice pack", color = VoiceWhite, fontSize = 18.sp, fontFamily = RemindoFonts.Fredoka)
                Text(
                    "10 Mithi voices · 6 Mithi languages + French, Spanish and German offline voices",
                    color = VoiceMuted,
                    fontFamily = RemindoFonts.Sniglet,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(10.dp))
                if (checking) LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFB9E8C5)
                )
                Text(status, color = Color(0xFFD4F0DB), fontFamily = RemindoFonts.Sniglet, fontSize = 13.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                previewStatus,
                color = if (previewStatus.startsWith("Preview failed") || previewStatus.startsWith("Preview preparation failed")) Color(0xFFFFB4AB) else VoiceMuted,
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
                        when {
                            previewingVoice == item.id -> "Playing"
                            else -> "Preview"
                        },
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
    "en" to "Hello, this is a preview of the Remindo voice.",
    "hi" to "नमस्ते, यह रेमिंडो की आवाज़ का नमूना है।",
    "kn" to "ನಮಸ್ಕಾರ, ಇದು ರೆಮಿಂಡೋ ಧ್ವನಿಯ ಮಾದರಿಯಾಗಿದೆ.",
    "ta" to "வணக்கம், இது ரெமிண்டோ குரலின் மாதிரி.",
    "te" to "నమస్కారం, ఇది రెమిండో స్వర నమూనా.",
    "bn" to "নমস্কার, এটি রেমিন্ডোর কণ্ঠের নমুনা.",
    "fr" to "Bonjour ! Ceci est un aperçu de la voix française de Remindo. Nous vérifions la prononciation des mots, des accents et des liaisons.",
    "es" to "¡Hola! Esta es una muestra de la voz española de Remindo. Comprobamos la pronunciación de las palabras, los acentos y el ritmo natural del idioma.",
    "de" to "Hallo! Dies ist eine Hörprobe der deutschen Remindo-Stimme. Wir prüfen die Aussprache der Wörter, die Betonung und den natürlichen Sprachrhythmus."
)
