package com.carlostcdev.ilicitanairlines.ui.components.buttons

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import com.carlostcdev.ilicitanairlines.util.extensions.getTransparent

@Composable
fun AppButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonType: AppButtonType = AppButtonType.PRIMARY,
    primaryColor: Color = Palette.primary,
    secondaryColor: Color = Palette.white,
    borderRadius: RoundedCornerShape = AppShapes.b5,
    @DrawableRes leftIcon: Int? = null,
    @DrawableRes rightIcon: Int? = null,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val buttonContent: @Composable RowScope.() -> Unit = {
        leftIcon?.let {
            Icon(
                painter = painterResource(it),
                contentDescription = null,
                modifier = Modifier
                    .size(AppDimensions.ic34)
                    .padding(end = ButtonDefaults.IconSpacing)
            )
        }
        Text(
            text = label,
            fontSize = AppTextSizes.t18,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(AppSpacing.p8),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        rightIcon?.let {
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Icon(
                painter = painterResource(it),
                contentDescription = null,
                modifier = Modifier
                    .size(AppDimensions.ic34)
                    .padding(end = ButtonDefaults.IconSpacing)
            )
        }
    }

    when (buttonType) {
        AppButtonType.PRIMARY ->
            Button(
                content = buttonContent,
                onClick = onClick,
                enabled = enabled,
                interactionSource = interactionSource,
                modifier = modifier,
                shape = borderRadius,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPressed) Palette.secondary else primaryColor,
                    contentColor = secondaryColor,
                    disabledContainerColor = Palette.blackGray,
                    disabledContentColor = Palette.white
                ),
            )

        AppButtonType.SECONDARY ->
            OutlinedButton(
                content = buttonContent,
                onClick = onClick,
                enabled = enabled,
                interactionSource = interactionSource,
                modifier = modifier,
                shape = borderRadius,
                border = if (enabled) BorderStroke(AppDimensions.bw2, primaryColor) else null,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isPressed) Palette.silverGray else primaryColor.getTransparent(),
                    contentColor = primaryColor,
                    disabledContainerColor = Palette.gray,
                    disabledContentColor = Palette.white
                )
            )
    }
}

enum class AppButtonType {
    PRIMARY,
    SECONDARY
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL)
@Composable
private fun AppButtonTextPreview() {
    IlicitanAirlinesTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p20),
            modifier = Modifier.padding(AppSpacing.p16)
        ) {
            AppButton(
                label = "Primary Enabled",
                onClick = {},
                buttonType = AppButtonType.PRIMARY
            )
            AppButton(
                label = "Primary Disabled",
                onClick = {},
                enabled = false,
                buttonType = AppButtonType.PRIMARY
            )
            AppButton(
                label = "Secondary Enabled",
                onClick = {},
                buttonType = AppButtonType.SECONDARY
            )
            AppButton(
                label = "Secondary Disabled",
                onClick = {},
                enabled = false,
                buttonType = AppButtonType.SECONDARY
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL)
@Composable
private fun AppButtonIconTextPreview() {
    IlicitanAirlinesTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p20),
            modifier = Modifier.padding(AppSpacing.p16)
        ) {
            AppButton(
                label = "Primary Enabled",
                onClick = {},
                buttonType = AppButtonType.PRIMARY,
                leftIcon = R.drawable.ic_edit
            )
            AppButton(
                label = "Primary Disabled",
                onClick = {},
                enabled = false,
                buttonType = AppButtonType.PRIMARY,
                leftIcon = R.drawable.ic_delete
            )
            AppButton(
                label = "Secondary Enabled",
                onClick = {},
                buttonType = AppButtonType.SECONDARY,
                leftIcon = R.drawable.ic_plus
            )
            AppButton(
                label = "Secondary Disabled",
                onClick = {},
                enabled = false,
                buttonType = AppButtonType.SECONDARY,
                leftIcon = R.drawable.ic_qr_code_scanner
            )
        }
    }
}