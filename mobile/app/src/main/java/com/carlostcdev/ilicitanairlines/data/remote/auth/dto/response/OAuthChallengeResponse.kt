package com.carlostcdev.ilicitanairlines.data.remote.auth.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class OAuthChallengeResponse(
    val nonce: String,
    val expiresIn: Long
)