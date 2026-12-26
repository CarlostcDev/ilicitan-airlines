package com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request

import kotlinx.serialization.Serializable

@Serializable
class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)