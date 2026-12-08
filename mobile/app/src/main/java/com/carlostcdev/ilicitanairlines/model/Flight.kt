package com.carlostcdev.ilicitanairlines.model

import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightFareOptionResponse
import com.carlostcdev.ilicitanairlines.data.remote.flight.dto.response.FlightOptionResponse
import java.time.format.DateTimeFormatter
import java.util.Locale

data class Flight(
    val option: FlightOptionResponse,
    val fare: FlightFareOptionResponse,
    val originCity: String,
    val destinationCity: String
) {
    val id: Long get() = option.id
    val fareId: Long get() = fare.id
    val iataCode: String get() = option.flightNumber
    val originCode: String get() = option.originIata
    val destinationCode: String get() = option.destinationIata
    val timeHour: Int get() = (option.durationMinutes / 60).toInt()
    val timeMinuts: Int get() = (option.durationMinutes % 60).toInt()
    val cabinClass: String get() = fare.cabinClassName
    val departureDate: String get() = (option.estimatedDepartureTime ?: option.departureTime).format(DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH))
    val departureTime: String get() = (option.estimatedDepartureTime ?: option.departureTime).format(DateTimeFormatter.ofPattern("HH:mm"))
    val arrivalDate: String get() = (option.estimatedArrivalTime ?: option.arrivalTime).format(DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH))
    val arrivalTime: String get() = (option.estimatedArrivalTime ?: option.arrivalTime).format(DateTimeFormatter.ofPattern("HH:mm"))
    val price: Double get() = fare.basePrice
    val totalPrice: Double get() = fare.totalBasePrice
    val availableSeats: Int get() = fare.availableSeats
    val currency: String get() = fare.currency
    val status: String get() = when (option.status) {
        "SCHEDULED" -> "En hora"
        "DELAYED" -> "Con retraso"
        "CANCELLED" -> "Cancelado"
        else -> option.status
    }
}