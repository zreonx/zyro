package com.zyro.feature.playlists.presentation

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.designsystem.component.ZyroCard
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroEmptyState
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroTopBar
import com.zyro.core.designsystem.component.ZyroVideoThumbnail
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.domain.media.PlaylistDetail
import com.zyro.domain.media.PlaylistSummary

@Composable
fun PlaylistsScreen(
    uiState: PlaylistsUiState,
    thumbnailLoader: VideoThumbnailLoader?,
    onEvent: (PlaylistsUiEvent) -> Unit,
    onPlayPlaylistAndOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePlaylist = uiState.selectedPlaylist

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZyroTheme.colors.background),
    ) {
        ZyroTopBar(
            title = activePlaylist?.name ?: "Playlists",
            subtitle = if (activePlaylist != null) {
                "${activePlaylist.items.size} videos"
            } else {
                "Offline video collections"
            },
            leadingContent = if (activePlaylist != null) {
                {
                    IconButton(onClick = { onEvent(PlaylistsUiEvent.OnClosePlaylist) }) {
                        Icon(
                            imageVector = ZyroIcons.ArrowBack,
                            contentDescription = "Back to playlists",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            } else {
                null
            },
            actions = {
                if (activePlaylist != null && activePlaylist.items.isNotEmpty()) {
                    Button(
                        onClick = { onPlayPlaylistAndOpen(0) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ZyroTheme.colors.accent,
                            contentColor = ZyroTheme.colors.onAccent,
                        ),
                    ) {
                        Text("Play All", style = ZyroTheme.typography.label)
                    }
                } else if (activePlaylist == null) {
                    IconButton(onClick = { onEvent(PlaylistsUiEvent.OnShowCreateDialog) }) {
                        Icon(
                            imageVector = ZyroIcons.Plus,
                            contentDescription = "Create playlist",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            },
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (activePlaylist != null) {
                PlaylistDetailContent(
                    detail = activePlaylist,
                    thumbnailLoader = thumbnailLoader,
                    onEvent = onEvent,
                    onPlayAt = onPlayPlaylistAndOpen,
                )
            } else {
                PlaylistListContent(
                    playlists = uiState.playlists,
                    onEvent = onEvent,
                )
            }
        }
    }

    if (uiState.isCreateDialogVisible) {
        PlaylistNameDialog(
            title = "New Playlist",
            initialName = "",
            confirmLabel = "Create",
            onConfirm = { name -> onEvent(PlaylistsUiEvent.OnCreatePlaylist(name)) },
            onDismiss = { onEvent(PlaylistsUiEvent.OnDismissCreateDialog) },
        )
    }

    uiState.renameTarget?.let { target ->
        PlaylistNameDialog(
            title = "Rename Playlist",
            initialName = target.name,
            confirmLabel = "Save",
            onConfirm = { name -> onEvent(PlaylistsUiEvent.OnRenamePlaylist(target.id, name)) },
            onDismiss = { onEvent(PlaylistsUiEvent.OnDismissRenameDialog) },
        )
    }
}

@Composable
private fun PlaylistListContent(
    playlists: List<PlaylistSummary>,
    onEvent: (PlaylistsUiEvent) -> Unit,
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
        if (playlists.isEmpty()) {
            item(key = "empty_playlists") {
                ZyroEmptyState(
                    icon = ZyroIcons.Playlist,
                    title = "No playlists yet",
                    description = "Create an offline playlist to organize and queue local videos.",
                    actionLabel = "Create Playlist",
                    onActionClick = { onEvent(PlaylistsUiEvent.OnShowCreateDialog) },
                )
            }
        } else {
            item(key = "playlists_card") {
                ZyroCard(contentPadding = PaddingValues(0.dp)) {
                    playlists.forEachIndexed { index, playlist ->
                        ZyroListRow(
                            title = playlist.name,
                            subtitle = "${playlist.itemCount} videos",
                            leadingIcon = ZyroIcons.Playlist,
                            trailing = {
                                Row {
                                    TextButton(
                                        onClick = {
                                            onEvent(PlaylistsUiEvent.OnShowRenameDialog(playlist))
                                        },
                                    ) {
                                        Text("Rename")
                                    }
                                    IconButton(
                                        onClick = {
                                            onEvent(PlaylistsUiEvent.OnDeletePlaylist(playlist.id))
                                        },
                                    ) {
                                        Icon(
                                            imageVector = ZyroIcons.Trash,
                                            contentDescription = "Delete playlist",
                                            tint = ZyroTheme.colors.textSecondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                            onClick = { onEvent(PlaylistsUiEvent.OnOpenPlaylist(playlist.id)) },
                        )
                        if (index < playlists.lastIndex) {
                            ZyroDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistDetailContent(
    detail: PlaylistDetail,
    thumbnailLoader: VideoThumbnailLoader?,
    onEvent: (PlaylistsUiEvent) -> Unit,
    onPlayAt: (Int) -> Unit,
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
        if (detail.items.isEmpty()) {
            item(key = "empty_detail") {
                ZyroEmptyState(
                    icon = ZyroIcons.Playlist,
                    title = "Playlist is empty",
                    description = "Add videos from Home using media details or multi-selection.",
                )
            }
        } else {
            itemsIndexed(
                items = detail.items,
                key = { _, item -> item.id },
            ) { index, video ->
                ZyroCard(onClick = { onPlayAt(index) }) {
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
                            modifier = Modifier.width(96.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = video.title,
                                style = ZyroTheme.typography.bodyLarge,
                                color = ZyroTheme.colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = video.folderName,
                                style = ZyroTheme.typography.caption,
                                color = ZyroTheme.colors.textSecondary,
                                maxLines = 1,
                            )
                        }
                        Row {
                            if (index > 0) {
                                TextButton(
                                    onClick = {
                                        onEvent(PlaylistsUiEvent.OnMoveItem(index, index - 1))
                                    },
                                ) {
                                    Text("Up")
                                }
                            }
                            if (index < detail.items.lastIndex) {
                                TextButton(
                                    onClick = {
                                        onEvent(PlaylistsUiEvent.OnMoveItem(index, index + 1))
                                    },
                                ) {
                                    Text("Down")
                                }
                            }
                            IconButton(
                                onClick = { onEvent(PlaylistsUiEvent.OnRemoveItem(video.id)) },
                            ) {
                                Icon(
                                    imageVector = ZyroIcons.Close,
                                    contentDescription = "Remove from playlist",
                                    tint = ZyroTheme.colors.textSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistNameDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZyroTheme.colors.surface,
        title = { Text(text = title, style = ZyroTheme.typography.title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Playlist name") },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (text.isNotBlank()) {
                        onConfirm(text.trim())
                    }
                },
                enabled = text.isNotBlank(),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
