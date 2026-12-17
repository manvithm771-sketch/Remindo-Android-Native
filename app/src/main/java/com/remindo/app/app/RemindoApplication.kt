package com.remindo.app.app

import android.app.Application
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.platform.diagnostics.CrashDiagnostics

/**
 * Process-level application root.
 *
 * Owns the single dependency graph for this Android process so Activities and
 * Compose navigation consume shared repositories/controllers instead of
 * reconstructing the graph during UI composition.
 */
class RemindoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashDiagnostics.install(this)
    }

    val appContainer: RemindoAppContainer by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        RemindoAppContainer(applicationContext)
    }
}
