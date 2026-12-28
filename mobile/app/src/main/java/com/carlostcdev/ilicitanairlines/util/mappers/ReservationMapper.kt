package com.carlostcdev.ilicitanairlines.util.mappers

import com.carlostcdev.ilicitanairlines.data.remote.reservation.dto.request.CreateReservationRequest
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.enums.FlightType
import com.carlostcdev.ilicitanairlines.ui.screens.booking.BookingUiState

fun BookingUiState.toReservationRequest(
    token: String,
    email: String?,
    phone: String?
): CreateReservationRequest {
    fun segment(flight: Flight, flightType: FlightType) = CreateReservationRequest.Segment(
        fareId = flight.fareId,
        commercialFareId = flight.commercialFareId,
        passengers = confirmedPassengers.map { passenger ->
            CreateReservationRequest.PassengerSelection(
                passengerNumber = passenger.passengerNumber,
                seatId = seats[flightType].getValue(passenger.passengerNumber)?.flightSeatId,
                baggageOptionIds = baggages[flightType].getValue(passenger.passengerNumber)
                    .filterNot { it.included || it.price == 0.0 }
                    .map { it.id }
                    .distinct()
                    .sorted()
            )
        }
    )

    return CreateReservationRequest(
        checkoutToken = token,
        contactEmail = email,
        contactPhone = phone,
        adultPassengers = adultPassengers,
        minorPassengers = minorPassengers,
        passengers = confirmedPassengers.map {
            CreateReservationRequest.Passenger(
                passengerNumber = it.passengerNumber,
                firstName = it.firstName,
                lastName = it.lastName,
                birthDate = it.birthDate,
                gender = it.gender,
                nationalityCountry = it.nationalityCountry,
                documentType = it.documentType,
                documentNumber = it.documentNumber,
                issuingCountry = it.issuingCountry,
                documentExpiryDate = it.documentExpiryDate
            )
        },
        segments = buildList {
            add(segment(requireNotNull(outboundFlight), FlightType.OUTBOUND))
            if (isRoundTrip) add(segment(requireNotNull(inboundFlight), FlightType.INBOUND))
        }
    )
}
