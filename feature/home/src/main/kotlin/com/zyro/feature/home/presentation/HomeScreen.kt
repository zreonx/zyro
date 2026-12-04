package com.zyro.feature.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.designsystem.component.ZyroCard
import com.zyro.core.designsystem.component.ZyroEmptyState
import com.zyro.core.designsystem.component.ZyroSectionHeader
import com.zyro.core.designsystem.component.ZyroTopBar
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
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
    onOpenPlaylists: () -> Unit,
    onOpenSettings: () -> Unit,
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
                onOpenPlaylists = onOpenPlaylists,
                onOpenSettings = onOpenSettings,
            )
        }
    }

    HomeActiveSheet(
        uiState = uiState,
        onEvent = onEvent,
        onPlayVideoAndOpen = onPlayVideoAndOpen,
    )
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
            actions = {
                IconButton(onClick = onPlaySelectedAndOpen) {
                    Icon(
                        imageVector = ZyroIcons.Play,
                        contentDescription = "Play selected",
                        tint = ZyroTheme.colors.accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = { onEvent(HomeUiEvent.OnOpenAddSelectedToPlaylist) }) {
                    Icon(
                        imageVector = ZyroIcons.Playlist,
                        contentDescription = "Add selected to playlist",
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = { onEvent(HomeUiEvent.OnHideSelected) }) {
                    Icon(
                        imageVector = ZyroIcons.EyeOff,
                        contentDescription = "Hide selected",
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = { onEvent(HomeUiEvent.OnClearSelection) }) {
                    Icon(
                        imageVector = ZyroIcons.Close,
                        contentDescription = "Clear selection",
                        tint = ZyroTheme.colors.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
        )
    } else {
        ZyroTopBar(
            title = "ZYRO",
            subtitle = "Play Without Limits.",
            actions = {
                IconButton(
                    onClick = { onEvent(HomeUiEvent.OnOpenSheet(HomeSheet.HISTORY)) },
                    modifier = Modifier.semantics { contentDescription = "Playback history" },
                ) {
                    Icon(
                        imageVector = ZyroIcons.History,
                        contentDescription = null,
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = { onEvent(HomeUiEvent.OnRescanLibrary) },
                    modifier = Modifier.semantics { contentDescription = "Rescan library" },
                ) {
                    Icon(
                        imageVector = ZyroIcons.Refresh,
                        contentDescription = null,
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = { onEvent(HomeUiEvent.OnToggleSearch) },
                    modifier = Modifier.semantics { contentDescription = "Search media" },
                ) {
                    Icon(
                        imageVector = ZyroIcons.Search,
                        contentDescription = null,
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(20.dp),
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
    onOpenPlaylists: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = ZyroTheme.spacing.lg,
            vertical = ZyroTheme.spacing.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xl),
    ) {
        if (uiState.isSearchVisible) {
            item(key = "search_input") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { onEvent(HomeUiEvent.OnSearchQueryChanged(it)) },
                    placeholder = { Text("Search local videos or folders") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (!uiState.hasStoragePermission) {
            item(key = "permission_banner") {
                StoragePermissionCard(
                    onRequestPermission = onRequestStoragePermission,
                    onOpenPicker = onPickVideosClick,
                    onOpenFolders = onOpenFolders,
                )
            }
        }

        if (uiState.continueWatching.isNotEmpty() && !uiState.isSearchVisible) {
            item(key = "continue_watching") {
                ContinueWatchingSection(
                    items = uiState.continueWatching,
                    thumbnailLoader = thumbnailLoader,
                    onPlay = { video -> onPlayVideoAndOpen(video, uiState.continueWatching) },
                )
            }
        }

        item(key = "library_controls") {
            LibraryControlsHeader(
                videoCount = uiState.videos.size,
                selectedFilter = uiState.selectedFilter,
                viewMode = uiState.viewMode,
                onSelectFilter = { onEvent(HomeUiEvent.OnFilterSelected(it)) },
                onToggleViewMode = { onEvent(HomeUiEvent.OnToggleViewMode) },
                onOpenSort = { onEvent(HomeUiEvent.OnOpenSheet(HomeSheet.SORT)) },
                onPickVideosClick = onPickVideosClick,
            )
        }

        if (uiState.videos.isEmpty()) {
            item(key = "empty_library") {
                ZyroEmptyState(
                    icon = ZyroIcons.FolderOpen,
                    title = if (uiState.searchQuery.isNotBlank()) {
                        "No matching videos"
                    } else {
                        "Open or scan local videos"
                    },
                    description = "Pick files directly, add folders via Storage Access Framework, " +
                        "or grant media access to index your offline library.",
                    actionLabel = "Open Local Videos",
                    onActionClick = onPickVideosClick,
                )
            }
        } else if (uiState.viewMode == LibraryViewMode.LIST) {
            items(items = uiState.videos, key = { it.id }) { video ->
                val selected = video.id in uiState.selectedIds
                HomeVideoListItem(
                    video = video,
                    thumbnailLoader = thumbnailLoader,
                    isSelected = selected,
                    isSelectionMode = uiState.isSelectionMode,
                    onClick = {
                        if (uiState.isSelectionMode) {
                            onEvent(HomeUiEvent.OnToggleSelection(video.id))
                        } else {
                            onPlayVideoAndOpen(video, uiState.videos)
                        }
                    },
                    onLongClick = { onEvent(HomeUiEvent.OnToggleSelection(video.id)) },
                    onToggleFavorite = { onEvent(HomeUiEvent.OnToggleFavorite(video.id)) },
                    onOpenDetails = { onEvent(HomeUiEvent.OnOpenDetails(video)) },
                )
            }
        } else {
            val rows = uiState.videos.chunked(2)
            items(items = rows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
                ) {
                    pair.forEach { video ->
                        HomeVideoGridItem(
                            video = video,
                            thumbnailLoader = thumbnailLoader,
                            isSelected = video.id in uiState.selectedIds,
                            onClick = {
                                if (uiState.isSelectionMode) {
                                    onEvent(HomeUiEvent.OnToggleSelection(video.id))
                                } else {
                                    onPlayVideoAndOpen(video, uiState.videos)
                                }
                            },
                            onLongClick = { onEvent(HomeUiEvent.OnToggleSelection(video.id)) },
                            onOpenDetails = { onEvent(HomeUiEvent.OnOpenDetails(video)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item(key = "quick_shortcuts") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
            ) {
                OutlinedButton(onClick = onOpenFolders, modifier = Modifier.weight(1f)) {
                    Text("Folders")
                }
                OutlinedButton(onClick = onOpenPlaylists, modifier = Modifier.weight(1f)) {
                    Text("Playlists")
                }
                OutlinedButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                    Text("Settings")
                }
            }
        }
    }
}

@Composable
private fun StoragePermissionCard(
    onRequestPermission: () -> Unit,
    onOpenPicker: () -> Unit,
    onOpenFolders: () -> Unit,
) {
    ZyroCard(containerColor = ZyroTheme.colors.surfaceSubtle) {
        Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm)) {
            Text(
                text = "Discover device videos",
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
            )
            Text(
                text = "Grant read-video access for automatic library discovery, or browse " +
                    "explicitly selected folders via SAF.",
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textSecondary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm)) {
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZyroTheme.colors.accent,
                        contentColor = ZyroTheme.colors.onAccent,
                    ),
                ) {
                    Text("Grant Access")
                }
                OutlinedButton(onClick = onOpenFolders) {
                    Text("SAF Folders")
                }
                TextButton(onClick = onOpenPicker) {
                    Text("Pick File")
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
    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        ZyroSectionHeader(
            title = "Continue Watching",
            subtitle = "Resume where you left off",
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
            items(items = items, key = { it.id }) { video ->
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
    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm)) {
        ZyroSectionHeader(
            title = "All Videos",
            subtitle = "$videoCount local videos",
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPickVideosClick) {
                        Icon(
                            imageVector = ZyroIcons.FolderOpen,
                            contentDescription = "Open local videos",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = onOpenSort) {
                        Icon(
                            imageVector = ZyroIcons.Sort,
                            contentDescription = "Sort videos",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = onToggleViewMode) {
                        Icon(
                            imageVector = if (viewMode == LibraryViewMode.LIST) {
                                ZyroIcons.GridView
                            } else {
                                ZyroIcons.ListView
                            },
                            contentDescription = "Toggle grid or list view",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            },
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm)) {
            items(MediaFilter.entries) { filter ->
                val label = when (filter) {
                    MediaFilter.ALL -> "All"
                    MediaFilter.FAVORITES -> "Favorites"
                    MediaFilter.UNWATCHED -> "Unwatched"
                    MediaFilter.IN_PROGRESS -> "In Progress"
                }
                FilterChip(
                    selected = filter == selectedFilter,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(text = label, style = ZyroTheme.typography.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ZyroTheme.colors.accentContainer,
                        selectedLabelColor = ZyroTheme.colors.onAccentContainer,
                    ),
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
