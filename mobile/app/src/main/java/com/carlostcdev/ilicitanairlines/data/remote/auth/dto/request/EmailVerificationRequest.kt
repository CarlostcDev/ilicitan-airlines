package com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class EmailVerificationRequest(
    val email: String
)