package com.carlostcdev.ilicitanairlines.ui.components.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PopupTemplate(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = onDismiss,
    backgroundColor: Color = Palette.white,
    headerContentColor: Color = Palette.black,
    content: @Composable (onDismiss: () -> Unit) -> Unit
) {
    val sheetShape = RoundedCornerShape(topStart = AppSpacing.p20, topEnd = AppSpacing.p20)
    val sheetState = rememberBottomSheetState(
        initialValue = if (LocalInspectionMode.current) SheetValue.Expanded else SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val scope = rememberCoroutineScope()
    val closeSheet: (() -> Unit) -> Unit = { callback ->
        scope.launch {
            sheetState.hide()
            if (!sheetState.isVisible) callback()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        sheetGesturesEnabled = false,
        containerColor = Palette.transparent,
        shape = RectangleShape,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = null
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { closeSheet(onDismiss) }
                    )
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets(top = 40.dp))
                            .only(WindowInsetsSides.Top)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AppDimensions.s14),
                    contentAlignment = Alignment.Center
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(width = AppDimensions.s48, height = AppDimensions.s4)
                            .background(Palette.lightGray, CircleShape)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = sheetShape
                    )
                    .background(backgroundColor)
                    .navigationBarsPadding()
            ) {
                content {
                    closeSheet(onDismiss)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .height(AppDimensions.s56)
                        .padding(start = AppSpacing.p16, end = AppSpacing.p8),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        fontSize = AppTextSizes.t20,
                        color = headerContentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = { closeSheet(onClose) }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.close),
                            modifier = Modifier.size(AppDimensions.ic30),
                            tint = headerContentColor
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL, widthDp = 390, heightDp = 400)
@Composable
private fun PopupTemplatePreview() {
    IlicitanAirlinesTheme {
        PopupTemplate(
            title = "Seleccionar aeropuerto",
            onDismiss = {},
            onClose = {},
            headerContentColor = Palette.white
        ) { onDismiss ->
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AppDimensions.s56)
                        .background(Palette.primary)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.p20),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p16)
                ) {
                    Text(
                        text = "Contenido de ejemplo",
                        fontSize = AppTextSizes.t16,
                        color = Palette.black
                    )
                    AppButton(
                        label = "Aceptar",
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}