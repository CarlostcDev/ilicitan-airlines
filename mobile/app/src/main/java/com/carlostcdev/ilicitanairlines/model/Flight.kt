package com.carlostcdev.ilicitanairlines.model

data class Flight(
    val id: String,
    val status: String,
    val iataCode: String,
    val originCode: String,
    val originCity: String,
    val destinationCode: String,
    val destinationCity: String,
    val timeHour: Int,
    val timeMinuts: Int,
    val cabinClass: String,
    val departureDate: String,
    val departureTime: String,
    val arrivalDate: String,
    val arrivalTime: String,
    val price: Double
)