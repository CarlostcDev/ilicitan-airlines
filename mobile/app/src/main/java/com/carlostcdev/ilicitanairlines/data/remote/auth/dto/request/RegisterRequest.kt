package com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val firstName: String,
    val lastName: String,
    val verificationToken: String,
    val password: String,
    val phone: String? = null
)