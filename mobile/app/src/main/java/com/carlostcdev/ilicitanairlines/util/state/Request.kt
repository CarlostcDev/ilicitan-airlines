package com.carlostcdev.ilicitanairlines.util.state

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.security.GeneralSecurityException
import javax.net.ssl.SSLException

suspend fun <T> request(
    onError: (RequestStatus.Error) -> Unit = ::notifyRequestError,
    block: suspend () -> T
): RequestStatus<T> {
    currentCoroutineContext().ensureActive()

    val result = try {
        RequestStatus.Success(block())
    } catch (_: SocketTimeoutException) {
        RequestStatus.Error(RequestErrorType.TIMEOUT)
    } catch (_: SSLException) {
        RequestStatus.Error(RequestErrorType.SECURE_CONNECTION)
    } catch (_: IOException) {
        RequestStatus.Error(RequestErrorType.CONNECTION)
    } catch (e: HttpException) {
        val type = when (e.code()) {
            401 -> RequestErrorType.UNAUTHORIZED
            403 -> RequestErrorType.FORBIDDEN
            404 -> RequestErrorType.NOT_FOUND
            408 -> RequestErrorType.TIMEOUT
            429 -> RequestErrorType.RATE_LIMIT
            in 400..499 -> RequestErrorType.INVALID_REQUEST
            in 500..599 -> RequestErrorType.SERVER
            else -> RequestErrorType.UNKNOWN
        }

        RequestStatus.Error(type, e.code())
    } catch (_: GeneralSecurityException) {
        RequestStatus.Error(RequestErrorType.UNKNOWN)
    } catch (_: SerializationException) {
        RequestStatus.Error(RequestErrorType.INVALID_RESPONSE)
    }

    currentCoroutineContext().ensureActive()
    if (result is RequestStatus.Error) onError(result)
    return result
}