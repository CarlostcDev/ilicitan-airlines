package com.carlostcdev.ilicitanairlines.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AppPopup(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    optionLabel: @Composable (T) -> String,
    count: Int,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = R.drawable.ic_user
) {
    var expanded by remember { mutableStateOf(false) }
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .size(AppDimensions.s56)
            .clip(AppShapes.b5)
            .background(Palette.lightGray)
            .clickable { expanded = true },
        contentAlignment = Alignment.Center
    ) {
        Box {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(AppDimensions.ic30),
                tint = Palette.darkGray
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
            containerColor = Palette.white
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.p20),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(AppShapes.b5)
                            .clickable {
                                onOptionSelected(option)
                                scope.launch {
                                    sheetState.hide()
                                    expanded = false
                                }
                            }
                            .padding(AppSpacing.p12),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = optionLabel(option),
                            fontSize = AppTextSizes.t16,
                            color = if (option == selectedOption) Palette.primary else Palette.black,
                            modifier = Modifier.weight(1f)
                        )
                        RadioButton(
                            selected = option == selectedOption,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Palette.primary,
                                unselectedColor = Palette.gray
                            )
                        )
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
        var passengers by remember { mutableStateOf(3) }

        AppPopup(
            options = (1..8).toList(),
            selectedOption = passengers,
            onOptionSelected = { passengers = it },
            optionLabel = { it.toString() },
            count = passengers,
            modifier = Modifier.padding(AppSpacing.p20)
        )
    }
}