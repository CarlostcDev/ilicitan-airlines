package com.carlostcdev.ilicitanairlines.model

data class Passenger(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val documentNumber: String,
    val documentExpiration: String
) {
    val fullName: String get() = "$lastName, $firstName"
    val fullDocument: String get() = "$documentNumber · $documentExpiration"
}