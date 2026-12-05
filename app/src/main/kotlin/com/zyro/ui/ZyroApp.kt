package com.zyro.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroVideoThumbnail
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroStrings
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.designsystem.theme.rememberReducedMotion
import com.zyro.core.navigation.TopLevelDestination
import com.zyro.core.navigation.ZyroRoute
import com.zyro.navigation.ZyroNavHost
import com.zyro.navigation.navigateToPlayer
import com.zyro.navigation.navigateTopLevel
import com.zyro.playback.api.PlaybackState

private const val MINI_THUMBNAIL_WIDTH_DP = 68
private const val MINI_ACTION_BUTTON_SIZE_DP = 36

@Composable
fun ZyroApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    playbackStateFlow: StateFlow<PlaybackState> = remember { MutableStateFlow(PlaybackState()) },
    thumbnailLoader: VideoThumbnailLoader? = null,
    onTogglePlayPause: () -> Unit = {},
    onSkipNext: () -> Unit = {},
    shouldOpenPlayer: Boolean = false,
    onPlayerOpened: () -> Unit = {},
    isInPipMode: Boolean = false,
    onEnterPip: () -> Unit = {},
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isOnPlayerScreen = currentDestination?.hasRoute(ZyroRoute.PlayerRoute::class) == true
    val strings = ZyroTheme.strings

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
                Column(modifier = Modifier.background(ZyroTheme.colors.background)) {
                    ZyroMiniPlaybackBarHost(
                        playbackStateFlow = playbackStateFlow,
                        thumbnailLoader = thumbnailLoader,
                        onOpenPlayer = { navController.navigateToPlayer() },
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = onSkipNext,
                    )
                    ZyroDivider(color = ZyroTheme.colors.borderSubtle)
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
                                        imageVector = destination.icon(selected = selected),
                                        contentDescription = null,
                                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                                    )
                                },
                                label = {
                                    Text(
                                        text = destination.localizedLabel(strings),
                                        style = ZyroTheme.typography.caption,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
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
private fun ZyroMiniPlaybackBarHost(
    playbackStateFlow: StateFlow<PlaybackState>,
    thumbnailLoader: VideoThumbnailLoader?,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
) {
    val playbackState by playbackStateFlow.collectAsStateWithLifecycle()
    val reducedMotion = rememberReducedMotion()
    val animDuration = if (reducedMotion) 0 else ZyroTheme.motion.fastMs

    AnimatedVisibility(
        visible = playbackState.hasActiveMedia,
        enter = slideInVertically(animationSpec = tween(animDuration)) { it / 2 } +
            fadeIn(animationSpec = tween(animDuration)),
        exit = slideOutVertically(animationSpec = tween(animDuration)) { it / 2 } +
            fadeOut(animationSpec = tween(animDuration)),
    ) {
        ZyroMiniPlaybackBar(
            playbackState = playbackState,
            thumbnailLoader = thumbnailLoader,
            onOpenPlayer = onOpenPlayer,
            onTogglePlayPause = onTogglePlayPause,
            onSkipNext = onSkipNext,
        )
    }
}

@Composable
private fun ZyroMiniPlaybackBar(
    playbackState: PlaybackState,
    thumbnailLoader: VideoThumbnailLoader?,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
) {
    val activeItem = playbackState.currentItem
    val title = activeItem?.title ?: "Active media"
    val statusLabel = when {
        playbackState.isPlaying && playbackState.isBackgroundPlaybackEnabled ->
            "Playing in background"
        playbackState.isPlaying -> "Playing"
        else -> "Paused"
    }
    val subtitle = if (playbackState.durationMs > 0L) {
        "$statusLabel • ${TimeFormatter.formatDuration(playbackState.positionMs)} / " +
            TimeFormatter.formatDuration(playbackState.durationMs)
    } else {
        statusLabel
    }
    val progress = if (playbackState.durationMs > 0L) {
        (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = ZyroTheme.spacing.md,
                vertical = ZyroTheme.spacing.sm,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ZyroTheme.shapes.lg)
                .background(ZyroTheme.colors.surfaceElevated)
                .border(
                    width = ZyroTheme.dimens.borderHairline,
                    color = ZyroTheme.colors.border,
                    shape = ZyroTheme.shapes.lg,
                )
                .clickable(onClick = onOpenPlayer),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = ZyroTheme.spacing.sm,
                        vertical = ZyroTheme.spacing.sm,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
            ) {
                ZyroVideoThumbnail(
                    uri = activeItem?.uri.orEmpty(),
                    modifiedEpochSec = 0L,
                    durationMs = 0L,
                    progressFraction = 0f,
                    thumbnailLoader = thumbnailLoader,
                    modifier = Modifier.width(MINI_THUMBNAIL_WIDTH_DP.dp),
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
                    modifier = Modifier
                        .size(MINI_ACTION_BUTTON_SIZE_DP.dp)
                        .semantics {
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
                        tint = ZyroTheme.colors.accent,
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                    )
                }
                if (playbackState.hasNext) {
                    IconButton(
                        onClick = onSkipNext,
                        modifier = Modifier
                            .size(MINI_ACTION_BUTTON_SIZE_DP.dp)
                            .semantics { contentDescription = "Next video" },
                    ) {
                        Icon(
                            imageVector = ZyroIcons.SkipNext,
                            contentDescription = null,
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                        )
                    }
                }
            }
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(ZyroTheme.colors.surfaceSubtle),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(2.dp)
                            .background(ZyroTheme.colors.accent),
                    )
                }
            }
        }
    }
}

private fun TopLevelDestination.icon(selected: Boolean): ImageVector = when (this) {
    TopLevelDestination.HOME -> if (selected) ZyroIcons.HomeFilled else ZyroIcons.Home
    TopLevelDestination.FOLDERS -> if (selected) ZyroIcons.FolderFilled else ZyroIcons.Folder
    TopLevelDestination.PLAYLISTS -> if (selected) ZyroIcons.PlaylistFilled else ZyroIcons.Playlist
    TopLevelDestination.SETTINGS -> if (selected) ZyroIcons.SettingsFilled else ZyroIcons.Settings
}

private fun TopLevelDestination.localizedLabel(strings: ZyroStrings): String = when (this) {
    TopLevelDestination.HOME -> strings.navHome
    TopLevelDestination.FOLDERS -> strings.navFolders
    TopLevelDestination.PLAYLISTS -> strings.navPlaylists
    TopLevelDestination.SETTINGS -> strings.navSettings
}
