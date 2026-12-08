package com.carlostcdev.ilicitanairlines.ui.screens.search

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.data.remote.dto.response.GlobalFlightDestinationResponse
import com.carlostcdev.ilicitanairlines.model.Airport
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

    val departureAirportsStatus: RequestStatus<List<Airport>> = RequestStatus.Idle,
    val arrivalAirportsStatus: RequestStatus<List<Airport>> = RequestStatus.Idle,
    val globalDestinationsStatus: RequestStatus<List<GlobalFlightDestinationResponse>> = RequestStatus.Idle,
    val selectedOrigin: Airport? = null,
    val selectedDestination: Airport? = null
) {
    val origin: String get() = selectedOrigin?.airportInformation.orEmpty()
    val destination: String get() = selectedDestination?.airportInformation.orEmpty()
    val departureAirports: List<Airport> get() = (departureAirportsStatus as? RequestStatus.Success)?.data.orEmpty()
    val arrivalAirports: List<Airport> get() = (arrivalAirportsStatus as? RequestStatus.Success)?.data.orEmpty()
    val globalDestinations: List<GlobalFlightDestinationResponse> get() = (globalDestinationsStatus as? RequestStatus.Success)?.data.orEmpty()
    val isRoundTrip: Boolean get() = selectedTravelType == TravelType.ROUND_TRIP
    val isOneWay: Boolean get() = selectedTravelType == TravelType.ONE_WAY
    val isGlobalView: Boolean get() = selectedTab == 2
    val isGlobalViewCompleted: Boolean get() = selectedOrigin != null && departureDate != null && (isOneWay || arrivalDate != null)
    val isSearchCompleted: Boolean get() = isGlobalViewCompleted && selectedDestination != null
}