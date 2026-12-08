package com.carlostcdev.ilicitanairlines.data.remote.airport.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class AirportResponse(
    val id: Long,
    val iataCode: String,
    val cityName: String,
    val airportName: String,
    val countryIsoCode: String,
    val cityBannerUrl: String,
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    val airportInformation: String get() = "$iataCode, $airportName"
    val locationInformation: String get() = "$cityName, $countryIsoCode"
}