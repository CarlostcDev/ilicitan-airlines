package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.ui.components.AnimatedWallpaper
import com.carlostcdev.ilicitanairlines.ui.components.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier
) {
    var isLoading by remember { mutableStateOf(true) }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        AnimatedWallpaper(
            wallpapers = stringArrayResource(R.array.home_wallpapers).toList(),
            modifier = Modifier.matchParentSize(),
            onLoadFinished = { isLoading = false },
            gradient = Brush.verticalGradient(
                0f to Palette.transparentGreen,
                1f to Palette.darkBlack
            )
        )
        if (isLoading) {
            LoadingOverlay(
                message = stringResource(R.string.loading)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    IlicitanAirlinesTheme {
        HomeScreen()
    }
}