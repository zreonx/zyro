package com.zyro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.navigation.TopLevelDestination
import com.zyro.core.navigation.ZyroRoute
import com.zyro.navigation.ZyroNavHost
import com.zyro.navigation.navigateToPlayer
import com.zyro.navigation.navigateTopLevel
import com.zyro.playback.api.PlaybackState

@Composable
fun ZyroApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    playbackState: PlaybackState = PlaybackState(),
    onTogglePlayPause: () -> Unit = {},
    shouldOpenPlayer: Boolean = false,
    onPlayerOpened: () -> Unit = {},
    isInPipMode: Boolean = false,
    onEnterPip: () -> Unit = {},
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isOnPlayerScreen = currentDestination?.hasRoute(ZyroRoute.PlayerRoute::class) == true

    LaunchedEffect(shouldOpenPlayer) {
        if (shouldOpenPlayer) {
            navController.navigateToPlayer()
            onPlayerOpened()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ZyroTheme.colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (!isOnPlayerScreen) {
                Column {
                    if (playbackState.hasActiveMedia) {
                        ZyroMiniPlaybackBar(
                            playbackState = playbackState,
                            onOpenPlayer = { navController.navigateToPlayer() },
                            onTogglePlayPause = onTogglePlayPause,
                        )
                    }
                    ZyroDivider()
                    NavigationBar(
                        containerColor = ZyroTheme.colors.surface,
                        tonalElevation = 0.dp,
                    ) {
                        TopLevelDestination.entries.forEach { destination ->
                            val selected = currentDestination?.hasRoute(
                                route = destination.route::class,
                            ) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navController.navigateTopLevel(destination.route) },
                                icon = {
                                    Icon(
                                        imageVector = destination.icon(),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                label = {
                                    Text(
                                        text = destination.label,
                                        style = ZyroTheme.typography.caption,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ZyroTheme.colors.accent,
                                    selectedTextColor = ZyroTheme.colors.textPrimary,
                                    indicatorColor = ZyroTheme.colors.accentContainer,
                                    unselectedIconColor = ZyroTheme.colors.textTertiary,
                                    unselectedTextColor = ZyroTheme.colors.textSecondary,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        ZyroNavHost(
            navController = navController,
            isInPipMode = isInPipMode,
            onEnterPip = onEnterPip,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}

@Composable
private fun ZyroMiniPlaybackBar(
    playbackState: PlaybackState,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
) {
    val title = playbackState.currentItem?.title ?: "Active media"
    val subtitle = when {
        playbackState.isPlaying && playbackState.isBackgroundPlaybackEnabled ->
            "Playing in background"
        playbackState.isPlaying -> "Playing"
        else -> "Paused"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ZyroTheme.colors.surfaceElevated),
    ) {
        ZyroDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenPlayer)
                .padding(
                    horizontal = ZyroTheme.spacing.lg,
                    vertical = ZyroTheme.spacing.sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
        ) {
            Icon(
                imageVector = ZyroIcons.Headphones,
                contentDescription = null,
                tint = ZyroTheme.colors.accent,
                modifier = Modifier.size(20.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = ZyroTheme.typography.label,
                    color = ZyroTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = ZyroTheme.typography.caption,
                    color = ZyroTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier.semantics {
                    contentDescription = if (playbackState.isPlaying) {
                        "Pause playback"
                    } else {
                        "Resume playback"
                    }
                },
            ) {
                Icon(
                    imageVector = if (playbackState.isPlaying) ZyroIcons.Pause else ZyroIcons.Play,
                    contentDescription = null,
                    tint = ZyroTheme.colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

private fun TopLevelDestination.icon(): ImageVector = when (this) {
    TopLevelDestination.HOME -> ZyroIcons.Home
    TopLevelDestination.FOLDERS -> ZyroIcons.Folder
    TopLevelDestination.PLAYLISTS -> ZyroIcons.Playlist
    TopLevelDestination.SETTINGS -> ZyroIcons.Settings
}
