package com.carlostcdev.ilicitanairlines.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.model.enums.TravelType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T : Any> AppSelector(
    options: List<T>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    optionLabel: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    title: String = "",
    errorMsg: String = "",
    enabled: Boolean = true,
    @DrawableRes actionIcon: Int? = null,
    footer: (@Composable (onDismiss: () -> Unit) -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val scope = rememberCoroutineScope()
    val selectedLabel = selectedOption?.let { optionLabel(it) }.orEmpty()

    val dismiss: () -> Unit = {
        scope.launch {
            sheetState.hide()
            expanded = false
        }
    }

    when {
        actionIcon != null -> {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
            ) {
                FilledTonalButton(
                    onClick = { expanded = true },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.b5,
                    contentPadding = PaddingValues(AppSpacing.p12),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Palette.dark,
                        contentColor = Palette.primary,
                        disabledContainerColor = Palette.lightGray,
                        disabledContentColor = Palette.darkGray
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(actionIcon),
                            contentDescription = null,
                            modifier = Modifier.size(AppDimensions.ic24)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title.ifBlank { selectedLabel },
                                fontSize = AppTextSizes.t14,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (title.isNotBlank() && selectedLabel.isNotBlank()) {
                                Text(
                                    text = selectedLabel,
                                    fontSize = AppTextSizes.t14,
                                    color = if (enabled) Palette.white else Palette.darkGray
                                )
                            }
                        }

                        Icon(
                            painter = painterResource(R.drawable.ic_drop_down),
                            contentDescription = null,
                            modifier = Modifier.size(AppDimensions.ic24)
                        )
                    }
                }

                if (errorMsg.isNotBlank()) {
                    Text(
                        text = errorMsg,
                        color = Palette.error,
                        fontSize = AppTextSizes.t12
                    )
                }
            }
        }

        title.isNotBlank() -> {
            SelectionInputBox(
                title = title,
                text = selectedLabel,
                placeholder = title,
                errorMsg = errorMsg,
                isActive = expanded,
                onClick = { expanded = true },
                icon = R.drawable.ic_drop_down,
                modifier = modifier,
                enabled = enabled
            )
        }

        else -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = modifier.clickable(enabled = enabled) { expanded = true }
            ) {
                Text(
                    text = selectedLabel,
                    fontSize = AppTextSizes.t14,
                    color = Palette.black
                )
                Icon(
                    painter = painterResource(R.drawable.ic_drop_down),
                    contentDescription = null,
                    tint = Palette.black,
                    modifier = Modifier.size(AppDimensions.ic18)
                )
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
                    .padding(AppSpacing.p20),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
            ) {
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        fontSize = AppTextSizes.t20,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.p8)
                ) {
                    items(options) { option ->
                        val selected = option == selectedOption

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(AppShapes.b5)
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = {
                                        onOptionSelected(option)
                                        dismiss()
                                    }
                                )
                                .padding(AppSpacing.p12),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = optionLabel(option),
                                fontSize = AppTextSizes.t16,
                                color = if (selected) Palette.primary else Palette.black,
                                modifier = Modifier.weight(1f)
                            )
                            RadioButton(
                                selected = selected,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = Palette.primary,
                                    unselectedColor = Palette.gray
                                )
                            )
                        }
                    }
                }

                footer?.invoke(dismiss)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppSelectorPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.p20),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            AppSelector(
                options = TravelType.entries,
                selectedOption = TravelType.ROUND_TRIP,
                onOptionSelected = {},
                optionLabel = { stringResource(R.string.search_tab_one_way) }
            )

            AppSelector(
                title = "Tipo de viaje",
                options = TravelType.entries,
                selectedOption = TravelType.ROUND_TRIP,
                onOptionSelected = {},
                optionLabel = { stringResource(R.string.search_tab_global) }
            )

            AppSelector(
                title = "Usar pasajero guardado",
                options = listOf("Carlos Tormo", "Ana Garcia"),
                selectedOption = "Carlos Tormo",
                onOptionSelected = {},
                optionLabel = { it },
                actionIcon = R.drawable.ic_user
            )
        }
    }
}