package com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request

import kotlinx.serialization.Serializable

@Serializable
class PasswordResetConfirmRequest(
    val email: String,
    val verificationCode: String,
    val newPassword: String
)