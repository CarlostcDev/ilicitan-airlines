package com.carlostcdev.ilicitanairlines.ui.components.layouts

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.ui.components.others.UserMenu
import com.carlostcdev.ilicitanairlines.ui.navigation.HeaderItems
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing

@Composable
fun UserHeaderBar(
    user: UserAccountResponse?,
    isLogged: Boolean,
    headerItem: HeaderItems.HeaderItem,
    onNavigateToSection: (NavKey) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = AppSpacing.p24, vertical = AppSpacing.p8),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (headerItem.icon != null) {
            Image(
                painter = painterResource(headerItem.icon),
                contentDescription = stringResource(headerItem.label),
                modifier = Modifier.height(AppDimensions.ic48)
            )
        }
        UserMenu(
            user = user,
            isLogged = isLogged,
            onNavigateToSection = onNavigateToSection,
            onLogout = onLogout
        )
    }
}