package com.carlostcdev.ilicitanairlines.util.state

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

suspend fun <T> request(block: suspend () -> T): RequestStatus<T> {
    currentCoroutineContext().ensureActive()

    val result = try {
        RequestStatus.Success(block())
    } catch (_: IOException) {
        RequestStatus.Error
    } catch (_: HttpException) {
        RequestStatus.Error
    } catch (_: SerializationException) {
        RequestStatus.Error
    }

    currentCoroutineContext().ensureActive()
    return result
}