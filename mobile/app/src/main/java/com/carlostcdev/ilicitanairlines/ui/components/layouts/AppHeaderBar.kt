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
    onNavigateToSection: (NavKey) -> Unit,
    isLogged: Boolean
) {
    val headerItem = HeaderItems.getHeaderItem(currentKey, isLogged)

    when(headerItem?.type) {
        HeaderItems.HeaderBarType.PAGE_HEADER ->
            PageHeaderBar(
                onBack = if (headerItem.isBack) onBack else null,
                headerItem = headerItem
            )
        HeaderItems.HeaderBarType.BOOKING_HEADER ->
            BookingHeaderBar(
                onBack = onBack,
                headerItem = headerItem,
                bookingSteps = 5
            )
        HeaderItems.HeaderBarType.USER_HEADER ->
            UserHeaderBar(
                user = user,
                isLogged = isLogged,
                onNavigateToSection = onNavigateToSection,
                onLogout = onLogout,
                headerItem = headerItem
            )
        null -> {}
    }
}