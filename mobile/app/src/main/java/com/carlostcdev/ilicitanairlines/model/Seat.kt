package com.carlostcdev.ilicitanairlines.model

data class Seat(
    val flightSeatId: Long,
    val number: Int,
    val letter: Char,
    val cabinClass: String,
    val price: Double = 0.0
) {
    val value get(): String = "$number$letter"
}