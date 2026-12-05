package com.zyro.feature.home.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.designsystem.component.ZyroBrandMark
import com.zyro.core.designsystem.component.ZyroCard
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroEmptyState
import com.zyro.core.designsystem.component.ZyroFilterPill
import com.zyro.core.designsystem.component.ZyroIconBadge
import com.zyro.core.designsystem.component.ZyroPrimaryButton
import com.zyro.core.designsystem.component.ZyroSecondaryButton
import com.zyro.core.designsystem.component.ZyroSectionHeader
import com.zyro.core.designsystem.component.ZyroTextField
import com.zyro.core.designsystem.component.ZyroTopBar
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.designsystem.theme.rememberReducedMotion
import com.zyro.domain.media.LibraryViewMode
import com.zyro.domain.media.MediaFilter
import com.zyro.domain.media.VideoMedia
import com.zyro.feature.home.presentation.components.ContinueWatchingCard
import com.zyro.feature.home.presentation.components.HomeAddToPlaylistSheet
import com.zyro.feature.home.presentation.components.HomeHistorySheet
import com.zyro.feature.home.presentation.components.HomeMediaDetailsSheet
import com.zyro.feature.home.presentation.components.HomeSortSheet
import com.zyro.feature.home.presentation.components.HomeVideoGridItem
import com.zyro.feature.home.presentation.components.HomeVideoListItem

private const val BRAND_MARK_SIZE_DP = 30
private const val INSET_DIVIDER_START_DP = 128
private const val HEADER_ICON_BUTTON_SIZE_DP = 40

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    thumbnailLoader: VideoThumbnailLoader?,
    onEvent: (HomeUiEvent) -> Unit,
    onRequestStoragePermission: () -> Unit,
    onPickVideosClick: () -> Unit,
    onPlayVideoAndOpen: (VideoMedia, List<VideoMedia>) -> Unit,
    onPlaySelectedAndOpen: () -> Unit,
    onOpenFolders: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZyroTheme.colors.background),
    ) {
        HomeTopHeader(
            uiState = uiState,
            onEvent = onEvent,
            onPlaySelectedAndOpen = onPlaySelectedAndOpen,
        )

        if (uiState.isScanning) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = ZyroTheme.colors.accent,
                trackColor = ZyroTheme.colors.surfaceSubtle,
            )
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            HomeContentList(
                uiState = uiState,
                thumbnailLoader = thumbnailLoader,
                onEvent = onEvent,
                onRequestStoragePermission = onRequestStoragePermission,
                onPickVideosClick = onPickVideosClick,
                onPlayVideoAndOpen = onPlayVideoAndOpen,
                onOpenFolders = onOpenFolders,
            )

            val resumeTarget = uiState.continueWatching.firstOrNull()
            if (uiState.showHistory && resumeTarget != null && !uiState.isSelectionMode) {
                ResumeFloatingPill(
                    onClick = { onPlayVideoAndOpen(resumeTarget, uiState.continueWatching) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(ZyroTheme.spacing.lg),
                )
            }
        }
    }

    HomeActiveSheet(
        uiState = uiState,
        onEvent = onEvent,
        onPlayVideoAndOpen = onPlayVideoAndOpen,
    )
}

@Composable
private fun ResumeFloatingPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(ZyroTheme.colors.accent)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Resume last video" }
            .padding(horizontal = ZyroTheme.spacing.lg, vertical = ZyroTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
    ) {
        Icon(
            imageVector = ZyroIcons.Play,
            contentDescription = null,
            tint = ZyroTheme.colors.onAccent,
            modifier = Modifier.size(ZyroTheme.dimens.iconSm),
        )
        Text(
            text = ZyroTheme.strings.resume,
            style = ZyroTheme.typography.label,
            color = ZyroTheme.colors.onAccent,
        )
    }
}

