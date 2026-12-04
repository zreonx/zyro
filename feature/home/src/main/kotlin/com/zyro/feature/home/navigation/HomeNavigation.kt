package com.zyro.feature.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.zyro.core.navigation.ZyroRoute
import com.zyro.feature.home.presentation.HomeRoute

fun NavGraphBuilder.homeScreen(
    onOpenPlayer: () -> Unit,
    onOpenFolders: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    composable<ZyroRoute.HomeRoute> {
        HomeRoute(
            onOpenPlayer = onOpenPlayer,
            onOpenFolders = onOpenFolders,
            onOpenPlaylists = onOpenPlaylists,
            onOpenSettings = onOpenSettings,
        )
    }
}
