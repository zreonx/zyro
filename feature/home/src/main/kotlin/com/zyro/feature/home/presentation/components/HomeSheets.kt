package com.zyro.feature.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.FileSizeFormatter
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroSegmentedSelector
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.domain.media.PlaylistSummary
import com.zyro.domain.media.SortOrder
import com.zyro.domain.media.VideoMedia
import com.zyro.domain.media.VideoSortField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeSortSheet(
    currentField: VideoSortField,
    currentOrder: SortOrder,
    onSelectSort: (VideoSortField, SortOrder) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedOrder by remember(currentOrder) { mutableStateOf(currentOrder) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZyroTheme.colors.surface,
        contentColor = ZyroTheme.colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = ZyroTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
        ) {
            Text(
                text = "Sort Videos",
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
                modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
            )
            ZyroSegmentedSelector(
                options = SortOrder.entries,
                selectedOption = selectedOrder,
                optionLabel = { order ->
                    if (order == SortOrder.ASCENDING) "Ascending" else "Descending"
                },
                onOptionSelected = { selectedOrder = it },
                modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
            )
            ZyroDivider()
            VideoSortField.entries.forEach { field ->
                val label = when (field) {
                    VideoSortField.TITLE -> "Title"
                    VideoSortField.DATE_ADDED -> "Date Added"
                    VideoSortField.DURATION -> "Duration"
                    VideoSortField.SIZE -> "File Size"
                }
                ZyroListRow(
                    title = label,
                    trailing = if (field == currentField) {
                        {
                            Icon(
                                imageVector = ZyroIcons.Check,
                                contentDescription = "Selected",
                                tint = ZyroTheme.colors.accent,
                                modifier = Modifier.size(18.dp),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeHistorySheet(
    history: List<VideoMedia>,
    onPlayVideo: (VideoMedia) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZyroTheme.colors.surface,
        contentColor = ZyroTheme.colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = ZyroTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ZyroTheme.spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Recently Played",
                    style = ZyroTheme.typography.title,
                    color = ZyroTheme.colors.textPrimary,
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClearHistory) {
                        Text(
                            text = "Clear",
                            style = ZyroTheme.typography.label,
                            color = ZyroTheme.colors.error,
                        )
                    }
                }
            }
            ZyroDivider()
            if (history.isEmpty()) {
                Text(
                    text = "No playback history recorded yet.",
                    style = ZyroTheme.typography.body,
                    color = ZyroTheme.colors.textSecondary,
                    modifier = Modifier.padding(ZyroTheme.spacing.lg),
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = ZyroTheme.spacing.md)) {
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
}

@OptIn(ExperimentalMaterial3Api::class)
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZyroTheme.colors.surface,
        contentColor = ZyroTheme.colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = ZyroTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
        ) {
            Text(
                text = video.displayName,
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
                modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
            )
            Text(
                text = "${video.folderName} • ${video.sourceType.name}",
                style = ZyroTheme.typography.caption,
                color = ZyroTheme.colors.textSecondary,
                modifier = Modifier.padding(
                    horizontal = ZyroTheme.spacing.lg,
                    vertical = ZyroTheme.spacing.xs,
                ),
            )
            ZyroDivider()
            ZyroListRow(
                title = "Duration",
                subtitle = TimeFormatter.formatDuration(video.durationMs),
            )
            ZyroListRow(
                title = "Resolution & Format",
                subtitle = "$resolution • ${video.mimeType ?: "video"}",
            )
            ZyroListRow(
                title = "Size",
                subtitle = FileSizeFormatter.formatBytes(video.sizeBytes),
            )
            ZyroDivider()
            ZyroListRow(
                title = "Play Now",
                leadingIcon = ZyroIcons.Play,
                onClick = onPlay,
            )
            ZyroListRow(
                title = if (video.isFavorite) "Remove from Favorites" else "Add to Favorites",
                leadingIcon = if (video.isFavorite) ZyroIcons.HeartFilled else ZyroIcons.Heart,
                onClick = onToggleFavorite,
            )
            ZyroListRow(
                title = "Add to Playlist",
                leadingIcon = ZyroIcons.Playlist,
                onClick = onAddToPlaylist,
            )
            ZyroListRow(
                title = "Hide from Library",
                subtitle = "Hides from ordinary views (not encrypted)",
                leadingIcon = ZyroIcons.EyeOff,
                onClick = onHide,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeAddToPlaylistSheet(
    playlists: List<PlaylistSummary>,
    targetCount: Int,
    onSelectPlaylist: (Long) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var newName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZyroTheme.colors.surface,
        contentColor = ZyroTheme.colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = ZyroTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
        ) {
            Text(
                text = "Add $targetCount video(s) to playlist",
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
                modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ZyroTheme.spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
            ) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("New playlist name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onCreatePlaylist(newName.trim())
                        }
                    },
                    enabled = newName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZyroTheme.colors.accent,
                        contentColor = ZyroTheme.colors.onAccent,
                    ),
                ) {
                    Text("Create")
                }
            }
            ZyroDivider()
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
