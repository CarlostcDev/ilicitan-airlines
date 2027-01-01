package com.carlostcdev.ilicitanairlines.ui.components.layouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.enums.StatusSnackbarType
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme

@Composable
fun AppSnackbar(
    data: SnackbarData,
    type: StatusSnackbarType,
    modifier: Modifier = Modifier
) {
    Snackbar(
        modifier = modifier.padding(AppSpacing.p16),
        shape = RoundedCornerShape(AppSpacing.p12),
        containerColor = type.backgroundColor,
        contentColor = type.contentColor,
        dismissAction = if (data.visuals.withDismissAction) { {
            IconButton(onClick = { data.dismiss() }) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.close),
                    tint = type.contentColor
                )
            }
        } } else null
    ) {
        Text(text = data.visuals.message)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL)
@Composable
private fun AppSnackbarPreview() {
    IlicitanAirlinesTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
        ) {
            StatusSnackbarType.entries.forEach { type ->
                AppSnackbar(
                    data = remember {
                        object: SnackbarData {
                            override val visuals = object : SnackbarVisuals {
                                override val message = "La operación se ha completado correctamente"
                                override val actionLabel: String? = null
                                override val withDismissAction = true
                                override val duration = SnackbarDuration.Long
                            }

                            override fun dismiss() {}
                            override fun performAction() {}
                        }
                    },
                    type = type
                )
            }
        }
    }
}