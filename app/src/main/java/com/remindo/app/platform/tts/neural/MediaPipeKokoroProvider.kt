package com.remindo.app.platform.tts.neural

import android.content.Context
import com.google.mediapipe.tasks.audio.texttospeech.SynthesisOptions
import com.google.mediapipe.tasks.audio.texttospeech.TextToSpeech
import com.google.mediapipe.tasks.audio.texttospeech.TextToSpeechOptions
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * MediaPipe adapter for the Kokoro 82M CPU/GPU-compatible LiteRT model.
 * Model inference and audio generation happen on the device.
 */
class MediaPipeKokoroProvider(
    context: Context,
    private val modelStore: NaturalVoiceModelStore
) : NeuralTtsProvider {
    private val appContext = context.applicationContext
    @Volatile private var engine: TextToSpeech? = null

    override suspend fun initialize(): NaturalVoiceModelState = withContext(Dispatchers.Default) {
        if (engine != null) return@withContext readyState()
        val model = modelStore.findInstalledModel(FileNaturalVoiceModelStore.KOKORO_82M_CPU)
            ?: return@withContext NaturalVoiceModelState.NotInstalled

        return try {
            val options = TextToSpeechOptions(
                baseOptions = BaseOptions.builder()
                    .setModelAssetPath(model.absolutePath)
                    .setDelegate(Delegate.CPU)
                    .build(),
                defaultVoiceId = DEFAULT_VOICE_ID,
                speakingRate = 1.0f,
                cacheDirectory = appContext.cacheDir.absolutePath
            )
            val created = TextToSpeech.create(options)
            engine = created
            val voices = created.listVoices()
            val languages = voices
                .map { it.locale }
                .distinct()
                .sorted()
                .map { tag ->
                    NaturalVoiceLanguage(
                        languageTag = tag,
                        displayName = Locale.forLanguageTag(tag).getDisplayName(Locale.ENGLISH),
                        availableVoiceIds = voices.filter { it.locale == tag }.map { it.voiceId }
                    )
                }
            NaturalVoiceModelState.Ready(
                modelId = FileNaturalVoiceModelStore.KOKORO_82M_CPU,
                languages = languages
            )
        } catch (error: Exception) {
            engine?.close()
            engine = null
            NaturalVoiceModelState.Failed(error.message ?: "Could not initialize Kokoro")
        }
    }

    override suspend fun synthesize(
        text: String,
        config: NaturalVoiceConfig
    ): NaturalVoiceAudio = withContext(Dispatchers.Default) {
        require(text.isNotBlank()) { "Speech text must not be blank" }
        require(text.length <= MAX_TEXT_LENGTH) { "Speech text is too long" }
        val activeEngine = checkNotNull(engine) { "Natural voice engine is not initialized" }
        val result = activeEngine.synthesizeAsync(
            text,
            SynthesisOptions(
                voiceId = config.voiceId ?: DEFAULT_VOICE_ID,
                locale = config.languageTag,
                speakingRate = config.speakingRate
            )
        )
        NaturalVoiceAudio(
            samples = result.samples,
            mimeType = PCM_MIME_TYPE,
            sampleRateHz = result.sampleRateHz
        )
    }

    override fun release() {
        engine?.close()
        engine = null
    }

    private fun readyState(): NaturalVoiceModelState.Ready {
        val voices = engine?.listVoices().orEmpty()
        val languages = voices.map { it.locale }.distinct().sorted().map { tag ->
            NaturalVoiceLanguage(
                languageTag = tag,
                displayName = Locale.forLanguageTag(tag).getDisplayName(Locale.ENGLISH),
                availableVoiceIds = voices.filter { it.locale == tag }.map { it.voiceId }
            )
        }
        return NaturalVoiceModelState.Ready(
            modelId = FileNaturalVoiceModelStore.KOKORO_82M_CPU,
            languages = languages
        )
    }

    companion object {
        const val DEFAULT_VOICE_ID = "af_heart"
        const val PCM_MIME_TYPE = "audio/pcm-float"
        const val MAX_TEXT_LENGTH = 5_000
    }
}
