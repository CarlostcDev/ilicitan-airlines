package com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class UserAccountResponse(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String? = null,
    val profilePhotoUrl: String? = null,
    val role: String,
    val hasPassword: Boolean
)