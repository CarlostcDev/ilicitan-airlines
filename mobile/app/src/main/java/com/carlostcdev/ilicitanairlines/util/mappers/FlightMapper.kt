package com.carlostcdev.ilicitanairlines.util.mappers

import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightOptionResponse
import com.carlostcdev.ilicitanairlines.model.Flight
import com.carlostcdev.ilicitanairlines.model.enums.CommercialFareType

fun FlightFareOptionResponse.toFlight(option: FlightOptionResponse, originCity: String, destinationCity: String): Flight =
    Flight(
        option = option,
        fare = this,
        originCity = originCity,
        destinationCity = destinationCity
    )

fun FlightOptionResponse.toFlights(originCity: String, destinationCity: String): List<Flight> =
    fares.filter { fare -> fare.commercialFares.any { it.code == CommercialFareType.BASIC } }
        .map { it.toFlight(this, originCity, destinationCity) }