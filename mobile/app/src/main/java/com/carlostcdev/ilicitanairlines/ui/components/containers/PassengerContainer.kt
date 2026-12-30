package com.carlostcdev.ilicitanairlines.ui.components.containers

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.fields.AppTextField
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun PassengerContainer(
    title: String,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = true,
    @DrawableRes leftIcon: Int? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    content: @Composable () -> Unit
) {
    var internalExpanded by rememberSaveable { mutableStateOf(isExpanded) }
    val expanded = if (onExpandedChange != null) isExpanded else internalExpanded

    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(300),
        label = "ArrowRotation"
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    if (expanded) AppShapes.b5.copy(
                        bottomStart = CornerSize(0.dp),
                        bottomEnd = CornerSize(0.dp)
                    ) else AppShapes.b5
                )
                .background(Palette.primary)
                .clickable(role = Role.Button) {
                    if (onExpandedChange != null) onExpandedChange(!expanded)
                    else internalExpanded = !expanded
                }
                .padding(AppSpacing.p12),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.p12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leftIcon?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    tint = Palette.white,
                    modifier = Modifier.size(AppDimensions.ic28)
                )
            }
            Text(
                text = title,
                fontSize = AppTextSizes.t18,
                fontWeight = FontWeight.SemiBold,
                color = Palette.white,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = null,
                tint = Palette.white,
                modifier = Modifier
                    .size(AppDimensions.ic24)
                    .rotate(rotation)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                expandFrom = Alignment.Top,
                animationSpec = tween(300)
            ),
            exit = shrinkVertically(
                shrinkTowards = Alignment.Top,
                animationSpec = tween(300)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        AppDimensions.bw2,
                        Palette.primary,
                        AppShapes.b5.copy(
                            topStart = CornerSize(0.dp),
                            topEnd = CornerSize(0.dp)
                        )
                    )
            ) {
                content()
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun PassengerContainerPreview() {
    IlicitanAirlinesTheme {
        val firstName = rememberTextFieldState()
        val lastName = rememberTextFieldState()
        val documentNumber = rememberTextFieldState()

        PassengerContainer(
            title = "Pasajero 1",
            leftIcon = R.drawable.ic_user,
            modifier = Modifier.padding(AppSpacing.p12)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.p12),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.p12)
            ) {
                AppTextField(
                    state = firstName,
                    title = "Nombre",
                    placeholder = "Introduce tu nombre"
                )
                AppTextField(
                    state = lastName,
                    title = "Apellidos",
                    placeholder = "Introduce tus apellidos"
                )
                AppTextField(
                    state = documentNumber,
                    title = "Documento",
                    placeholder = "Número de documento",
                    rightIcon = R.drawable.ic_id_card
                )
            }
        }
    }
}