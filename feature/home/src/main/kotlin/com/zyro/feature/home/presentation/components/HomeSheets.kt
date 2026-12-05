package com.zyro.feature.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.FileSizeFormatter
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroModalBottomSheet
import com.zyro.core.designsystem.component.ZyroPrimaryButton
import com.zyro.core.designsystem.component.ZyroSegmentedSelector
import com.zyro.core.designsystem.component.ZyroSheetHeader
import com.zyro.core.designsystem.component.ZyroTextField
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.domain.media.PlaylistSummary
import com.zyro.domain.media.SortOrder
import com.zyro.domain.media.VideoMedia
import com.zyro.domain.media.VideoSortField

private const val CHECK_ICON_SIZE_DP = 18

@Composable
fun HomeSortSheet(
    currentField: VideoSortField,
    currentOrder: SortOrder,
    onSelectSort: (VideoSortField, SortOrder) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedOrder by remember(currentOrder) { mutableStateOf(currentOrder) }
    val strings = ZyroTheme.strings

    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
        ) {
            ZyroSheetHeader(
                title = strings.sortVideos,
                subtitle = strings.sortVideosSub,
            )
            ZyroSegmentedSelector(
                options = SortOrder.entries,
                selectedOption = selectedOrder,
                optionLabel = { order ->
                    if (order == SortOrder.ASCENDING) strings.ascending else strings.descending
                },
                onOptionSelected = { selectedOrder = it },
                modifier = Modifier.padding(horizontal = ZyroTheme.spacing.xl),
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            VideoSortField.entries.forEach { field ->
                val label = when (field) {
                    VideoSortField.TITLE -> strings.sortTitle
                    VideoSortField.DATE_ADDED -> strings.sortDateAdded
                    VideoSortField.DURATION -> strings.sortDuration
                    VideoSortField.SIZE -> strings.sortSize
                }
                val isSelected = field == currentField
                ZyroListRow(
                    title = label,
                    modifier = Modifier.background(
                        if (isSelected) ZyroTheme.colors.accentContainer else Color.Transparent,
                    ),
                    trailing = if (isSelected) {
                        {
                            Icon(
                                imageVector = ZyroIcons.Check,
                                contentDescription = "Selected",
                                tint = ZyroTheme.colors.accent,
                                modifier = Modifier.size(CHECK_ICON_SIZE_DP.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = { onSelectSort(field, selectedOrder) },
                )
            }
        }
    }
}

@Composable
fun HomeHistorySheet(
    history: List<VideoMedia>,
    onPlayVideo: (VideoMedia) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = ZyroTheme.strings
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = strings.recentlyPlayed,
            subtitle = if (history.isEmpty()) strings.noHistory else "${history.size}",
            trailing = if (history.isNotEmpty()) {
                {
                    TextButton(onClick = onClearHistory) {
                        Text(
                            text = strings.clear,
                            style = ZyroTheme.typography.label,
                            color = ZyroTheme.colors.error,
                        )
                    }
                }
            } else {
                null
            },
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        if (history.isEmpty()) {
            Text(
                text = strings.noHistoryRecorded,
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textSecondary,
                modifier = Modifier.padding(ZyroTheme.spacing.xl),
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(vertical = ZyroTheme.spacing.xs)) {
                items(items = history, key = { it.id }) { item ->
                    ZyroListRow(
                        title = item.title,
                        subtitle = "${item.folderName} • Played ${item.playCount}x",
                        leadingIcon = ZyroIcons.Play,
                        onClick = { onPlayVideo(item) },
                    )
                }
            }
        }
    }
}

@Composable
fun HomeMediaDetailsSheet(
    video: VideoMedia,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onHide: () -> Unit,
    onDismiss: () -> Unit,
) {
    val resolution = if (video.width > 0 && video.height > 0) {
        "${video.width} × ${video.height}"
    } else {
        "Unknown"
    }

    val strings = ZyroTheme.strings
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = video.displayName,
            subtitle = "${video.folderName} • ${video.sourceType.name}",
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        ZyroListRow(
            title = strings.sortDuration,
            subtitle = TimeFormatter.formatDuration(video.durationMs),
        )
        ZyroListRow(
            title = "Resolution & Format",
            subtitle = "$resolution • ${video.mimeType ?: "video"}",
        )
        ZyroListRow(
            title = strings.sortSize,
            subtitle = FileSizeFormatter.formatBytes(video.sizeBytes),
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        ZyroListRow(
            title = strings.playNow,
            leadingIcon = ZyroIcons.Play,
            onClick = onPlay,
        )
        ZyroListRow(
            title = if (video.isFavorite) strings.removeFromFavorites else strings.addToFavorites,
            leadingIcon = if (video.isFavorite) ZyroIcons.HeartFilled else ZyroIcons.Heart,
            onClick = onToggleFavorite,
        )
        ZyroListRow(
            title = strings.addToPlaylist,
            leadingIcon = ZyroIcons.Playlist,
            onClick = onAddToPlaylist,
        )
        ZyroListRow(
            title = strings.moveToPrivateVault,
            subtitle = strings.moveToPrivateVaultSub,
            leadingIcon = ZyroIcons.Vault,
            onClick = onHide,
        )
    }
}

@Composable
fun HomeAddToPlaylistSheet(
    playlists: List<PlaylistSummary>,
    targetCount: Int,
    onSelectPlaylist: (Long) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var newName by remember { mutableStateOf("") }

    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
        ) {
            ZyroSheetHeader(
                title = "Add to Playlist",
                subtitle = "$targetCount video(s) selected",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ZyroTheme.spacing.xl),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
            ) {
                ZyroTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = "New playlist name",
                    modifier = Modifier.weight(1f),
                    onImeAction = {
                        if (newName.isNotBlank()) {
                            onCreatePlaylist(newName.trim())
                        }
                    },
                )
                ZyroPrimaryButton(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onCreatePlaylist(newName.trim())
                        }
                    },
                    enabled = newName.isNotBlank(),
                ) {
                    Text("Create", style = ZyroTheme.typography.label)
                }
            }
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            playlists.forEach { playlist ->
                ZyroListRow(
                    title = playlist.name,
                    subtitle = "${playlist.itemCount} videos",
                    leadingIcon = ZyroIcons.Playlist,
                    onClick = { onSelectPlaylist(playlist.id) },
                )
            }
        }
    }
}
