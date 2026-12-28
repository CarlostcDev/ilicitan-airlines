package com.carlostcdev.ilicitanairlines.model

import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.CommercialFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightOptionResponse
import com.carlostcdev.ilicitanairlines.model.enums.CommercialFareType
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightDate
import com.carlostcdev.ilicitanairlines.util.extensions.formatFlightTime

data class Flight(
    val option: FlightOptionResponse,
    val fare: FlightFareOptionResponse,
    val originCity: String,
    val destinationCity: String,
    val commercialFare: CommercialFareOptionResponse = fare.commercialFares.first { it.code == CommercialFareType.BASIC }
) {
    val id: Long get() = option.id
    val fareId: Long get() = fare.id
    val commercialFareId: Long get() = commercialFare.id
    val commercialFares: List<CommercialFareOptionResponse> get() = fare.commercialFares
    val iataCode: String get() = option.flightNumber
    val originCode: String get() = option.originIata
    val destinationCode: String get() = option.destinationIata
    val timeHour: Int get() = (option.durationMinutes / 60).toInt()
    val timeMinuts: Int get() = (option.durationMinutes % 60).toInt()
    val cabinClass: String get() = fare.cabinClassName
    val departureDate: String get() = (option.estimatedDepartureTime ?: option.departureTime).formatFlightDate()
    val departureTime: String get() = (option.estimatedDepartureTime ?: option.departureTime).formatFlightTime()
    val arrivalDate: String get() = (option.estimatedArrivalTime ?: option.arrivalTime).formatFlightDate()
    val arrivalTime: String get() = (option.estimatedArrivalTime ?: option.arrivalTime).formatFlightTime()
    val aircraftModel: String get() = option.aircraftModel
    val price: Double get() = commercialFare.price
    val totalPrice: Double get() = commercialFare.totalPrice
    val status: String get() = option.status

    fun withCommercialFare(commercialFareId: Long): Flight = copy(commercialFare = commercialFares.first { it.id == commercialFareId })
}