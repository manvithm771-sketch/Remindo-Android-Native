package com.remindo.app.platform.speech.mithi

import android.content.Context
import java.io.File

/** Installs the bundled eSpeak-NG phoneme data into app-private storage once. */
internal class EspeakDataInstaller(context: Context) {
    private val app = context.applicationContext
    private val destination = File(app.filesDir, "espeak-ng-data")

    fun install() {
        val marker = File(destination, ".remindo-complete")
        if (marker.isFile && File(destination, "phondata").isFile &&
            File(destination, "phonindex").isFile && File(destination, "phontab").isFile
        ) return
        destination.deleteRecursively()
        destination.mkdirs()
        copyAssetTree("espeak-ng-data", destination)
        check(File(destination, "phondata").length() > 0L) { "eSpeak phoneme data is missing." }
        check(File(destination, "phonindex").length() > 0L) { "eSpeak phoneme index is missing." }
        check(File(destination, "phontab").length() > 0L) { "eSpeak phoneme table is missing." }
        marker.writeText("Remindo eSpeak-NG data v1")
    }

    private fun copyAssetTree(assetPath: String, target: File) {
        val children = app.assets.list(assetPath).orEmpty()
        if (children.isEmpty()) {
            target.parentFile?.mkdirs()
            app.assets.open(assetPath).use { input -> target.outputStream().buffered().use(input::copyTo) }
            return
        }
        target.mkdirs()
        children.forEach { child -> copyAssetTree("$assetPath/$child", File(target, child)) }
    }
}
