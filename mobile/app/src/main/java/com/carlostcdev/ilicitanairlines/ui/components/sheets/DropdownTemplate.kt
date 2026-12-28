package com.carlostcdev.ilicitanairlines.ui.components.sheets

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun DropdownTemplate(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(onDismiss: () -> Unit) -> Unit
) {
    DropdownMenu(
        expanded = true,
        onDismissRequest = onDismiss,
        modifier = modifier,
        offset = DpOffset(AppSpacing.p0, AppSpacing.p4),
        shape = AppShapes.b5,
        containerColor = Palette.white,
        tonalElevation = AppSpacing.p0,
        shadowElevation = AppDimensions.shadow
    ) {
        content(onDismiss)
    }
}