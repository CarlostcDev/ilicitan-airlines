package com.carlostcdev.ilicitanairlines.ui.components.layouts

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.ui.navigation.HeaderItems

@Composable
fun AppHeaderBar(
    user: UserAccountResponse?,
    currentKey: NavKey?,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onNavigateFrom: (NavKey) -> Unit,
    isLogged: Boolean,
    isReturn: Boolean
) {
    val headerItem = HeaderItems.getHeaderItems(isLogged, isReturn).firstOrNull { it.key == currentKey }

    when(headerItem?.type) {
        HeaderItems.HeaderBarType.PAGE_HEADER ->
            PageHeaderBar(
                onBack = onBack,
                headerItem = headerItem
            )
        HeaderItems.HeaderBarType.BOOKING_HEADER ->
            BookingHeaderBar(
                onBack = onBack,
                headerItem = headerItem
            ) {}
        HeaderItems.HeaderBarType.USER_HEADER ->
            UserHeaderBar(
                user = user,
                isLogged = isLogged,
                onNavigateFrom = onNavigateFrom,
                onLogout = onLogout,
                headerItem = headerItem
            )
        null -> {}
    }
}