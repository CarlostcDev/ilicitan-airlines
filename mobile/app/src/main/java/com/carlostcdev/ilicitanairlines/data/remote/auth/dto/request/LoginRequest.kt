package com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request

import kotlinx.serialization.Serializable

@Serializable
class LoginRequest(
    val email: String,
    val password: String,
    val clientType: String
)