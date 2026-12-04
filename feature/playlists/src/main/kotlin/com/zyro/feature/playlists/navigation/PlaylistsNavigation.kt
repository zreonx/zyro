package com.zyro.feature.playlists.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.zyro.core.navigation.ZyroRoute
import com.zyro.feature.playlists.presentation.PlaylistsRoute

fun NavGraphBuilder.playlistsScreen(
    onOpenPlayer: () -> Unit,
) {
    composable<ZyroRoute.PlaylistsRoute> {
        PlaylistsRoute(onOpenPlayer = onOpenPlayer)
    }
}
