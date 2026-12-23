package com.carlostcdev.ilicitanairlines.util.state

sealed interface RequestStatus<out T> {
    data object Idle : RequestStatus<Nothing>
    data object Loading : RequestStatus<Nothing>
    data object Error : RequestStatus<Nothing>
    data class Success<T>(val data: T) : RequestStatus<T>

    fun dataOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }
}

fun <T> RequestStatus<List<T>>.dataOrEmpty(): List<T> = dataOrNull().orEmpty()