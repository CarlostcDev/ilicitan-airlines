package com.carlostcdev.ilicitanairlines.util.state

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals
import com.carlostcdev.ilicitanairlines.ui.enums.StatusSnackbarType
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

data class SnackbarEvent(
    @StringRes val messageRes: Int,
    val type: StatusSnackbarType
)

data class StatusSnackbarVisuals(
    override val message: String,
    val type: StatusSnackbarType,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = true,
    override val duration: SnackbarDuration = SnackbarDuration.Short
) : SnackbarVisuals

private val snackbarChannel = Channel<SnackbarEvent>(Channel.BUFFERED)
val snackbarEvents = snackbarChannel.receiveAsFlow()

fun notifySnackbar(@StringRes messageRes: Int, type: StatusSnackbarType) {
    snackbarChannel.trySend(SnackbarEvent(messageRes, type))
}

fun notifyRequestError(@StringRes messageRes: Int) {
    notifySnackbar(messageRes, StatusSnackbarType.ERROR)
}

fun notifyRequestError(error: RequestStatus.Error) {
    notifyRequestError(error.messageRes)
}