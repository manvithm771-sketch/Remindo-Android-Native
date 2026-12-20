package com.remindo.app.app

import android.app.Application
import com.remindo.app.di.RemindoAppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Process-level application root.
 *
 * Owns the single dependency graph for this Android process so Activities and
 * Compose navigation consume shared repositories/controllers instead of
 * reconstructing the graph during UI composition.
 */
class RemindoApplication : Application() {
    val appContainer: RemindoAppContainer by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        RemindoAppContainer(applicationContext)
    }

    override fun onCreate() {
        super.onCreate()
        // Create and persist this installation's identity on first app launch.
        // The use case returns the existing identity on every later launch.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { appContainer.getOrCreateDeviceIdentity() }
        }
    }
}
