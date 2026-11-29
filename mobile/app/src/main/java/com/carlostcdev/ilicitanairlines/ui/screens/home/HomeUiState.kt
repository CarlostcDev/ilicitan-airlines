package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.annotation.StringRes

data class HomeUiState(
    val origin: String = "",
    @param:StringRes val originError: Int? = null,
    val destination: String = "",
    @param:StringRes val destinationError: Int? = null
) {

}