package com.remindo.app.platform.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

/**
 * Performs Google Identity Services sign-in and exchanges the Google ID token
 * for a Firebase Authentication session.
 */
object GoogleFirebaseSignIn {
    suspend fun signIn(context: Context): FirebaseUser {
        val serverClientId = context.getString(com.remindo.app.R.string.default_web_client_id)
        require(serverClientId.isNotBlank()) {
            "The Firebase web OAuth client ID is missing. Check app/google-services.json."
        }

        val googleOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        val credentialManager = CredentialManager.create(context)
        val result = credentialManager.getCredential(
            context = context,
            request = request
        )

        val credential = result.credential
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw IllegalStateException("Google did not return a valid ID-token credential.")
        }

        val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(googleToken.idToken, null)
        val authResult = FirebaseAuth.getInstance()
            .signInWithCredential(firebaseCredential)
            .await()

        return authResult.user
            ?: throw IllegalStateException("Firebase completed sign-in without returning a user.")
    }
}
