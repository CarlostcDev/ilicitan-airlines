package com.carlostcdev.ilicitanairlines.ui.screens.configuration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.local.configuration.ConfigurationStorage
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.data.remote.airport.repository.AirportRepository
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.MeasurementType
import com.carlostcdev.ilicitanairlines.model.enums.TimeFormatType
import com.carlostcdev.ilicitanairlines.ui.enums.StatusSnackbarType
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.notifySnackbar
import com.carlostcdev.ilicitanairlines.util.state.request
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class ConfigurationViewModel @Inject constructor(
    private val configurationStorage: ConfigurationStorage,
    private val airportRepository: AirportRepository
) : ViewModel() {
    private val airportsStatus = MutableStateFlow<RequestStatus<List<AirportResponse>>>(RequestStatus.Idle)

    val uiState = combine(configurationStorage.configuration, airportsStatus) { configuration, airports ->
        ConfigurationUiState(
            configuration = configuration,
            airportsStatus = airports
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ConfigurationUiState()
    )

    fun loadAirports() {
        if (airportsStatus.value is RequestStatus.Loading) return
        if (airportsStatus.value is RequestStatus.Success) return

        airportsStatus.value = RequestStatus.Loading

        viewModelScope.launch {
            airportsStatus.value = request {
                airportRepository.getDepartureAirports()
            }
        }
    }

    fun onChangeAirport(airport: AirportResponse?) {
        save { configurationStorage.setAirport(airport?.iataCode) }
    }

    fun onChangeCabinClass(cabinClass: CabinClassType) {
        save { configurationStorage.setCabinClass(cabinClass) }
    }

    fun onChangeTimeFormat(timeFormat: TimeFormatType) {
        save { configurationStorage.setTimeFormat(timeFormat) }
    }

    fun onChangeMeasurement(measurement: MeasurementType) {
        save { configurationStorage.setMeasurement(measurement) }
    }

    private fun save(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (_: IOException) {
                notifySnackbar(R.string.settings_save_error, StatusSnackbarType.ERROR)
            }
        }
    }
}