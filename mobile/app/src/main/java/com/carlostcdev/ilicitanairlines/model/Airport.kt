package com.carlostcdev.ilicitanairlines.model

data class Airport(
    val id: Long,
    val iataCode: String,
    val cityName: String,
    val airportName: String,
    val countryIsoCode: String,
    val cityBannerUrl: String
)
