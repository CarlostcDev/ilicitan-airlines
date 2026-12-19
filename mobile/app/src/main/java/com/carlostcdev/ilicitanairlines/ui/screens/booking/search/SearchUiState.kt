package com.carlostcdev.ilicitanairlines.ui.screens.booking.search

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.GlobalFlightDestinationResponse
import com.carlostcdev.ilicitanairlines.ui.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.ui.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.state.RequestStatus
import java.time.LocalDate

data class SearchUiState(
    val selectedTab: Int = TravelType.ROUND_TRIP.index,
    val selectedTravelType: TravelType = TravelType.ROUND_TRIP,
    val selectedCabinClass: CabinClassType = CabinClassType.ECONOMY,

    @param:StringRes
    val originError: Int? = null,

    @param:StringRes
    val destinationError: Int? = null,

    val departureDate: LocalDate? = null,
    @param:StringRes
    val departureError: Int? = null,

    val arrivalDate: LocalDate? = null,
    @param:StringRes
    val arrivalError: Int? = null,

    val departureAirportsStatus: RequestStatus<List<AirportResponse>> = RequestStatus.Idle,
    val arrivalAirportsStatus: RequestStatus<List<AirportResponse>> = RequestStatus.Idle,
    val globalDestinationsStatus: RequestStatus<List<GlobalFlightDestinationResponse>> = RequestStatus.Idle,
    val selectedOrigin: AirportResponse? = null,
    val selectedDestination: AirportResponse? = null,

    val passengers: Int = 1,
    val minorPassengers: Int = 0
) {
    val origin: String get() = selectedOrigin?.locationInformation.orEmpty()
    val destination: String get() = selectedDestination?.locationInformation.orEmpty()
    val departureAirportResponses: List<AirportResponse> get() = (departureAirportsStatus as? RequestStatus.Success)?.data.orEmpty()
    val arrivalAirportResponses: List<AirportResponse> get() = (arrivalAirportsStatus as? RequestStatus.Success)?.data.orEmpty()
    val globalDestinations: List<GlobalFlightDestinationResponse> get() = (globalDestinationsStatus as? RequestStatus.Success)?.data.orEmpty()
    val isRoundTrip: Boolean get() = selectedTravelType == TravelType.ROUND_TRIP
    val isOneWay: Boolean get() = selectedTravelType == TravelType.ONE_WAY
    val isGlobalView: Boolean get() = selectedTab == 2
    val isGlobalViewCompleted: Boolean get() = selectedOrigin != null && departureDate != null && (isOneWay || arrivalDate != null)
    val isSearchCompleted: Boolean get() = isGlobalViewCompleted && selectedDestination != null
    val totalPassengers: Int get() = passengers + minorPassengers
}