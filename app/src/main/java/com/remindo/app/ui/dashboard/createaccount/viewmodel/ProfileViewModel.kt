package com.remindo.app.features.profile.presentation

import android.util.Log

import androidx.lifecycle.viewModelScope
import com.remindo.app.core.presentation.state.RemindoUiState
import com.remindo.app.core.presentation.state.RemindoViewModel
import com.remindo.app.domain.settings.model.UserProfile
import com.remindo.app.domain.settings.repository.ProfileRepository
import kotlinx.coroutines.launch

/**
 * Owns the profile screen's editable state and delegates persistence to the
 * ProfileRepository. No Android Context or storage implementation is exposed.
 */
class ProfileViewModel(
    private val repository: ProfileRepository
) : RemindoViewModel<ProfileFeatureState, ProfileFeatureEvent>(ProfileFeatureState()) {

    init {
        loadProfile()
    }

    fun updateName(value: String) {
        updateUiState { it.copy(name = value) }
    }

    fun updatePhoneNumber(value: String) {
        updateUiState { it.copy(phoneNumber = value) }
    }

    fun updateEmail(value: String) {
        updateUiState { it.copy(email = value) }
    }

    fun updateCity(value: String) {
        updateUiState { it.copy(city = value) }
    }

    fun loadProfile() {
        viewModelScope.launch {
            updateUiState { it.copy(profile = RemindoUiState.Loading) }
            try {
                val profile = repository.getProfile()
                updateUiState {
                    it.copy(
                        profile = RemindoUiState.Success(profile),
                        name = profile?.name.orEmpty(),
                        phoneNumber = profile?.phoneNumber.orEmpty(),
                        email = profile?.email.orEmpty(),
                        city = profile?.city.orEmpty()
                    )
                }
            } catch (error: Exception) {
                Log.e("RemindoOnboarding", "PROFILE_LOAD_FAILED", error)
                updateUiState {
                    it.copy(profile = RemindoUiState.Error("Unable to load your profile."))
                }
                sendUiEvent(ProfileFeatureEvent.ShowMessage("Unable to load your profile."))
            }
        }
    }

    /** Saves the entered profile using the email returned by Firebase Google authentication. */
    fun saveProfileWithGoogleEmail(googleEmail: String) {
        val current = uiState.value
        if (current.isSaving) return

        val name = current.name.trim()
        val phoneNumber = current.phoneNumber.trim()
        val email = googleEmail.trim()
        val city = current.city.trim()

        when {
            name.isBlank() -> emitMessage("Enter your name before continuing.")
            !phoneNumber.matches(Regex("^[0-9]{10}$")) ->
                emitMessage("Enter a valid 10-digit phone number before continuing.")
            !EMAIL_PATTERN.matches(email) ->
                emitMessage("The selected Google account did not provide a valid email address.")
            city.isBlank() -> emitMessage("Enter your city before continuing.")
            else -> persistProfile(
                UserProfile(
                    name = name,
                    phoneNumber = phoneNumber,
                    email = email,
                    city = city,
                    createdAt = (current.profile as? RemindoUiState.Success)
                        ?.data
                        ?.createdAt
                        ?: 0L
                )
            )
        }
    }

    fun saveProfile() {
        Log.i("RemindoOnboarding", "SAVE_TAPPED")
        com.remindo.app.app.navigation.OnboardingNavigationTrace.record("SAVE tapped")
        val current = uiState.value
        if (current.isSaving) return

        val name = current.name.trim()
        val phoneNumber = current.phoneNumber.trim()
        val email = current.email.trim()
        val city = current.city.trim()

        when {
            name.isBlank() -> emitMessage("Enter your name.")
            !phoneNumber.matches(Regex("^[0-9]{10}$")) ->
                emitMessage("Enter a valid 10-digit phone number.")
            !EMAIL_PATTERN.matches(email) ->
                emitMessage("Enter a valid email address.")
            city.isBlank() -> emitMessage("Enter your city.")
            else -> persistProfile(
                UserProfile(
                    name = name,
                    phoneNumber = phoneNumber,
                    email = email,
                    city = city,
                    createdAt = (current.profile as? RemindoUiState.Success)
                        ?.data
                        ?.createdAt
                        ?: 0L
                )
            )
        }
    }

    private fun persistProfile(profile: UserProfile) {
        updateUiState { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                // Persist once, then publish the saved profile immediately.
                // A second repository read here delayed the ProfileSaved event
                // and therefore delayed navigation to the Permissions screen.
                val savedProfile = profile.copy(
                    email = profile.email.trim().lowercase(java.util.Locale.ROOT),
                    createdAt = profile.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis()
                )
                repository.saveProfile(savedProfile)
                Log.i("RemindoOnboarding", "PROFILE_REPOSITORY_SAVE_OK")
                com.remindo.app.app.navigation.OnboardingNavigationTrace.record("PROFILE repository save OK")
                updateUiState {
                    it.copy(
                        profile = RemindoUiState.Success(savedProfile),
                        name = savedProfile.name,
                        phoneNumber = savedProfile.phoneNumber,
                        email = savedProfile.email,
                        city = savedProfile.city,
                        isSaving = false
                    )
                }
                Log.i("RemindoOnboarding", "PROFILE_SAVED_EVENT_EMIT")
                com.remindo.app.app.navigation.OnboardingNavigationTrace.record("PROFILE saved event emitted")
                sendUiEvent(ProfileFeatureEvent.ProfileSaved)
            } catch (error: Exception) {
                Log.e("RemindoOnboarding", "PROFILE_SAVE_FAILED", error)
                com.remindo.app.app.navigation.OnboardingNavigationTrace.record("PROFILE SAVE FAILED: ${error.javaClass.simpleName}")
                updateUiState { it.copy(isSaving = false) }
                sendUiEvent(ProfileFeatureEvent.ShowMessage("Unable to save your profile. Please try again."))
            }
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            sendUiEvent(ProfileFeatureEvent.ShowMessage(message))
        }
    }

    private companion object {
        val EMAIL_PATTERN = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
