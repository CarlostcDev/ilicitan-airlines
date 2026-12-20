package com.carlostcdev.ilicitanairlines.data.auth

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.carlostcdev.ilicitanairlines.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import javax.inject.Inject

class GoogleAuthManager @Inject constructor() {
    suspend fun getCredential(activity: Activity, nonce: String): GoogleIdTokenCredential {
        val googleOption = GetSignInWithGoogleOption.Builder(activity.getString(R.string.google_server_client_id)).setNonce(nonce).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(googleOption).build()
        val credential = CredentialManager.create(activity).getCredential(context = activity, request = request).credential
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            return GoogleIdTokenCredential.createFrom(credential.data)
        }
        throw IllegalStateException("Credencial de Google no válida")
    }
}