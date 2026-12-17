package com.remindo.app.platform.diagnostics

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Saves the last uncaught exception internally and, on Android 10+, in Downloads
 * so the report can be retrieved even when the app cannot stay open.
 */
object CrashDiagnostics {
    private const val TAG = "RemindoCrashDiagnostics"
    private const val REPORT_FILE = "remindo-last-crash.txt"
    private const val DOWNLOAD_REPORT = "Remindo-last-crash.txt"
    private const val DOWNLOAD_FOLDER = "Download/Remindo/"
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
                val report = buildString {
                    appendLine("REMINDO CRASH REPORT")
                    appendLine("Time: $timestamp")
                    appendLine("Thread: ${thread.name}")
                    appendLine("Exception: ${error.javaClass.name}")
                    appendLine()
                    append(stack)
                }

                // Keep the private copy as a fallback.
                appContext.openFileOutput(REPORT_FILE, Context.MODE_PRIVATE).bufferedWriter().use {
                    it.write(report)
                }

                // Android 10+ permits writing to Downloads through MediaStore
                // without requesting broad storage permission.
                saveToDownloads(appContext, report)
            } catch (writeError: Throwable) {
                Log.e(TAG, "Could not persist fatal crash report", writeError)
            } finally {
                // Preserve Android's normal fatal-exception handling.
                previousHandler?.uncaughtException(thread, error)
            }
        }
    }

    private fun saveToDownloads(context: Context, report: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Log.w(TAG, "Public Downloads export requires Android 10 or newer")
            return
        }

        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val relativePath = "${Environment.DIRECTORY_DOWNLOADS}/Remindo/"

        // Replace the previous report so the folder contains only the latest crash.
        resolver.delete(
            collection,
            "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?",
            arrayOf(DOWNLOAD_REPORT, relativePath)
        )

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, DOWNLOAD_REPORT)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val uri = resolver.insert(collection, values)
            ?: throw IllegalStateException("Could not create crash report in Downloads")

        try {
            resolver.openOutputStream(uri, "w")?.bufferedWriter()?.use {
                it.write(report)
            } ?: throw IllegalStateException("Could not open crash report output stream")

            val completed = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            resolver.update(uri, completed, null, null)
        } catch (error: Throwable) {
            resolver.delete(uri, null, null)
            throw error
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
