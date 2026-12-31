package com.remindo.app.platform.speech.mithi

import ai.onnxruntime.OnnxJavaType
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.FloatBuffer
import java.nio.LongBuffer
import java.text.Normalizer
import java.util.ArrayDeque
import java.util.Random
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.tanh
import org.json.JSONArray
import org.json.JSONObject

/**
 * Mithi v1 Edge autoregressive ONNX pipeline. This is the Edge graph path, not
 * the Tiny model and not Android's TextToSpeech service.
 */
class MithiEdgeSpeechEngine(
    context: android.content.Context,
    private val runtime: MithiEdgeOnnxRuntime
) {
    private val app = context.applicationContext
    private val env = OrtEnvironment.getEnvironment()
    private val phonemizer = MithiEdgePhonemizer(app)
    private lateinit var meta: JSONObject
    private lateinit var voices: JSONObject
    private lateinit var vocab: JSONObject
    private lateinit var depth: MithiDepth
    private lateinit var pieces: MithiEdgePieces
    @Volatile private var initialized = false

    suspend fun initialize() = withContext(Dispatchers.IO) {
        if (initialized) return@withContext
        check(runtime.isLoaded) { "Mithi Edge ONNX graphs are not loaded." }
        val dir = runtime.modelDataDirectory()
        val config = JSONObject(File(dir, "config.json").readText())
        vocab = config.getJSONObject("kokoro").getJSONObject("vocab")
        meta = JSONObject(File(dir, "mithi.json").readText())
        voices = JSONObject(File(dir, "voices.json").readText())
        depth = MithiDepth(dir, meta)
        pieces = MithiEdgePieces(dir)
        phonemizer.initialize()
        initialized = true
    }

    suspend fun synthesizePreview(voiceId: String, languageCode: String, text: String): FloatArray =
        withContext(Dispatchers.Default) {
            check(initialized) { "Mithi Edge is not initialized." }
            require(MithiVoicePreferences.voices.any { it.id == voiceId }) { "Unknown Mithi voice." }
            require(MithiVoicePreferences.modelLanguages.any { it.code == languageCode }) { "Unsupported Mithi language." }
            require(text.isNotBlank()) { "Preview text is empty." }
            synthesize(text, languageCode, voiceId)
        }

    private fun l(values: LongArray, vararg shape: Int) = OnnxTensor.createTensor(
        env, LongBuffer.wrap(values), shape.map(Int::toLong).toLongArray()
    )
    private fun f(values: FloatArray, vararg shape: Int) = OnnxTensor.createTensor(
        env, FloatBuffer.wrap(values), shape.map(Int::toLong).toLongArray()
    )
    private fun b(values: ByteArray, vararg shape: Int) = OnnxTensor.createTensor(
        env, ByteBuffer.wrap(values), shape.map(Int::toLong).toLongArray(), OnnxJavaType.BOOL
    )
    private fun scalar(value: Int) = l(longArrayOf(value.toLong()), 1)

    private fun run(name: String, inputs: Map<String, OnnxTensor>, vararg outputs: String): List<FloatArray> {
        try {
            return runtime.session(name).run(inputs).use { result ->
                outputs.map { output ->
                    val buffer = (result.get(output).get() as OnnxTensor).floatBuffer
                    FloatArray(buffer.remaining()).also(buffer::get)
                }
            }
        } finally {
            inputs.values.forEach { runCatching { it.close() } }
        }
    }

    private fun JSONArray.strings(): List<String> = List(length()) { getString(it) }

    private fun wordVectors(words: List<String>, owners: IntArray, groupCount: Int, languageIndex: Int): Pair<FloatArray, ByteArray> {
        val dimension = meta.optInt("word_dim", 768)
        val aligned = FloatArray(owners.size * dimension)
        val hasWord = ByteArray(owners.size)
        if (groupCount != words.size || words.isEmpty()) return aligned to hasWord

        val (tokenIds, tokenOwners) = pieces.encode(words)
        val hidden = run(
            "bert",
            mapOf("pieces" to l(tokenIds, 1, tokenIds.size)),
            "hidden"
        ).single()
        val vectors = FloatArray(words.size * dimension)
        val counts = IntArray(words.size)
        tokenOwners.forEachIndexed { index, owner ->
            if (owner >= 0) {
                counts[owner]++
                for (d in 0 until dimension) vectors[owner * dimension + d] += hidden[index * dimension + d]
            }
        }
        for (word in words.indices) for (d in 0 until dimension) {
            vectors[word * dimension + d] /= max(1, counts[word]).toFloat()
        }
        owners.forEachIndexed { index, owner ->
            if (owner >= 0) hasWord[index] = 1
            val sourceOffset = max(owner, 0) * dimension
            vectors.copyInto(aligned, index * dimension, sourceOffset, sourceOffset + dimension)
        }
        return aligned to hasWord
    }

    private fun synthesize(source: String, language: String, speaker: String): FloatArray {
        val normalized = Normalizer.normalize(source, Normalizer.Form.NFC)
            .replace('।', '.').replace('॥', '.')
        val languageIndex = meta.getJSONArray("writer_langs").strings().indexOf(language)
        check(languageIndex >= 0) { "Mithi Edge does not contain language $language." }
        val speakerIndex = meta.getJSONArray("voices").strings().indexOf(speaker)
        check(speakerIndex >= 0) { "Mithi Edge does not contain voice $speaker." }
        val pauseIds = meta.getJSONArray("pause_ids").let { a -> (0 until a.length()).map(a::getInt).toSet() }
        val breathId = meta.getInt("breath_id")
        val dimension = 256
        val layers = 3
        val heads = 4
        val headDimension = dimension / heads
        val config = meta.getJSONObject("inference")
        val sentenceAudio = ArrayList<FloatArray>()

        val sentences = normalized.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        for (sentence in sentences) {
            var remaining = sentence.trim()
            while (remaining.isNotEmpty()) {
                val cut = if (remaining.length <= 120) remaining.length
                    else remaining.lastIndexOf(' ', 120).takeIf { it > 0 } ?: 120
                val chunk = remaining.take(cut)
                remaining = remaining.drop(cut).trimStart()
                val words = chunk.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
                val phones = phonemizer.phonemize(chunk, language)
                val ids = (listOf(0) + phones.mapNotNull { ch ->
                    vocab.optInt(ch.toString(), -1).takeIf { it >= 0 }
                } + listOf(0)).toIntArray()
                require(ids.size in 3..404) { "Mithi could not tokenize the preview text into supported phonemes." }
                val count = ids.size
                var lastWord = -1
                var insideWord = false
                val owners = IntArray(count) { index ->
                    val token = ids[index]
                    when {
                        index == 0 || index == count - 1 || token == 16 -> {
                            insideWord = false
                            -1
                        }
                        token in 1..15 -> lastWord
                        else -> {
                            if (!insideWord) lastWord++
                            insideWord = true
                            lastWord
                        }
                    }
                }
                val (wordVectors, hasWord) = wordVectors(words, owners, lastWord + 1, languageIndex)
                val encoderInputs = mapOf(
                    "enc_ids" to l(ids.map(Int::toLong).toLongArray(), 1, count),
                    "word_vec" to f(wordVectors, 1, count, wordVectors.size / count),
                    "has_word" to b(hasWord, 1, count),
                    "spk" to scalar(speakerIndex),
                    "lang" to scalar(languageIndex)
                )
                val hidden = run("reader", encoderInputs, "H").single()
                val memory = run(
                    "writer_mem",
                    mapOf("H" to f(hidden, 1, count, dimension)),
                    "mem_k", "mem_v"
                )
                var pastKey = FloatArray(0)
                var pastValue = FloatArray(0)
                val rows = ArrayList<LongArray>()
                val decoderIds = ArrayList<Long>()
                val decoderIndices = ArrayList<Long>()
                var previousPitch = meta.getInt("REF_P")
                var previousEnergy = meta.getInt("REF_E")
                val random = Random(config.optLong("seed", 0))
                val queue = ArrayDeque<Pair<Int, Int>>()
                ids.forEachIndexed { index, id -> queue.addLast(id to index) }

                while (queue.isNotEmpty()) {
                    val (token, index) = queue.removeFirst()
                    val position = rows.size
                    require(position < 820) { "Mithi preview exceeded the decoder token limit." }
                    decoderIndices += index.toLong()
                    val (accumulator, newKey, newValue) = run(
                        "writer_kv",
                        mapOf(
                            "hrow" to f(hidden.copyOfRange(index * dimension, (index + 1) * dimension), 1, 1, dimension),
                            "dec_id" to l(longArrayOf(token.toLong()), 1, 1),
                            "prev" to l(rows.lastOrNull() ?: LongArray(13), 1, 13),
                            "first" to f(floatArrayOf(if (position == 0) 1f else 0f), 1),
                            "past_k" to f(pastKey, layers, 1, heads, position, headDimension),
                            "past_v" to f(pastValue, layers, 1, heads, position, headDimension),
                            "mem_k" to f(memory[0], layers, 1, heads, count, headDimension),
                            "mem_v" to f(memory[1], layers, 1, heads, count, headDimension)
                        ),
                        "h", "present_k", "present_v"
                    )
                    pastKey = newKey
                    pastValue = newValue
                    val row = depth.sampleCodes(
                        accumulator,
                        token in pauseIds && token != breathId && queue.isNotEmpty(),
                        previousPitch,
                        previousEnergy,
                        random
                    )
                    rows += row
                    decoderIds += token.toLong()
                    if (row[1] == 1L) previousPitch = row[8].toInt()
                    previousEnergy = row[11].toInt()
                    if (row[12] == 1L) queue.addFirst(breathId to index)
                }

                var carry = 0f
                val durations = IntArray(rows.size) { index ->
                    val raw = rows[index][0].toInt()
                    val scaled = (if (index == 0 || index == rows.lastIndex) min(raw, config.getInt("edge_max")) else raw) + carry
                    val rounded = scaled.roundToInt().coerceAtLeast(0)
                    carry = scaled - rounded
                    rounded
                }
                val frames = durations.sum()
                require(frames in 1..1200) { "Mithi produced an invalid preview duration." }
                val (f0, energy) = depth.prosody(rows, durations)
                val alignment = FloatArray(rows.size * frames)
                var offset = 0
                for (index in durations.indices) repeat(durations[index]) {
                    alignment[index * frames + offset++] = 1f
                }
                val style = voices.getJSONArray(speaker).let { bank ->
                    FloatArray(128) { bank.getDouble(it).toFloat() }
                }
                val audio = run(
                    "decoder",
                    mapOf(
                        "ids" to l(decoderIds.toLongArray(), 1, decoderIds.size),
                        "aln" to f(alignment, 1, decoderIds.size, frames),
                        "f0" to f(f0, 1, f0.size),
                        "en" to f(energy, 1, energy.size),
                        "style" to f(style, 1, 128)
                    ),
                    "audio"
                ).single()
                require(audio.isNotEmpty() && audio.all(Float::isFinite)) { "Mithi generated invalid audio." }
                sentenceAudio += audio
            }
        }
        val total = sentenceAudio.sumOf { it.size } + max(0, sentenceAudio.size - 1) * 2400
        val output = FloatArray(total)
        var cursor = 0
        sentenceAudio.forEachIndexed { index, audio ->
            audio.copyInto(output, cursor)
            cursor += audio.size
            if (index != sentenceAudio.lastIndex) cursor += 2400
        }
        return output
    }
}
