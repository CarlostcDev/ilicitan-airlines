package com.carlostcdev.ilicitanairlines.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun <T : Any> DropdownField(
    title: String,
    options: Map<T, String>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    errorMsg: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    var fieldWidth by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { fieldWidth = it.width }
    ) {
        SelectionInputBox(
            title = title,
            text = options[selectedOption].orEmpty(),
            placeholder = title,
            errorMsg = errorMsg,
            isActive = expanded,
            onClick = { expanded = true },
            icon = R.drawable.ic_drop_down
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Palette.white,
            shape = AppShapes.b5,
            modifier = Modifier.width(with(LocalDensity.current) { fieldWidth.toDp() })
        ) {
            options.forEach { [option, label] ->
                val selected = option == selectedOption

                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            color = if (selected) Palette.primary else Palette.black
                        )
                    },
                    trailingIcon = if (selected) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = Palette.primary,
                                modifier = Modifier.size(AppDimensions.ic24)
                            )
                        }
                    } else null,
                    onClick = {
                        expanded = false
                        onOptionSelected(option)
                    }
                )
            }
        }
    }
}