package com.carlostcdev.ilicitanairlines.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.buttons.AppButton
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPopup(
    count: Int,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = R.drawable.ic_user,
    hasChanged: Boolean = false,
    content: @Composable ColumnScope.(onDismiss: () -> Unit) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .size(AppDimensions.s56)
            .clip(AppShapes.b5)
            .background(Palette.lightGray)
            .border(
                width = AppDimensions.bw2,
                color = if (hasChanged) Palette.primary else Palette.transparent,
                shape = AppShapes.b5
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable { expanded = true },
        contentAlignment = Alignment.Center
    ) {
        Box {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(AppDimensions.ic30),
                tint = if (hasChanged) Palette.primary else Palette.darkGray
            )
            Badge(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-4).dp, y = (-4).dp),
                containerColor = Palette.primary,
                contentColor = Palette.white
            ) {
                Text(count.toString())
            }
        }
    }

    if (expanded) {
        ModalBottomSheet(
            onDismissRequest = { expanded = false },
            sheetState = sheetState,
            containerColor = Palette.transparent,
            shape = RectangleShape,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
            dragHandle = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AppDimensions.s14),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = AppDimensions.s48, height = AppDimensions.s4)
                            .background(Palette.lightGray, CircleShape)
                    )
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = AppSpacing.p20, topEnd = AppSpacing.p20))
                    .background(Palette.white)
                    .navigationBarsPadding()
            ) {
                content {
                    scope.launch {
                        sheetState.hide()
                        expanded = false
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppPopupPreview() {
    IlicitanAirlinesTheme {
        AppPopup(
            count = 3,
            modifier = Modifier.padding(AppSpacing.p20)
        ) { onDismiss ->
            Text("Seleccionar pasajeros")
            AppButton(
                label = "Aceptar",
                onClick = onDismiss
            )
        }
    }
}