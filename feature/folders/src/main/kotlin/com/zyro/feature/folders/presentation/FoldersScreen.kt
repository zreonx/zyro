package com.zyro.feature.folders.presentation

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.FileSizeFormatter
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroBadge
import com.zyro.core.designsystem.component.ZyroCard
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroEmptyState
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroTopBar
import com.zyro.core.designsystem.component.ZyroVideoThumbnail
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.domain.media.MediaSourceType
import com.zyro.domain.media.VideoFolder
import com.zyro.domain.media.VideoMedia

@Composable
fun FoldersScreen(
    uiState: FoldersUiState,
    thumbnailLoader: VideoThumbnailLoader?,
    onEvent: (FoldersUiEvent) -> Unit,
    onAddSafFolder: () -> Unit,
    onPlayVideoAndOpen: (VideoMedia) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeFolder = uiState.selectedFolder

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZyroTheme.colors.background),
    ) {
        ZyroTopBar(
            title = activeFolder?.name ?: "Folders",
            subtitle = if (activeFolder != null) {
                "${uiState.folderVideos.size} videos"
            } else {
                "MediaStore & SAF directories"
            },
            leadingContent = if (activeFolder != null) {
                {
                    IconButton(onClick = { onEvent(FoldersUiEvent.OnBackToFolders) }) {
                        Icon(
                            imageVector = ZyroIcons.ArrowBack,
                            contentDescription = "Back to folders",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            } else {
                null
            },
            actions = {
                IconButton(onClick = onAddSafFolder) {
                    Icon(
                        imageVector = ZyroIcons.Plus,
                        contentDescription = "Add SAF folder",
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = { onEvent(FoldersUiEvent.OnRescan) }) {
                    Icon(
                        imageVector = ZyroIcons.Refresh,
                        contentDescription = "Rescan folders",
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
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
            if (activeFolder != null) {
                FolderVideosList(
                    videos = uiState.folderVideos,
                    thumbnailLoader = thumbnailLoader,
                    onPlayVideo = onPlayVideoAndOpen,
                )
            } else {
                FoldersListContent(
                    folders = uiState.folders,
                    onSelectFolder = { onEvent(FoldersUiEvent.OnSelectFolder(it)) },
                    onRemoveSafFolder = { onEvent(FoldersUiEvent.OnRemoveSafFolder(it)) },
                    onAddSafFolder = onAddSafFolder,
                )
            }
        }
    }
}

@Composable
private fun FoldersListContent(
    folders: List<VideoFolder>,
    onSelectFolder: (VideoFolder) -> Unit,
    onRemoveSafFolder: (String) -> Unit,
    onAddSafFolder: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = ZyroTheme.spacing.lg,
            vertical = ZyroTheme.spacing.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
    ) {
        if (folders.isEmpty()) {
            item(key = "empty_folders") {
                ZyroEmptyState(
                    icon = ZyroIcons.Folder,
                    title = "No video folders indexed",
                    description = "Add a directory via Storage Access Framework or grant video " +
                        "storage access from Home to browse folders.",
                    actionLabel = "Add Folder (SAF)",
                    onActionClick = onAddSafFolder,
                )
            }
        } else {
            item(key = "folders_card") {
                ZyroCard(contentPadding = PaddingValues(0.dp)) {
                    folders.forEachIndexed { index, folder ->
                        val duration = TimeFormatter.formatDuration(folder.totalDurationMs)
                        ZyroListRow(
                            title = folder.name,
                            subtitle = "${folder.itemCount} videos • $duration",
                            leadingIcon = ZyroIcons.Folder,
                            trailing = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                                ) {
                                    ZyroBadge(
                                        text = if (folder.sourceType == MediaSourceType.SAF) {
                                            "SAF"
                                        } else {
                                            "MediaStore"
                                        },
                                        containerColor = ZyroTheme.colors.surfaceSubtle,
                                        contentColor = ZyroTheme.colors.textSecondary,
                                    )
                                    if (folder.sourceType == MediaSourceType.SAF) {
                                        IconButton(onClick = { onRemoveSafFolder(folder.id) }) {
                                            Icon(
                                                imageVector = ZyroIcons.Trash,
                                                contentDescription = "Remove SAF folder",
                                                tint = ZyroTheme.colors.textSecondary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            },
                            onClick = { onSelectFolder(folder) },
                        )
                        if (index < folders.lastIndex) {
                            ZyroDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderVideosList(
    videos: List<VideoMedia>,
    thumbnailLoader: VideoThumbnailLoader?,
    onPlayVideo: (VideoMedia) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = ZyroTheme.spacing.lg,
            vertical = ZyroTheme.spacing.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
    ) {
        if (videos.isEmpty()) {
            item(key = "empty_folder_videos") {
                ZyroEmptyState(
                    icon = ZyroIcons.FolderOpen,
                    title = "No visible videos in folder",
                    description = "This folder currently has no accessible or unhidden videos.",
                )
            }
        } else {
            items(items = videos, key = { it.id }) { video ->
                ZyroCard(onClick = { onPlayVideo(video) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
                    ) {
                        ZyroVideoThumbnail(
                            uri = video.uri,
                            modifiedEpochSec = video.dateModifiedEpochSec,
                            durationMs = video.durationMs,
                            progressFraction = video.progressFraction,
                            thumbnailLoader = thumbnailLoader,
                            modifier = Modifier.width(108.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                        ) {
                            Text(
                                text = video.title,
                                style = ZyroTheme.typography.bodyLarge,
                                color = ZyroTheme.colors.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = FileSizeFormatter.formatBytes(video.sizeBytes),
                                style = ZyroTheme.typography.caption,
                                color = ZyroTheme.colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}
