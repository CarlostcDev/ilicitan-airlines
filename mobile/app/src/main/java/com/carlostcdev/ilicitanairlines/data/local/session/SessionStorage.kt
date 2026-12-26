package com.carlostcdev.ilicitanairlines.data.local.session

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionStorage @Inject constructor(
    @ApplicationContext context: Context,
    private val sessionCrypto: SessionCrypto
) {
    private companion object {
        const val PERSIST_SESSION = false
        val SESSION_KEY = stringPreferencesKey("session")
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
        dataStore.edit { it.remove(SESSION_KEY) }
    }
}