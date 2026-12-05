package com.zyro.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.designsystem.theme.rememberReducedMotion
import com.zyro.core.navigation.ZyroRoute
import com.zyro.feature.folders.navigation.foldersScreen
import com.zyro.feature.home.navigation.homeScreen
import com.zyro.feature.player.navigation.playerScreen
import com.zyro.feature.playlists.navigation.playlistsScreen
import com.zyro.feature.settings.navigation.settingsScreen

private const val PLAYER_SLIDE_DIVISOR = 8

@Composable
fun ZyroNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    isInPipMode: Boolean = false,
    onEnterPip: () -> Unit = {},
) {
    val reducedMotion = rememberReducedMotion()
    val tabFadeMs = if (reducedMotion) 0 else ZyroTheme.motion.fastMs
    val playerSlideMs = if (reducedMotion) 0 else ZyroTheme.motion.normalMs

    NavHost(
        navController = navController,
        startDestination = ZyroRoute.HomeRoute,
        modifier = modifier,
        enterTransition = {
            if (targetState.destination.hasRoute(ZyroRoute.PlayerRoute::class)) {
                slideInVertically(animationSpec = tween(playerSlideMs)) { it / PLAYER_SLIDE_DIVISOR } +
                    fadeIn(animationSpec = tween(playerSlideMs))
            } else {
                fadeIn(animationSpec = tween(tabFadeMs))
            }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(tabFadeMs))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(tabFadeMs))
        },
        popExitTransition = {
            if (initialState.destination.hasRoute(ZyroRoute.PlayerRoute::class)) {
                slideOutVertically(animationSpec = tween(playerSlideMs)) { it / PLAYER_SLIDE_DIVISOR } +
                    fadeOut(animationSpec = tween(playerSlideMs))
            } else {
                fadeOut(animationSpec = tween(tabFadeMs))
            }
        },
    ) {
        homeScreen(
            onOpenPlayer = { navController.navigateToPlayer() },
            onOpenFolders = { navController.navigateTopLevel(ZyroRoute.FoldersRoute) },
        )
        foldersScreen(
            onOpenPlayer = { navController.navigateToPlayer() },
        )
        playlistsScreen(
            onOpenPlayer = { navController.navigateToPlayer() },
        )
        settingsScreen(
            onOpenPlayer = { navController.navigateToPlayer() },
        )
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
