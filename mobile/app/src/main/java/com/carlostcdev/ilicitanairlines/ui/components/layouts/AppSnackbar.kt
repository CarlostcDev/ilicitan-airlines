package com.carlostcdev.ilicitanairlines.ui.components.layouts

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.enums.StatusSnackbarType
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun AppSnackbar(
    data: SnackbarData,
    type: StatusSnackbarType,
    modifier: Modifier = Modifier
) {
    Snackbar(
        modifier = modifier.padding(AppSpacing.p16),
        shape = RoundedCornerShape(AppSpacing.p12),
        containerColor = type.color,
        contentColor = Palette.white,
        dismissAction = {
            IconButton(onClick = { data.dismiss() }) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.close),
                    tint = Palette.white
                )
            }
        }
    ) {
        Text(text = data.visuals.message)
    }
}