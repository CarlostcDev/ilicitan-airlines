package com.carlostcdev.ilicitanairlines.data.local.session

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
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
    private val sessionCrypto: SessionCrypto,
    private val json: Json
) {
    private companion object {
        const val PERSIST_SESSION = true
        val SESSION_KEY = stringPreferencesKey("session")
        val CHECKOUT_KEY = stringPreferencesKey("checkout")
    }

    private val dataStore = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        produceFile = { File(context.noBackupFilesDir, "session.preferences_pb") }
    )

    suspend fun saveSession(session: StoredSession) {
        if (PERSIST_SESSION) save(SESSION_KEY, session)
    }

    suspend fun getSession(): StoredSession? = if (PERSIST_SESSION) read(SESSION_KEY) else null

    suspend fun clearSession() {
        dataStore.edit {
            it.remove(SESSION_KEY)
            it.remove(CHECKOUT_KEY)
        }
    }

    suspend fun saveCheckout(checkout: StoredCheckout) = save(CHECKOUT_KEY, checkout)

    suspend fun getCheckout(): StoredCheckout? = read(CHECKOUT_KEY)

    suspend fun clearCheckout() {
        dataStore.edit { it.remove(CHECKOUT_KEY) }
    }

    private suspend inline fun <reified T> save(key: Preferences.Key<String>, value: T) {
        val encrypted = withContext(Dispatchers.IO) {
            sessionCrypto.encrypt(json.encodeToString(value))
        }
        dataStore.edit { it[key] = encrypted }
    }

    private suspend inline fun <reified T> read(key: Preferences.Key<String>): T? {
        val encrypted = dataStore.data.first()[key] ?: return null
        return withContext(Dispatchers.IO) {
            json.decodeFromString<T>(sessionCrypto.decrypt(encrypted))
        }
    }
}
