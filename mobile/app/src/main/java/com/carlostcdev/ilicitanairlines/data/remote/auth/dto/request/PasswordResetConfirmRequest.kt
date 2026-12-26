package com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request

import kotlinx.serialization.Serializable

@Serializable
class PasswordResetConfirmRequest(
    val token: String,
    val newPassword: String
)