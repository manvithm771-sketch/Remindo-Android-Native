package com.pixel.callreminderprototype.features.profile.data.repository

import androidx.room.withTransaction
import com.pixel.callreminderprototype.core.data.local.room.RemindoDatabase
import com.pixel.callreminderprototype.core.data.local.room.toDomain
import com.pixel.callreminderprototype.core.data.local.room.toEntity
import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile
import com.pixel.callreminderprototype.features.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/** Room-backed local profile repository. */
class ProfileRepositoryImpl(private val database: RemindoDatabase) : ProfileRepository {
    override suspend fun getProfile(): UserProfile? = withContext(Dispatchers.IO) {
        database.userProfileDao().get()?.toDomain()
    }

    override suspend fun saveProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        val normalized = profile.copy(
            name = profile.name.trim(),
            phoneNumber = profile.phoneNumber.trim(),
            email = profile.email.trim().lowercase(Locale.ROOT),
            city = profile.city.trim(),
            createdAt = profile.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis()
        )
        require(
            normalized.name.isNotBlank() &&
                normalized.phoneNumber.isNotBlank() &&
                normalized.email.isNotBlank() &&
                normalized.city.isNotBlank()
        ) { "Name, phone number, email and city are required" }
        database.userProfileDao().save(normalized.toEntity())
    }
}
