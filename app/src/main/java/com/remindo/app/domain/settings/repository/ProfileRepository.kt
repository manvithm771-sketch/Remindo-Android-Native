package com.remindo.app.domain.settings.repository

import com.remindo.app.domain.settings.model.UserProfile

/**
 * Domain-facing contract for the single Remindo account profile.
 *
 * Implementations own all persistence and legacy migration details. Callers
 * must not depend on Android Context, JSON, SharedPreferences or file paths.
 */
interface ProfileRepository {
    suspend fun getProfile(): UserProfile?

    suspend fun saveProfile(profile: UserProfile)
}
