package com.carlostcdev.ilicitanairlines.ui.components.fields

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun OtpTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    length: Int = 6,
    isError: Boolean = false,
    enabled: Boolean = true,
    autoFocus: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(autoFocus, enabled) {
        if (autoFocus && enabled) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    BasicTextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        enabled = enabled,
        interactionSource = interactionSource,
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        inputTransformation = InputTransformation {
            if (this.length > length || asCharSequence().any { it !in '0'..'9' }) {
                revertAllChanges()
            }
        },
        decorator = { innerTextField ->
            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearAndSetSemantics {},
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                ) {
                    repeat(length) { index ->
                        val isActive = isFocused && state.selection.end.coerceIn(0, length - 1) == index

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(AppDimensions.s56)
                                .background(Palette.lightGray, AppShapes.b5)
                                .border(
                                    width = if (isActive) AppDimensions.bw2 else AppDimensions.bw1,
                                    color = when {
                                        isError -> Palette.error
                                        isActive -> Palette.primary
                                        else -> Palette.silverGray
                                    },
                                    shape = AppShapes.b5
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.text.getOrNull(index)?.toString().orEmpty(),
                                fontSize = AppTextSizes.t24,
                                fontWeight = FontWeight.SemiBold,
                                color = Palette.black
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    innerTextField()
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun OtpTextFieldPreview() {
    IlicitanAirlinesTheme {
        OtpTextField(
            state = remember { TextFieldState("123") }
        )
    }
}