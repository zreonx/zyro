package com.zyro.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.zyro.core.navigation.ZyroRoute
import com.zyro.feature.folders.navigation.foldersScreen
import com.zyro.feature.home.navigation.homeScreen
import com.zyro.feature.player.navigation.playerScreen
import com.zyro.feature.playlists.navigation.playlistsScreen
import com.zyro.feature.settings.navigation.settingsScreen

@Composable
fun ZyroNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    isInPipMode: Boolean = false,
    onEnterPip: () -> Unit = {},
) {
    NavHost(
        navController = navController,
        startDestination = ZyroRoute.HomeRoute,
        modifier = modifier,
    ) {
        homeScreen(
            onOpenPlayer = { navController.navigateToPlayer() },
            onOpenFolders = { navController.navigateTopLevel(ZyroRoute.FoldersRoute) },
            onOpenPlaylists = { navController.navigateTopLevel(ZyroRoute.PlaylistsRoute) },
            onOpenSettings = { navController.navigateTopLevel(ZyroRoute.SettingsRoute) },
        )
        foldersScreen(
            onOpenPlayer = { navController.navigateToPlayer() },
        )
        playlistsScreen(
            onOpenPlayer = { navController.navigateToPlayer() },
        )
        settingsScreen()
        playerScreen(
            onBack = { navController.popBackStack() },
            isInPipMode = isInPipMode,
            onEnterPip = onEnterPip,
        )
    }
}

internal fun NavHostController.navigateTopLevel(route: ZyroRoute) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

internal fun NavHostController.navigateToPlayer() {
    navigate(ZyroRoute.PlayerRoute) {
        launchSingleTop = true
    }
}
