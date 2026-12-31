package com.carlostcdev.ilicitanairlines.ui.components.fields

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.carlostcdev.ilicitanairlines.ui.components.fields.enums.FieldStateType
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme

@Composable
fun OtpTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    length: Int = 6,
    isError: Boolean = false,
    enabled: Boolean = true,
    autoFocus: Boolean = false
) {
    val [interactionSource, focusRequester] = remember { MutableInteractionSource() to FocusRequester() }
    val isFocused by interactionSource.collectIsFocusedAsState()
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
                        val hasValue = state.text.getOrNull(index) != null
                        val fieldState = when {
                            isError -> FieldStateType.ERROR
                            !enabled && hasValue -> FieldStateType.INACTIVE_WITH_VALUE
                            !enabled -> FieldStateType.INACTIVE
                            isActive -> FieldStateType.ACTIVE
                            else -> FieldStateType.DEFAULT
                        }

                        Box(
                            modifier = Modifier
                                .height(AppDimensions.s56)
                                .width(AppDimensions.s48)
                                .background(fieldState.containerColor, AppShapes.b5)
                                .border(
                                    width = if (fieldState.isActive) AppDimensions.bw2 else AppDimensions.bw1,
                                    color = fieldState.borderColor,
                                    shape = AppShapes.b5
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.text.getOrNull(index)?.toString().orEmpty(),
                                fontSize = AppTextSizes.t24,
                                fontWeight = FontWeight.SemiBold,
                                color = fieldState.textColor,
                                maxLines = 1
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

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFFL)
@Composable
private fun OtpTextFieldPreview() {
    IlicitanAirlinesTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.p16),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
        ) {
            OtpTextField(
                state = remember { TextFieldState() }
            )

            OtpTextField(
                state = remember { TextFieldState("123") }
            )

            OtpTextField(
                state = remember { TextFieldState("123456") },
                isError = true
            )

            OtpTextField(
                state = remember { TextFieldState() },
                enabled = false
            )

            OtpTextField(
                state = remember { TextFieldState("123") },
                enabled = false
            )
        }
    }
}