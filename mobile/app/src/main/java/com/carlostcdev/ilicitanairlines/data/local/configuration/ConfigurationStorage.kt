package com.carlostcdev.ilicitanairlines.data.local.configuration

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.carlostcdev.ilicitanairlines.model.Configuration
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.MeasurementType
import com.carlostcdev.ilicitanairlines.model.enums.TimeFormatType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConfigurationStorage @Inject constructor(
    @ApplicationContext context: Context
) {
    private val airportKey = stringPreferencesKey("airport_iata")
    private val cabinClassKey = stringPreferencesKey("cabin_class")
    private val timeFormatKey = stringPreferencesKey("time_format")
    private val measurementKey = stringPreferencesKey("measurement")

    private val dataStore = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        produceFile = { File(context.noBackupFilesDir, "configuration.preferences_pb") }
    )

    val configuration: Flow<Configuration> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences())
            else throw error
        }
        .map { preferences ->
            Configuration(
                airportIata = preferences[airportKey],
                cabinClass = CabinClassType.fromCode(preferences[cabinClassKey].orEmpty()) ?: CabinClassType.ECONOMY,
                timeFormat = TimeFormatType.entries.firstOrNull {
                    it.name == preferences[timeFormatKey]
                } ?: TimeFormatType.HOUR_24,
                measurement = MeasurementType.entries.firstOrNull {
                    it.name == preferences[measurementKey]
                } ?: MeasurementType.METRIC
            )
        }
        .distinctUntilChanged()

    suspend fun setAirport(iata: String?) {
        dataStore.edit {
            if (iata.isNullOrBlank()) it.remove(airportKey)
            else it[airportKey] = iata
        }
    }

    suspend fun setCabinClass(cabinClass: CabinClassType) {
        dataStore.edit { it[cabinClassKey] = cabinClass.name }
    }

    suspend fun setTimeFormat(timeFormat: TimeFormatType) {
        dataStore.edit { it[timeFormatKey] = timeFormat.name }
    }

    suspend fun setMeasurement(measurement: MeasurementType) {
        dataStore.edit { it[measurementKey] = measurement.name }
    }
}