package com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request

import kotlinx.serialization.Serializable

@Serializable
class SetPasswordRequest(
    val idToken: String,
    val newPassword: String
)