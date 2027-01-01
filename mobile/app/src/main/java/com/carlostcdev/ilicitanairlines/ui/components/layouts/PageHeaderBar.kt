package com.carlostcdev.ilicitanairlines.ui.components.layouts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.navigation.HeaderItems.HeaderBarType
import com.carlostcdev.ilicitanairlines.ui.navigation.HeaderItems.HeaderItem
import com.carlostcdev.ilicitanairlines.ui.navigation.Settings
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun PageHeaderBar(
    onBack: (() -> Unit)?,
    headerItem: HeaderItem,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null
) {
    TopAppBar(
        modifier = modifier
            .fillMaxWidth()
            .shadow(AppDimensions.shadow),
        title = {
            Text(
                text = stringResource(headerItem.label),
                fontSize = AppTextSizes.t22,
                fontWeight = FontWeight.SemiBold,
                color = Palette.lightBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back),
                        modifier = Modifier.size(AppDimensions.ic24),
                        tint = Palette.lightBlack
                    )
                }
            }
        },
        actions = {
            if (trailingContent != null) {
                Box(modifier = Modifier.padding(horizontal = AppSpacing.p20)) {
                    trailingContent()
                }
            } else if (headerItem.icon != null) {
                Icon(
                    painter = painterResource(headerItem.icon),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(horizontal = AppSpacing.p20)
                        .size(AppDimensions.ic30),
                    tint = Palette.lightBlack
                )
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PageHeaderBarPreview() {
    IlicitanAirlinesTheme {
        PageHeaderBar(
            onBack = {},
            headerItem = HeaderItem(Settings, R.string.settings, R.drawable.ic_menu, HeaderBarType.PAGE_HEADER)
        )
    }
}