package com.carlostcdev.ilicitanairlines.ui.components.others

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun SessionInitialization(
    @StringRes error: Int?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.p12, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (error != null) {
            Text(text = stringResource(error))
            AppButton(
                label = stringResource(R.string.retry),
                onClick = onRetry
            )
        } else {
            CircularProgressIndicator(color = Palette.primary)
        }
    }
}