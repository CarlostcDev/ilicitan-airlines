package com.carlostcdev.ilicitanairlines.model

import kotlinx.serialization.Serializable

@Serializable
data class Airport(
    val id: Long,
    val iataCode: String,
    val cityName: String,
    val airportName: String,
    val countryIsoCode: String,
    val cityBannerUrl: String
) {
    val airportInformation: String get() = "$iataCode, $airportName"
    val locationInformation: String get() = "$cityName, $countryIsoCode"
}
