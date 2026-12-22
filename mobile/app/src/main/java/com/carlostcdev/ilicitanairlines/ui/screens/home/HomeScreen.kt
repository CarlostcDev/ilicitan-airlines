package com.carlostcdev.ilicitanairlines.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.carlostcdev.ilicitanairlines.R
import com.carlostcdev.ilicitanairlines.data.remote.useraccount.dto.response.UserAccountResponse
import com.carlostcdev.ilicitanairlines.ui.components.AnimatedWallpaper
import com.carlostcdev.ilicitanairlines.ui.components.LoadingOverlay
import com.carlostcdev.ilicitanairlines.ui.components.Separator
import com.carlostcdev.ilicitanairlines.ui.theme.AppDimensions
import com.carlostcdev.ilicitanairlines.ui.theme.AppShapes
import com.carlostcdev.ilicitanairlines.ui.theme.AppSpacing
import com.carlostcdev.ilicitanairlines.ui.theme.AppTextSizes
import com.carlostcdev.ilicitanairlines.ui.theme.IlicitanAirlinesTheme
import com.carlostcdev.ilicitanairlines.ui.theme.Palette

@Composable
fun HomeScreen(
    user: UserAccountResponse?,
    isLogged: Boolean,
    onNavigateToLogin: () -> Unit,
    onProfile: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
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
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(AppSpacing.p20)
                .align(Alignment.TopEnd)
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .size(AppDimensions.ic40)
                        .clip(CircleShape)
                        .border(AppDimensions.bw2, Palette.white, CircleShape)
                        .clickable {
                            if (isLogged) expanded = true
                            else onNavigateToLogin()
                        }
                ) {
                    AsyncImage(
                        model = stringResource(R.string.default_avatar_url),
                        contentDescription = stringResource(R.string.user_profile, user?.lastName.orEmpty(), user?.firstName.orEmpty()),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    if (isLogged && !user?.profilePhotoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = user.profilePhotoUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                }
                DropdownMenu(
                    expanded = expanded && isLogged,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.widthIn(min = 248.dp, max = 280.dp),
                    containerColor = Palette.white,
                    shape = AppShapes.b20,
                    shadowElevation = AppDimensions.shadow,
                    tonalElevation = AppSpacing.p0
                ) {
                    user?.let {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.p8)
                                .background(
                                    color = Palette.lightGray,
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = 5.dp,
                                        bottomEnd = 5.dp
                                    )
                                )
                                .padding(AppSpacing.p12),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.p4)
                        ){
                            Text(
                                text = "${it.firstName} ${it.lastName}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = AppTextSizes.t16,
                                color = Palette.black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = it.email,
                                fontSize = AppTextSizes.t12,
                                color = Palette.darkGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    listOf(
                        Triple(stringResource(R.string.my_profile), R.drawable.ic_user, onProfile),
                        Triple(stringResource(R.string.my_reservations), R.drawable.ic_aircraft) {},
                        Triple(stringResource(R.string.settings), R.drawable.ic_settings) {}
                    ).forEach { [label, icon, action] ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = label,
                                    fontSize = AppTextSizes.t14,
                                    fontWeight = FontWeight.Medium,
                                    color = Palette.dark
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(icon),
                                    contentDescription = null,
                                    tint = Palette.primary,
                                    modifier = Modifier.size(AppDimensions.ic24)
                                )
                            },
                            contentPadding = PaddingValues(horizontal = AppSpacing.p16),
                            onClick = {
                                expanded = false
                                action()
                            }
                        )
                    }
                    Separator()
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.logout),
                                fontSize = AppTextSizes.t14,
                                fontWeight = FontWeight.Medium,
                                color = Palette.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_logout),
                                contentDescription = null,
                                tint = Palette.error,
                                modifier = Modifier.size(AppDimensions.ic24)
                            )
                        },
                        contentPadding = PaddingValues(horizontal = AppSpacing.p16),
                        onClick = {
                            expanded = false
                            onLogout()
                        }
                    )
                }
            }
        }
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
        HomeScreen(
            user = null,
            isLogged = false,
            onNavigateToLogin = {},
            onProfile = {},
            onLogout = {}
        )
    }
}