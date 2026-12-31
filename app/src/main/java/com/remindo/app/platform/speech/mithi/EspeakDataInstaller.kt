package com.remindo.app.platform.speech.mithi

import android.content.Context
import java.io.File

/** Installs the six-language eSpeak-NG phoneme data into app-private storage. */
internal class EspeakDataInstaller(context: Context) {
    private val app = context.applicationContext
    private val destination = File(app.filesDir, "espeak-ng-data")

    fun install() {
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

        // The previous installer marker did not include a data revision. Reinstall
        // once so devices that already copied the removed language assets receive
        // the cleaned six-language bundle from the updated APK.
        if (currentInstallIsValid) return

        destination.deleteRecursively()
        check(destination.mkdirs() || destination.isDirectory) {
            "Could not create the eSpeak-NG data directory."
        }
        copyAssetTree("espeak-ng-data", destination)

        val missing = requiredFiles.filterNot { relative ->
            File(destination, relative).let { it.isFile && it.length() > 0L }
        }
        check(missing.isEmpty()) {
            "The six-language eSpeak-NG bundle is incomplete: " + missing.joinToString()
        }
        marker.writeText(DATA_VERSION)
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
        const val DATA_VERSION = "Remindo eSpeak-NG six-language data v2"
    }
}
