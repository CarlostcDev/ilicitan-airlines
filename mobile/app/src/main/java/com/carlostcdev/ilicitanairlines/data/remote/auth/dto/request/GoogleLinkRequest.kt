package com.carlostcdev.ilicitanairlines.data.remote.auth.dto.request

import kotlinx.serialization.Serializable

@Serializable
class GoogleLinkRequest(
    val idToken: String,
    val password: String
)