package com.carlostcdev.ilicitanairlines.data.local.session

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.response.ReservationCheckoutResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
class StoredCheckout(
    val sessionKey: String,
    val checkoutToken: String,
    val reservation: ReservationCheckoutResponse,
    val hasCheckoutStarted: Boolean = true
)

@Singleton
class SessionStorage @Inject constructor(
    @ApplicationContext context: Context,
    private val sessionCrypto: SessionCrypto
) {
    private companion object {
        const val PERSIST_SESSION = false
        val SESSION_KEY = stringPreferencesKey("session")
        val CHECKOUT_KEY = stringPreferencesKey("checkout")
    }

    private val dataStore = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        produceFile = { File(context.noBackupFilesDir, "session.preferences_pb") }
    )

    suspend fun saveSession(session: StoredSession) {
        if (!PERSIST_SESSION) return
        val encrypted = withContext(Dispatchers.IO) {
            sessionCrypto.encrypt(Json.encodeToString<StoredSession>(session))
        }
        dataStore.edit { it[SESSION_KEY] = encrypted }
    }

    suspend fun getSession(): StoredSession? {
        if (!PERSIST_SESSION) return null
        val encrypted = dataStore.data.first()[SESSION_KEY] ?: return null
        return withContext(Dispatchers.IO) {
            Json.decodeFromString<StoredSession>(sessionCrypto.decrypt(encrypted))
        }
    }

    suspend fun clearSession() {
        dataStore.edit {
            it.remove(SESSION_KEY)
            it.remove(CHECKOUT_KEY)
        }
    }

    suspend fun saveCheckout(checkout: StoredCheckout) {
        val encrypted = withContext(Dispatchers.IO) {
            sessionCrypto.encrypt(Json.encodeToString(checkout))
        }
        dataStore.edit { it[CHECKOUT_KEY] = encrypted }
    }

    suspend fun getCheckout(): StoredCheckout? {
        val encrypted = dataStore.data.first()[CHECKOUT_KEY] ?: return null
        return withContext(Dispatchers.IO) {
            Json.decodeFromString<StoredCheckout>(sessionCrypto.decrypt(encrypted))
        }
    }

    suspend fun clearCheckout() {
        dataStore.edit { it.remove(CHECKOUT_KEY) }
    }
}
