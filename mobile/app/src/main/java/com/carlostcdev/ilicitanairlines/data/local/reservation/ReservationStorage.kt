package com.carlostcdev.ilicitanairlines.data.local.reservation

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.carlostcdev.ilicitanairlines.data.local.session.SessionCrypto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReservationStorage @Inject constructor(
    @ApplicationContext context: Context,
    private val sessionCrypto: SessionCrypto,
    private val json: Json
) {
    private val reservationsKey = stringPreferencesKey("reservations")
    private val dataStore = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        produceFile = { File(context.noBackupFilesDir, "reservations.preferences_pb") }
    )

    suspend fun getReservations(): List<SavedReservation> = withContext(Dispatchers.IO) {
        decode(dataStore.data.first()[reservationsKey])
    }

    suspend fun save(reservation: SavedReservation) = update {
        it.filterNot { saved -> saved.reservationId == reservation.reservationId } + reservation
    }

    suspend fun remove(reservationId: Long) = update {
        it.filterNot { saved -> saved.reservationId == reservationId }
    }

    private suspend fun update(transform: (List<SavedReservation>) -> List<SavedReservation>) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                val reservations = transform(decode(it[reservationsKey]))
                if (reservations.isEmpty()) it.remove(reservationsKey)
                else it[reservationsKey] = sessionCrypto.encrypt(json.encodeToString(reservations))
            }
        }
    }

    private fun decode(encrypted: String?): List<SavedReservation> = try {
        encrypted?.let { json.decodeFromString<List<SavedReservation>>(sessionCrypto.decrypt(it)) }.orEmpty()
    } catch (e: IllegalArgumentException) {
        throw SerializationException("Invalid stored reservations", e)
    }
}