@Composable
private fun HomeTopHeader(
    uiState: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    onPlaySelectedAndOpen: () -> Unit,
) {
    if (uiState.isSelectionMode) {
        ZyroTopBar(
            title = "${uiState.selectedIds.size} selected",
            showDivider = true,
            actions = {
                IconButton(onClick = onPlaySelectedAndOpen) {
                    Icon(
                        imageVector = ZyroIcons.Play,
                        contentDescription = "Play selected",
                        tint = ZyroTheme.colors.accent,
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                    )
                }
                IconButton(onClick = { onEvent(HomeUiEvent.OnOpenAddSelectedToPlaylist) }) {
                    Icon(
                        imageVector = ZyroIcons.Playlist,
                        contentDescription = "Add selected to playlist",
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                    )
                }
                IconButton(onClick = { onEvent(HomeUiEvent.OnHideSelected) }) {
                    Icon(
                        imageVector = ZyroIcons.EyeOff,
                        contentDescription = "Hide selected",
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                    )
                }
                IconButton(onClick = { onEvent(HomeUiEvent.OnClearSelection) }) {
                    Icon(
                        imageVector = ZyroIcons.Close,
                        contentDescription = "Clear selection",
                        tint = ZyroTheme.colors.textSecondary,
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                    )
                }
            },
        )
    } else {
        ZyroTopBar(
            title = "ZYRO",
            leadingContent = {
                ZyroBrandMark(size = BRAND_MARK_SIZE_DP.dp)
            },
            actions = {
                if (uiState.showHistory) {
                    IconButton(
                        onClick = { onEvent(HomeUiEvent.OnOpenSheet(HomeSheet.HISTORY)) },
                        modifier = Modifier.semantics { contentDescription = "Playback history" },
                    ) {
                        Icon(
                            imageVector = ZyroIcons.History,
                            contentDescription = null,
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                        )
                    }
                }
                IconButton(
                    onClick = { onEvent(HomeUiEvent.OnRescanLibrary) },
                    modifier = Modifier.semantics { contentDescription = "Rescan library" },
                ) {
                    Icon(
                        imageVector = ZyroIcons.Refresh,
                        contentDescription = null,
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                    )
                }
                IconButton(
                    onClick = { onEvent(HomeUiEvent.OnToggleSearch) },
                    modifier = Modifier.semantics { contentDescription = "Search media" },
                ) {
                    Icon(
                        imageVector = if (uiState.isSearchVisible) ZyroIcons.Close else ZyroIcons.Search,
                        contentDescription = null,
                        tint = if (uiState.isSearchVisible) {
                            ZyroTheme.colors.accent
                        } else {
                            ZyroTheme.colors.textPrimary
                        },
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                    )
                }
            },
        )
    }
}

