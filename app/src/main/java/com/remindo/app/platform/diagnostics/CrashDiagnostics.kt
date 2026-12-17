package com.remindo.app.platform.diagnostics

import android.content.Context
import android.util.Log
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Persists the last uncaught application exception so it can be inspected
 * after Android restarts the process.
 */
object CrashDiagnostics {
    private const val TAG = "RemindoCrashDiagnostics"
    private const val REPORT_FILE = "remindo-last-crash.txt"
    private val installed = AtomicBoolean(false)

    fun install(context: Context) {
        if (!installed.compareAndSet(false, true)) return

        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                val stack = StringWriter().also { writer ->
                    error.printStackTrace(PrintWriter(writer))
                }.toString()
                val timestamp = SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss.SSS z",
                    Locale.US
                ).format(Date())

                appContext.openFileOutput(REPORT_FILE, Context.MODE_PRIVATE).bufferedWriter().use {
                    it.appendLine("REMINDO CRASH REPORT")
                    it.appendLine("Time: $timestamp")
                    it.appendLine("Thread: ${thread.name}")
                    it.appendLine("Exception: ${error.javaClass.name}")
                    it.appendLine()
                    it.append(stack)
                }
            } catch (writeError: Throwable) {
                Log.e(TAG, "Could not persist fatal crash report", writeError)
            } finally {
                // Keep Android's normal fatal-exception handling and process restart behavior.
                previousHandler?.uncaughtException(thread, error)
            }
        }
    }

    fun readLastCrash(context: Context): String? =
        runCatching {
            context.applicationContext.openFileInput(REPORT_FILE)
                .bufferedReader()
                .use { it.readText() }
                .takeIf { it.isNotBlank() }
        }.getOrNull()

    fun clearLastCrash(context: Context) {
        runCatching { context.applicationContext.deleteFile(REPORT_FILE) }
    }
}
