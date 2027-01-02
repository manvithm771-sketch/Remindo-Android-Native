package com.remindo.app.platform.speech.kitten

import com.atilika.kuromoji.ipadic.Tokenizer
import java.text.Normalizer

/**
 * Japanese Kitten Mini frontend.
 *
 * Kuromoji IPADIC supplies morphological segmentation and kanji readings.
 * Readings are converted to the IPA-like symbol inventory used by Kitten Mini.
 * This is a lightweight native approximation of Kitten's official Misaki
 * Cutlet/UniDic frontend; it is not byte-for-byte phoneme parity with that
 * reference implementation.
 */
internal class KittenMiniJapaneseG2P {
    private val tokenizer by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { Tokenizer() }

    fun phonemize(input: String): String {
        val normalized = Normalizer.normalize(input, Normalizer.Form.NFKC)
            .replace(Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F]"), " ")
            .trim()
        if (normalized.isEmpty()) return ""

        val readings = tokenizer.tokenize(normalized).mapNotNull { token ->
            val pronunciation = token.pronunciation
            val reading = pronunciation.takeIf { it.isNotBlank() && it != "*" } ?: token.reading
            when {
                !reading.isNullOrBlank() && reading != "*" -> kanaToPhonemes(toHiragana(reading))
                token.surface.all { it.isDigit() } -> token.surface.mapNotNull { digit ->
                    DIGIT_PHONEMES[digit]
                }.joinToString(" ")
                token.surface.all { it.isWhitespace() } -> null
                token.surface.any { it in 'ぁ'..'ゖ' || it in 'ァ'..'ヺ' } ->
                    kanaToPhonemes(toHiragana(token.surface))
                token.surface.any { it.isLetter() && it.code < 128 } ->
                    token.surface.lowercase()
                else -> punctuation(token.surface)
            }
        }.filter(String::isNotBlank)

        return readings.joinToString(" ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun toHiragana(value: String): String = buildString {
        value.codePoints().forEach { cp ->
            val mapped = if (cp in 0x30A1..0x30F6) cp - 0x60 else cp
            appendCodePoint(mapped)
        }
    }

    private fun kanaToPhonemes(kana: String): String {
        val out = StringBuilder()
        var index = 0
        while (index < kana.length) {
            val current = kana[index]
            if (current.isWhitespace()) {
                if (out.isNotEmpty() && out.last() != ' ') out.append(' ')
                index++
                continue
            }
            if (current == 'ー') {
                out.append("ː")
                index++
                continue
            }
            if (current == 'っ' || current == 'ッ') {
                out.append("ʔ")
                index++
                continue
            }
            if (current == 'ん' || current == 'ン') {
                out.append("ɴ")
                index++
                continue
            }
            val pair = if (index + 1 < kana.length) kana.substring(index, index + 2) else null
            val paired = pair?.let(DIGRAPHS::get)
            if (paired != null) {
                out.append(paired)
                index += 2
                continue
            }
            val phoneme = KANA[current]
            if (phoneme != null) {
                out.append(phoneme)
            } else {
                punctuation(current.toString()).takeIf(String::isNotBlank)?.let(out::append)
            }
            index++
        }
        return out.toString()
    }

    private fun punctuation(value: String): String = when (value) {
        "。" , "." -> "."
        "、", "," -> ","
        "！", "!" -> "!"
        "？", "?" -> "?"
        "「", "『", "（", "(" -> "("
        "」", "』", "）", ")" -> ")"
        "…" -> "..."
        else -> ""
    }

    private companion object {
        val DIGIT_PHONEMES = mapOf(
            '0' to "ɾeː", '1' to "iʨi", '2' to "ɲi", '3' to "saɴ",
            '4' to "joɴ", '5' to "ɡo", '6' to "ɾokɯ", '7' to "nana",
            '8' to "haʨi", '9' to "kʲɨː"
        )

        val KANA = mapOf(
            'あ' to "a", 'い' to "i", 'う' to "ɯ", 'え' to "e", 'お' to "o",
            'か' to "ka", 'き' to "kʲi", 'く' to "kɯ", 'け' to "ke", 'こ' to "ko",
            'が' to "ɡa", 'ぎ' to "ɡʲi", 'ぐ' to "ɡɯ", 'げ' to "ɡe", 'ご' to "ɡo",
            'さ' to "sa", 'し' to "ɕi", 'す' to "sɯ", 'せ' to "se", 'そ' to "so",
            'ざ' to "za", 'じ' to "ʥi", 'ず' to "zɯ", 'ぜ' to "ze", 'ぞ' to "zo",
            'た' to "ta", 'ち' to "ʨi", 'つ' to "tsɯ", 'て' to "te", 'と' to "to",
            'だ' to "da", 'ぢ' to "ʥi", 'づ' to "dzɯ", 'で' to "de", 'ど' to "do",
            'な' to "na", 'に' to "ɲi", 'ぬ' to "nɯ", 'ね' to "ne", 'の' to "no",
            'は' to "ha", 'ひ' to "çi", 'ふ' to "ɸɯ", 'へ' to "he", 'ほ' to "ho",
            'ば' to "ba", 'び' to "bʲi", 'ぶ' to "bɯ", 'べ' to "be", 'ぼ' to "bo",
            'ぱ' to "pa", 'ぴ' to "pʲi", 'ぷ' to "pɯ", 'ぺ' to "pe", 'ぽ' to "po",
            'ま' to "ma", 'み' to "mʲi", 'む' to "mɯ", 'め' to "me", 'も' to "mo",
            'や' to "ja", 'ゆ' to "jɯ", 'よ' to "jo",
            'ら' to "ɾa", 'り' to "ɾʲi", 'る' to "ɾɯ", 'れ' to "ɾe", 'ろ' to "ɾo",
            'わ' to "βa", 'ゐ' to "i", 'ゑ' to "e", 'を' to "o",
            'ぁ' to "a", 'ぃ' to "i", 'ぅ' to "ɯ", 'ぇ' to "e", 'ぉ' to "o",
            'ゔ' to "vɯ", 'ゕ' to "ka", 'ゖ' to "ke"
        )

        val DIGRAPHS = mapOf(
            "きゃ" to "kʲa", "きゅ" to "kʲɯ", "きょ" to "kʲo",
            "ぎゃ" to "ɡʲa", "ぎゅ" to "ɡʲɯ", "ぎょ" to "ɡʲo",
            "しゃ" to "ɕa", "しゅ" to "ɕɯ", "しょ" to "ɕo",
            "じゃ" to "ʥa", "じゅ" to "ʥɯ", "じょ" to "ʥo",
            "ちゃ" to "ʨa", "ちゅ" to "ʨɯ", "ちょ" to "ʨo",
            "にゃ" to "ɲa", "にゅ" to "ɲɯ", "にょ" to "ɲo",
            "ひゃ" to "çʲa", "ひゅ" to "çʲɯ", "ひょ" to "çʲo",
            "びゃ" to "bʲa", "びゅ" to "bʲɯ", "びょ" to "bʲo",
            "ぴゃ" to "pʲa", "ぴゅ" to "pʲɯ", "ぴょ" to "pʲo",
            "みゃ" to "mʲa", "みゅ" to "mʲɯ", "みょ" to "mʲo",
            "りゃ" to "ɾʲa", "りゅ" to "ɾʲɯ", "りょ" to "ɾʲo",
            "てぃ" to "tʲi", "でぃ" to "dʲi", "とぅ" to "tɯ", "どぅ" to "dɯ",
            "ふぁ" to "ɸa", "ふぃ" to "ɸʲi", "ふぇ" to "ɸe", "ふぉ" to "ɸo",
            "うぃ" to "βi", "うぇ" to "βe", "うぉ" to "βo",
            "ゔぁ" to "va", "ゔぃ" to "vʲi", "ゔぇ" to "ve", "ゔぉ" to "vo"
        )
    }
}
