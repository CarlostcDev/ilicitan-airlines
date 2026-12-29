package com.carlostcdev.ilicitanairlines.ui.screens.booking.seats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlostcdev.ilicitanairlines.data.remote.seat.repository.SeatRepository
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.SeatAssignments
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState
import com.carlostcdev.ilicitanairlines.util.mappers.toSeat
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.request
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeatsViewModel @Inject constructor(
    private val seatRepository: SeatRepository
) : ViewModel() {
    private val seatMapJobs = mutableMapOf<FlightType, Job>()
    private var flights = emptyMap<FlightType, Flight>()

    private val _uiState = MutableStateFlow(SeatsUiState())
    val uiState = _uiState.asStateFlow()

    fun restoreSelection(booking: BookingUiState) {
        seatMapJobs.values.forEach { it.cancel() }
        seatMapJobs.clear()

        flights = FlightType.entries.mapNotNull { type ->
            booking[type]?.takeIf { type == FlightType.OUTBOUND || booking.isRoundTrip }?.let { type to it }
        }.toMap()

        val passengers = 1..booking.totalPassengers

        _uiState.value = SeatsUiState(
            totalPassengers = booking.totalPassengers,
            isRoundTrip = booking.isRoundTrip,
            seats = SeatAssignments(
                outbound = passengers.associateWith { booking.seats.outbound[it] },
                inbound = if (booking.isRoundTrip) passengers.associateWith { booking.seats.inbound[it] } else emptyMap()
            )
        )
        loadSeatMap(FlightType.OUTBOUND)
    }

    private fun loadSeatMap(flightType: FlightType, force: Boolean = false) {
        val flight = flights[flightType] ?: return
        val cabinClass = CabinClassType.fromCode(flight.fare.cabinClassCode) ?: return
        val status = _uiState.value.seatMaps[flightType]
        if (!force && (status is RequestStatus.Success || status == RequestStatus.Loading)) return

        seatMapJobs[flightType]?.cancel()
        _uiState.update { it.copy(seatMaps = it.seatMaps + (flightType to RequestStatus.Loading)) }

        seatMapJobs[flightType] = viewModelScope.launch {
            val result = request(onError = {}) {
                seatRepository.getSeatMap(flight.id, flight.fare.cabinClassCode, flight.commercialFareId)
            }
            _uiState.update { state ->
                val available = result.dataOrNull()?.seats?.filter { it.available }?.associateBy { it.id }
                var seats = state.seats
                var changed = false

                if (available != null) {
                    state.seats[flightType].forEach { (number, previous) ->
                        if (previous != null) {
                            val updated = available[previous.flightSeatId]?.toSeat(cabinClass)
                            changed = changed || updated == null
                            seats = seats.select(flightType, number, updated)
                        }
                    }
                }

                state.copy(
                    seats = seats,
                    seatMaps = state.seatMaps + (flightType to result),
                    changedFlights = if (changed) state.changedFlights + flightType else state.changedFlights
                )
            }
        }
    }

    fun retrySeatMap() = loadSeatMap(_uiState.value.flightType, force = true)

    fun onChangePassenger(number: Int) {
        _uiState.update { state ->
            if (number !in 1..state.totalPassengers) state
            else state.copy(activePassengers = state.activePassengers + (state.flightType to number))
        }
    }

    fun onSelectSeat(seatId: Long) {
        _uiState.update { state ->
            val seat = state.seatMapStatus.dataOrNull()?.seats?.firstOrNull { it.id == seatId && it.available } ?: return@update state
            val flight = flights[state.flightType] ?: return@update state
            val cabinClass = CabinClassType.fromCode(flight.fare.cabinClassCode) ?: return@update state

            state.copy(seats = state.seats.select(state.flightType, state.passengerNumber, seat.toSeat(cabinClass)))
        }
    }

    fun onRandomSeat() {
        _uiState.update { state ->
            state.copy(seats = state.seats.select(state.flightType, state.passengerNumber, null))
        }
    }

    fun onNextFlight() {
        val state = _uiState.value
        if (!state.hasNextFlight || !state.canContinue || FlightType.INBOUND !in flights) return

        _uiState.update { it.copy(flightType = FlightType.INBOUND) }
        loadSeatMap(FlightType.INBOUND)
    }

    fun onBackToOutbound(): Boolean {
        if (_uiState.value.flightType != FlightType.INBOUND) return false

        _uiState.update { it.copy(flightType = FlightType.OUTBOUND) }
        loadSeatMap(FlightType.OUTBOUND)
        return true
    }
}
