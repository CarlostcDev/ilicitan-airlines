package com.carlostcdev.ilicitanairlines.ui.screens.booking.search

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response.AirportResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.GlobalFlightDestinationResponse
import com.carlostcdev.ilicitanairlines.model.enums.CabinClassType
import com.carlostcdev.ilicitanairlines.model.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.enums.SearchTab
import com.carlostcdev.ilicitanairlines.util.rules.BookingRules
import com.carlostcdev.ilicitanairlines.util.state.RequestStatus
import com.carlostcdev.ilicitanairlines.util.state.dataOrEmpty
import java.time.LocalDate

data class SearchUiState(
    val selectedTab: SearchTab = SearchTab.ROUND_TRIP,
    val selectedTravelType: TravelType = TravelType.ROUND_TRIP,
    val selectedCabinClass: CabinClassType = CabinClassType.ECONOMY,
    val departureDate: LocalDate? = null,
    val arrivalDate: LocalDate? = null,
    val departureAirportsStatus: RequestStatus<List<AirportResponse>> = RequestStatus.Idle,
    val arrivalAirportsStatus: RequestStatus<List<AirportResponse>> = RequestStatus.Idle,
    val globalDestinationsStatus: RequestStatus<List<GlobalFlightDestinationResponse>> = RequestStatus.Idle,
    val selectedOrigin: AirportResponse? = null,
    val selectedDestination: AirportResponse? = null,
    val passengers: Int = BookingRules.MIN_ADULT_PASSENGERS,
    val minorPassengers: Int = BookingRules.MIN_MINOR_PASSENGERS,
    @param:StringRes val originError: Int? = null,
    @param:StringRes val destinationError: Int? = null,
    @param:StringRes val departureError: Int? = null,
    @param:StringRes val arrivalError: Int? = null,
) {
    val origin: String get() = selectedOrigin?.locationInformation.orEmpty()
    val destination: String get() = selectedDestination?.locationInformation.orEmpty()
    val departureAirportResponses: List<AirportResponse> get() = departureAirportsStatus.dataOrEmpty()
    val arrivalAirportResponses: List<AirportResponse> get() = arrivalAirportsStatus.dataOrEmpty()
    val globalDestinations: List<GlobalFlightDestinationResponse> get() = globalDestinationsStatus.dataOrEmpty()
    val isRoundTrip: Boolean get() = selectedTravelType == TravelType.ROUND_TRIP
    val isOneWay: Boolean get() = selectedTravelType == TravelType.ONE_WAY
    val isGlobalView: Boolean get() = selectedTab == SearchTab.GLOBAL
    val isGlobalViewCompleted: Boolean get() = selectedOrigin != null && departureDate != null &&
            (isOneWay || (arrivalDate != null && !arrivalDate.isBefore(departureDate))) &&
            BookingRules.isValidPassengerCount(passengers, minorPassengers)
    val isSearchCompleted: Boolean get() = isGlobalViewCompleted && selectedDestination != null
    val totalPassengers: Int get() = passengers + minorPassengers
}