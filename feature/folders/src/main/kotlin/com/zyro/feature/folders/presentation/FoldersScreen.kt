package com.zyro.feature.folders.presentation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.FileSizeFormatter
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroBadge
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroEmptyState
import com.zyro.core.designsystem.component.ZyroIconBadge
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroTopBar
import com.zyro.core.designsystem.component.ZyroVideoThumbnail
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.domain.media.MediaSourceType
import com.zyro.domain.media.VideoFolder
import com.zyro.domain.media.VideoMedia

private const val FOLDER_BADGE_SIZE_DP = 42
private const val FOLDER_TRASH_ICON_DP = 18
private const val CHEVRON_ICON_DP = 18
private const val DETAIL_THUMBNAIL_WIDTH_DP = 112
private const val DETAIL_DIVIDER_START_DP = 132
private const val COMPACT_ACTION_BUTTON_DP = 36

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
    val strings = ZyroTheme.strings

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZyroTheme.colors.background),
    ) {
        ZyroTopBar(
            title = activeFolder?.name ?: strings.foldersTitle,
            subtitle = if (activeFolder != null) {
                "${uiState.folderVideos.size} ${strings.videosLabel}"
            } else {
                strings.foldersSubtitle
            },
            leadingContent = if (activeFolder != null) {
                {
                    IconButton(onClick = { onEvent(FoldersUiEvent.OnBackToFolders) }) {
                        Icon(
                            imageVector = ZyroIcons.ArrowBack,
                            contentDescription = "Back to folders",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(ZyroTheme.dimens.iconMd),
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
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                    )
                }
                IconButton(onClick = { onEvent(FoldersUiEvent.OnRescan) }) {
                    Icon(
                        imageVector = ZyroIcons.Refresh,
                        contentDescription = "Rescan folders",
                        tint = ZyroTheme.colors.textPrimary,
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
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
    val videosLabel = ZyroTheme.strings.videosLabel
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
        if (folders.isEmpty()) {
            item(key = "empty_folders", contentType = "empty_folders") {
                val strings = ZyroTheme.strings
                ZyroEmptyState(
                    icon = ZyroIcons.Folder,
                    title = strings.noFoldersTitle,
                    description = strings.noFoldersDesc,
                    actionLabel = strings.addFolderSaf,
                    onActionClick = onAddSafFolder,
                )
            }
        } else {
            itemsIndexed(
                items = folders,
                key = { _, folder -> folder.id },
                contentType = { _, _ -> "folder_row" },
            ) { index, folder ->
                val isSaf = folder.sourceType == MediaSourceType.SAF
                val subtitle = remember(folder.itemCount, folder.totalDurationMs, videosLabel) {
                    "${folder.itemCount} $videosLabel • ${TimeFormatter.formatDuration(folder.totalDurationMs)}"
                }
                Column {
                    ZyroListRow(
                        title = folder.name,
                        subtitle = subtitle,
                        leadingContent = {
                            ZyroIconBadge(
                                icon = ZyroIcons.Folder,
                                size = FOLDER_BADGE_SIZE_DP.dp,
                                containerColor = if (isSaf) {
                                    ZyroTheme.colors.accentContainer
                                } else {
                                    ZyroTheme.colors.surfaceSubtle
                                },
                                iconTint = if (isSaf) {
                                    ZyroTheme.colors.accent
                                } else {
                                    ZyroTheme.colors.textSecondary
                                },
                            )
                        },
                        trailing = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                            ) {
                                if (isSaf) {
                                    ZyroBadge(text = "SAF")
                                    IconButton(
                                        onClick = { onRemoveSafFolder(folder.id) },
                                        modifier = Modifier.size(COMPACT_ACTION_BUTTON_DP.dp),
                                    ) {
                                        Icon(
                                            imageVector = ZyroIcons.Trash,
                                            contentDescription = "Remove SAF folder",
                                            tint = ZyroTheme.colors.textSecondary,
                                            modifier = Modifier.size(FOLDER_TRASH_ICON_DP.dp),
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = ZyroIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = ZyroTheme.colors.textTertiary,
                                    modifier = Modifier.size(CHEVRON_ICON_DP.dp),
                                )
                            }
                        },
                        onClick = { onSelectFolder(folder) },
                    )
                    if (index < folders.lastIndex) {
                        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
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
            .widthIn(max = ZyroTheme.dimens.maxContentWidth)
            .fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = ZyroTheme.spacing.lg,
            vertical = ZyroTheme.spacing.md,
        ),
    ) {
        if (videos.isEmpty()) {
            item(key = "empty_folder_videos", contentType = "empty_folder_videos") {
                val strings = ZyroTheme.strings
                ZyroEmptyState(
                    icon = ZyroIcons.FolderOpen,
                    title = strings.noVisibleFolderVideos,
                    description = strings.noVisibleFolderVideosDesc,
                )
            }
        } else {
            itemsIndexed(
                items = videos,
                key = { _, item -> item.id },
                contentType = { _, _ -> "folder_video_row" },
            ) { index, video ->
                val formattedSize = remember(video.sizeBytes) {
                    FileSizeFormatter.formatBytes(video.sizeBytes)
                }
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ZyroTheme.shapes.lg)
                            .clickable { onPlayVideo(video) }
                            .padding(
                                horizontal = ZyroTheme.spacing.sm,
                                vertical = ZyroTheme.spacing.md,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
                    ) {
                        ZyroVideoThumbnail(
                            uri = video.uri,
                            modifiedEpochSec = video.dateModifiedEpochSec,
                            durationMs = video.durationMs,
                            progressFraction = video.progressFraction,
                            thumbnailLoader = thumbnailLoader,
                            modifier = Modifier.width(DETAIL_THUMBNAIL_WIDTH_DP.dp),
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
                                text = formattedSize,
                                style = ZyroTheme.typography.caption,
                                color = ZyroTheme.colors.textSecondary,
                            )
                        }
                    }
                    if (index < videos.lastIndex) {
                        ZyroDivider(
                            color = ZyroTheme.colors.borderSubtle,
                            modifier = Modifier.padding(start = DETAIL_DIVIDER_START_DP.dp),
                        )
                    }
                }
            }
        }
    }
}