@Composable
private fun HomeContentList(
    uiState: HomeUiState,
    thumbnailLoader: VideoThumbnailLoader?,
    onEvent: (HomeUiEvent) -> Unit,
    onRequestStoragePermission: () -> Unit,
    onPickVideosClick: () -> Unit,
    onPlayVideoAndOpen: (VideoMedia, List<VideoMedia>) -> Unit,
    onOpenFolders: () -> Unit,
) {
    val strings = ZyroTheme.strings
    val reducedMotion = rememberReducedMotion()
    val searchAnimMs = if (reducedMotion) 0 else ZyroTheme.motion.fastMs
    val gridRows = remember(uiState.videos) { uiState.videos.chunked(2) }
    val currentSelectionMode by rememberUpdatedState(uiState.isSelectionMode)
    val currentVideos by rememberUpdatedState(uiState.videos)
    val currentContinueWatching by rememberUpdatedState(uiState.continueWatching)
    val currentOnEvent by rememberUpdatedState(onEvent)
    val currentOnPlay by rememberUpdatedState(onPlayVideoAndOpen)

    val handleVideoClick = remember {
        { video: VideoMedia ->
            if (currentSelectionMode) {
                currentOnEvent(HomeUiEvent.OnToggleSelection(video.id))
            } else {
                currentOnPlay(video, currentVideos)
            }
        }
    }
    val handleContinueClick = remember {
        { video: VideoMedia ->
            currentOnPlay(video, currentContinueWatching)
        }
    }
    val handleLongClick = remember {
        { video: VideoMedia ->
            currentOnEvent(HomeUiEvent.OnToggleSelection(video.id))
        }
    }
    val handleToggleFavorite = remember {
        { video: VideoMedia ->
            currentOnEvent(HomeUiEvent.OnToggleFavorite(video.id))
        }
    }
    val handleOpenDetails = remember {
        { video: VideoMedia ->
            currentOnEvent(HomeUiEvent.OnOpenDetails(video))
        }
    }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = ZyroTheme.dimens.maxContentWidth)
            .fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = ZyroTheme.spacing.lg,
            vertical = ZyroTheme.spacing.md,
        ),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
    ) {
        item(key = "search_input", contentType = "search_input") {
            AnimatedVisibility(
                visible = uiState.isSearchVisible,
                enter = expandVertically(animationSpec = tween(searchAnimMs)) +
                    fadeIn(animationSpec = tween(searchAnimMs)),
                exit = shrinkVertically(animationSpec = tween(searchAnimMs)) +
                    fadeOut(animationSpec = tween(searchAnimMs)),
            ) {
                ZyroTextField(
                    value = uiState.searchQuery,
                    onValueChange = { currentOnEvent(HomeUiEvent.OnSearchQueryChanged(it)) },
                    placeholder = strings.searchPlaceholder,
                    leadingIcon = ZyroIcons.Search,
                    imeAction = ImeAction.Search,
                )
            }
        }

        if (!uiState.hasStoragePermission) {
            item(key = "permission_banner", contentType = "permission_banner") {
                StoragePermissionCard(
                    onRequestPermission = onRequestStoragePermission,
                    onOpenPicker = onPickVideosClick,
                    onOpenFolders = onOpenFolders,
                )
            }
        }

        if (uiState.showHistory && uiState.continueWatching.isNotEmpty() && !uiState.isSearchVisible) {
            item(key = "continue_watching", contentType = "continue_watching") {
                ContinueWatchingSection(
                    items = uiState.continueWatching,
                    thumbnailLoader = thumbnailLoader,
                    onPlay = handleContinueClick,
                )
            }
        }

        item(key = "library_controls", contentType = "library_controls") {
            LibraryControlsHeader(
                videoCount = uiState.videos.size,
                selectedFilter = uiState.selectedFilter,
                viewMode = uiState.viewMode,
                onSelectFilter = { currentOnEvent(HomeUiEvent.OnFilterSelected(it)) },
                onToggleViewMode = { currentOnEvent(HomeUiEvent.OnToggleViewMode) },
                onOpenSort = { currentOnEvent(HomeUiEvent.OnOpenSheet(HomeSheet.SORT)) },
                onPickVideosClick = onPickVideosClick,
            )
        }

        if (uiState.videos.isEmpty()) {
            item(key = "empty_library", contentType = "empty_library") {
                ZyroEmptyState(
                    icon = ZyroIcons.FolderOpen,
                    title = if (uiState.searchQuery.isNotBlank()) {
                        strings.noMatchingVideos
                    } else {
                        strings.openOrScanVideos
                    },
                    description = strings.openOrScanVideosDesc,
                    actionLabel = strings.openLocalVideos,
                    onActionClick = onPickVideosClick,
                )
            }
        } else if (uiState.viewMode == LibraryViewMode.LIST) {
            itemsIndexed(
                items = uiState.videos,
                key = { _, item -> item.id },
                contentType = { _, _ -> "video_list_row" },
            ) { index, video ->
                val selected = video.id in uiState.selectedIds
                Column {
                    HomeVideoListItem(
                        video = video,
                        thumbnailLoader = thumbnailLoader,
                        isSelected = selected,
                        isSelectionMode = uiState.isSelectionMode,
                        onClick = { handleVideoClick(video) },
                        onLongClick = { handleLongClick(video) },
                        onToggleFavorite = { handleToggleFavorite(video) },
                        onOpenDetails = { handleOpenDetails(video) },
                    )
                    if (index < uiState.videos.lastIndex) {
                        ZyroDivider(
                            color = ZyroTheme.colors.borderSubtle,
                            modifier = Modifier.padding(start = INSET_DIVIDER_START_DP.dp),
                        )
                    }
                }
            }
        } else {
            items(
                items = gridRows,
                key = { row -> row.first().id },
                contentType = { "video_grid_row" },
            ) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
                ) {
                    pair.forEach { video ->
                        HomeVideoGridItem(
                            video = video,
                            thumbnailLoader = thumbnailLoader,
                            isSelected = video.id in uiState.selectedIds,
                            onClick = { handleVideoClick(video) },
                            onLongClick = { handleLongClick(video) },
                            onOpenDetails = { handleOpenDetails(video) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoragePermissionCard(
    onRequestPermission: () -> Unit,
    onOpenPicker: () -> Unit,
    onOpenFolders: () -> Unit,
) {
    val strings = ZyroTheme.strings
    ZyroCard(
        containerColor = ZyroTheme.colors.surface,
        borderColor = ZyroTheme.colors.border,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
            ) {
                ZyroIconBadge(
                    icon = ZyroIcons.FolderOpen,
                    containerColor = ZyroTheme.colors.accentContainer,
                    iconTint = ZyroTheme.colors.accent,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.discoverDeviceVideos,
                        style = ZyroTheme.typography.title,
                        color = ZyroTheme.colors.textPrimary,
                    )
                    Text(
                        text = strings.discoverDeviceVideosSub,
                        style = ZyroTheme.typography.caption,
                        color = ZyroTheme.colors.textSecondary,
                    )
                }
            }
            Text(
                text = strings.discoverDeviceVideosDesc,
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textSecondary,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
            ) {
                ZyroPrimaryButton(onClick = onRequestPermission) {
                    Text(strings.grantAccess, style = ZyroTheme.typography.label)
                }
                ZyroSecondaryButton(onClick = onOpenFolders) {
                    Text(strings.navFolders, style = ZyroTheme.typography.label)
                }
                TextButton(onClick = onOpenPicker) {
                    Text(
                        text = strings.pickFile,
                        style = ZyroTheme.typography.label,
                        color = ZyroTheme.colors.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinueWatchingSection(
    items: List<VideoMedia>,
    thumbnailLoader: VideoThumbnailLoader?,
    onPlay: (VideoMedia) -> Unit,
) {
    val strings = ZyroTheme.strings
    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        ZyroSectionHeader(
            title = strings.continueWatching,
            subtitle = strings.resumeWhereYouLeftOff,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
            items(
                items = items,
                key = { it.id },
                contentType = { "continue_card" },
            ) { video ->
                ContinueWatchingCard(
                    video = video,
                    thumbnailLoader = thumbnailLoader,
                    onClick = { onPlay(video) },
                )
            }
        }
    }
}

@Composable
private fun LibraryControlsHeader(
    videoCount: Int,
    selectedFilter: MediaFilter,
    viewMode: LibraryViewMode,
    onSelectFilter: (MediaFilter) -> Unit,
    onToggleViewMode: () -> Unit,
    onOpenSort: () -> Unit,
    onPickVideosClick: () -> Unit,
) {
    val strings = ZyroTheme.strings
    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        ZyroSectionHeader(
            title = strings.allVideos,
            subtitle = "$videoCount ${strings.localVideosSuffix}",
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPickVideosClick,
                        modifier = Modifier.size(HEADER_ICON_BUTTON_SIZE_DP.dp),
                    ) {
                        Icon(
                            imageVector = ZyroIcons.FolderOpen,
                            contentDescription = "Open local videos",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                        )
                    }
                    IconButton(
                        onClick = onOpenSort,
                        modifier = Modifier.size(HEADER_ICON_BUTTON_SIZE_DP.dp),
                    ) {
                        Icon(
                            imageVector = ZyroIcons.Sort,
                            contentDescription = "Sort videos",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                        )
                    }
                    IconButton(
                        onClick = onToggleViewMode,
                        modifier = Modifier.size(HEADER_ICON_BUTTON_SIZE_DP.dp),
                    ) {
                        Icon(
                            imageVector = if (viewMode == LibraryViewMode.LIST) {
                                ZyroIcons.GridView
                            } else {
                                ZyroIcons.ListView
                            },
                            contentDescription = "Toggle grid or list view",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                        )
                    }
                }
            },
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm)) {
            items(MediaFilter.entries) { filter ->
                val label = when (filter) {
                    MediaFilter.ALL -> strings.filterAll
                    MediaFilter.FAVORITES -> strings.filterFavorites
                    MediaFilter.UNWATCHED -> strings.filterUnwatched
                    MediaFilter.IN_PROGRESS -> strings.filterInProgress
                }
                ZyroFilterPill(
                    label = label,
                    selected = filter == selectedFilter,
                    onClick = { onSelectFilter(filter) },
                )
            }
        }
    }
}

@Composable
private fun HomeActiveSheet(
    uiState: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    onPlayVideoAndOpen: (VideoMedia, List<VideoMedia>) -> Unit,
) {
    when (uiState.activeSheet) {
        HomeSheet.SORT -> HomeSortSheet(
            currentField = uiState.sortField,
            currentOrder = uiState.sortOrder,
            onSelectSort = { field, order ->
                onEvent(HomeUiEvent.OnSortSelected(field, order))
            },
            onDismiss = { onEvent(HomeUiEvent.OnDismissSheet) },
        )
        HomeSheet.HISTORY -> HomeHistorySheet(
            history = uiState.recentHistory,
            onPlayVideo = { video ->
                onEvent(HomeUiEvent.OnDismissSheet)
                onPlayVideoAndOpen(video, uiState.recentHistory)
            },
            onClearHistory = { onEvent(HomeUiEvent.OnClearHistory) },
            onDismiss = { onEvent(HomeUiEvent.OnDismissSheet) },
        )
        HomeSheet.DETAILS -> uiState.detailsTarget?.let { target ->
            HomeMediaDetailsSheet(
                video = target,
                onPlay = {
                    onEvent(HomeUiEvent.OnDismissSheet)
                    onPlayVideoAndOpen(target, uiState.videos)
                },
                onToggleFavorite = {
                    onEvent(HomeUiEvent.OnToggleFavorite(target.id))
                    onEvent(HomeUiEvent.OnDismissSheet)
                },
                onAddToPlaylist = {
                    onEvent(HomeUiEvent.OnOpenAddSingleToPlaylist(target.id))
                },
                onHide = { onEvent(HomeUiEvent.OnHideSingle(target.id)) },
                onDismiss = { onEvent(HomeUiEvent.OnDismissSheet) },
            )
        }
        HomeSheet.ADD_TO_PLAYLIST -> HomeAddToPlaylistSheet(
            playlists = uiState.playlists,
            targetCount = uiState.playlistTargetIds.size,
            onSelectPlaylist = { id -> onEvent(HomeUiEvent.OnAddTargetsToPlaylist(id)) },
            onCreatePlaylist = { name ->
                onEvent(HomeUiEvent.OnCreatePlaylistAndAddTargets(name))
            },
            onDismiss = { onEvent(HomeUiEvent.OnDismissSheet) },
        )
        HomeSheet.NONE -> Unit
    }
}
