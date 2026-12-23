package com.carlostcdev.ilicitanairlines.model.enums

enum class CabinClassType(
    val index: Int,
    val title: String
) {
    ECONOMY(0, "Economy"),
    PREMIUM(1, "Premium"),
    BUSINESS(2, "Business"),
    FIRST(3, "Primera clase")
}