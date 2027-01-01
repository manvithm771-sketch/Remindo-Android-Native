package com.remindo.app.platform.speech.mithi

import android.content.Context
import java.io.File

/**
 * Installs the five supported Mithi languages. English eSpeak data is retained
 * only as an internal grapheme-to-phoneme fallback for Latin-script words
 * embedded in Indian-language reminders; English is not an exposed voice option.
 */
internal class EspeakDataInstaller(context: Context) {
    private val app = context.applicationContext
    private val destination = File(app.filesDir, "espeak-ng-data")

    fun install() {
        synchronized(INSTALL_LOCK) {
            val marker = File(destination, ".remindo-complete")
            val requiredFiles = listOf(
                "phondata", "phonindex", "phontab", "intonations",
                "en_dict", "hi_dict", "kn_dict", "ta_dict", "te_dict", "bn_dict",
                "lang/gmw/en", "lang/inc/hi", "lang/inc/bn",
                "lang/dra/kn", "lang/dra/ta", "lang/dra/te"
            )
            val currentInstallIsValid =
                marker.isFile &&
                    marker.readText() == DATA_VERSION &&
                    requiredFiles.all { relative ->
                        File(destination, relative).let { it.isFile && it.length() > 0L }
                    }

            if (currentInstallIsValid) return@synchronized

            destination.deleteRecursively()
            check(destination.mkdirs() || destination.isDirectory) {
                "Could not create the eSpeak-NG data directory."
            }
            copyAssetTree("espeak-ng-data", destination)

            val missing = requiredFiles.filterNot { relative ->
                File(destination, relative).let { it.isFile && it.length() > 0L }
            }
            check(missing.isEmpty()) {
                "The eSpeak-NG language bundle is incomplete: " + missing.joinToString()
            }
            marker.writeText(DATA_VERSION)
        }
    }

    private fun copyAssetTree(assetPath: String, target: File) {
        val children = app.assets.list(assetPath).orEmpty()
        if (children.isEmpty()) {
            target.parentFile?.mkdirs()
            app.assets.open(assetPath).use { input ->
                target.outputStream().buffered().use(input::copyTo)
            }
            return
        }
        target.mkdirs()
        children.forEach { child ->
            copyAssetTree("$assetPath/$child", File(target, child))
        }
    }

    private companion object {
        val INSTALL_LOCK = Any()
        const val DATA_VERSION = "Remindo eSpeak-NG five Indian Mithi languages with Latin-script G2P fallback v6"
    }
}
