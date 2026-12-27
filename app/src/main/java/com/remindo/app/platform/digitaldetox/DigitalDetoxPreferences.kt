package com.remindo.app.platform.digitaldetox

import android.content.Context

/** Device-local Digital Detox rules. Nothing is synchronized to Firebase. */
internal object DigitalDetoxPreferences {
    private const val FILE = "digital_detox_local"
    private const val OPENING_PACKAGES = "opening_packages"
    private const val DOOM_ENABLED = "doom_enabled"
    private const val DOOM_MINUTES = "doom_minutes"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun openingPackages(context: Context): Set<String> =
        prefs(context).getStringSet(OPENING_PACKAGES, emptySet()).orEmpty().toSet()

    fun isOpeningEnabled(context: Context, packageName: String) =
        packageName in openingPackages(context)

    fun setOpeningEnabled(context: Context, packageName: String, enabled: Boolean) {
        val values = openingPackages(context).toMutableSet()
        if (enabled) values += packageName else values -= packageName
        prefs(context).edit().putStringSet(OPENING_PACKAGES, values).apply()
    }

    fun usageMinutes(context: Context, packageName: String) =
        prefs(context).getInt("usage_$packageName", 0)

    fun setUsageMinutes(context: Context, packageName: String, minutes: Int) {
        prefs(context).edit().putInt("usage_$packageName", minutes.coerceIn(0, 180)).apply()
    }

    fun isDoomEnabled(context: Context) =
        prefs(context).getBoolean(DOOM_ENABLED, false)

    fun setDoomEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(DOOM_ENABLED, enabled).apply()
    }

    fun doomMinutes(context: Context) =
        prefs(context).getInt(DOOM_MINUTES, 10).coerceIn(1, 180)

    fun setDoomMinutes(context: Context, minutes: Int) {
        prefs(context).edit().putInt(DOOM_MINUTES, minutes.coerceIn(1, 180)).apply()
    }

    fun monitoredPackages(context: Context): Set<String> {
        val values = prefs(context).all
        val usagePackages = values.keys
            .filter { it.startsWith("usage_") && (values[it] as? Int ?: 0) > 0 }
            .map { it.removePrefix("usage_") }
        return openingPackages(context) + usagePackages
    }

    fun hasAnyRule(context: Context): Boolean =
        monitoredPackages(context).isNotEmpty() || isDoomEnabled(context)
}
