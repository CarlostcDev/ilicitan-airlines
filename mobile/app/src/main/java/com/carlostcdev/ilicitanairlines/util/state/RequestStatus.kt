package com.carlostcdev.ilicitanairlines.util.state

import androidx.annotation.StringRes
import com.carlostcdev.ilicitanairlines.R

sealed interface RequestStatus<out T> {
    data object Idle: RequestStatus<Nothing>
    data object Loading: RequestStatus<Nothing>
    data class Error(val type: RequestErrorType, val httpCode: Int? = null) : RequestStatus<Nothing> {
        val messageRes: Int get() = type.messageRes
        val isRetryable: Boolean get() = type.isRetryable
    }
    data class Success<T>(val data: T): RequestStatus<T>

    fun dataOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }
}

enum class RequestErrorType(@param:StringRes val messageRes: Int, val isRetryable: Boolean) {
    CONNECTION(R.string.error_request_connection, true),
    TIMEOUT(R.string.error_request_timeout, true),
    SERVER(R.string.error_request_server, true),
    RATE_LIMIT(R.string.error_request_rate_limit, true),
    UNAUTHORIZED(R.string.error_request_unauthorized, false),
    FORBIDDEN(R.string.error_request_forbidden, false),
    NOT_FOUND(R.string.error_request_not_found, false),
    INVALID_REQUEST(R.string.error_request_invalid, false),
    INVALID_RESPONSE(R.string.error_request_invalid_response, false),
    SECURE_CONNECTION(R.string.error_request_secure_connection, false),
    UNKNOWN(R.string.error_request_unknown, false)
}

fun <T> RequestStatus<List<T>>.dataOrEmpty(): List<T> = dataOrNull().orEmpty()