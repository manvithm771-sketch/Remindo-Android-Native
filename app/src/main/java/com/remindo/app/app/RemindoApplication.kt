package com.remindo.app.app

import android.app.Application
import com.remindo.app.di.RemindoAppContainer
import com.remindo.app.ads.RemindoAds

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
        RemindoAds.initialize(this)
    }
}
