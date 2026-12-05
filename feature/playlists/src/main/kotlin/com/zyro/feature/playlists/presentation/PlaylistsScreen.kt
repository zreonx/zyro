package com.zyro.feature.playlists.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroEmptyState
import com.zyro.core.designsystem.component.ZyroIconBadge
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroPrimaryButton
import com.zyro.core.designsystem.component.ZyroTextField
import com.zyro.core.designsystem.component.ZyroTopBar
import com.zyro.core.designsystem.component.ZyroVideoThumbnail
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.domain.media.PlaylistDetail
import com.zyro.domain.media.PlaylistSummary

private const val PLAYLIST_BADGE_SIZE_DP = 42
private const val ACTION_ICON_SIZE_DP = 18
private const val COMPACT_ACTION_BUTTON_DP = 36
private const val PLAY_BUTTON_ICON_DP = 16
private const val DETAIL_THUMBNAIL_WIDTH_DP = 104
private const val DETAIL_DIVIDER_START_DP = 124

@Composable
fun PlaylistsScreen(
    uiState: PlaylistsUiState,
    thumbnailLoader: VideoThumbnailLoader?,
    onEvent: (PlaylistsUiEvent) -> Unit,
    onPlayPlaylistAndOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePlaylist = uiState.selectedPlaylist
    val strings = ZyroTheme.strings

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZyroTheme.colors.background),
    ) {
        ZyroTopBar(
            title = activePlaylist?.name ?: strings.playlistsTitle,
            subtitle = if (activePlaylist != null) {
                "${activePlaylist.items.size} ${strings.videosLabel}"
            } else {
                strings.playlistsSubtitle
            },
            leadingContent = if (activePlaylist != null) {
                {
                    IconButton(onClick = { onEvent(PlaylistsUiEvent.OnClosePlaylist) }) {
                        Icon(
                            imageVector = ZyroIcons.ArrowBack,
                            contentDescription = "Back to playlists",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                        )
                    }
                }
            } else {
                null
            },
            actions = {
                if (activePlaylist != null && activePlaylist.items.isNotEmpty()) {
                    ZyroPrimaryButton(
                        onClick = { onPlayPlaylistAndOpen(0) },
                        contentPadding = PaddingValues(
                            horizontal = ZyroTheme.spacing.lg,
                            vertical = ZyroTheme.spacing.xs,
                        ),
                    ) {
                        Icon(
                            imageVector = ZyroIcons.Play,
                            contentDescription = null,
                            modifier = Modifier.size(PLAY_BUTTON_ICON_DP.dp),
                        )
                        Spacer(modifier = Modifier.width(ZyroTheme.spacing.xs))
                        Text(strings.playAll, style = ZyroTheme.typography.label)
                    }
                } else if (activePlaylist == null) {
                    IconButton(onClick = { onEvent(PlaylistsUiEvent.OnShowCreateDialog) }) {
                        Icon(
                            imageVector = ZyroIcons.Plus,
                            contentDescription = "Create playlist",
                            tint = ZyroTheme.colors.textPrimary,
                            modifier = Modifier.size(ZyroTheme.dimens.iconMd),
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
            title = strings.newPlaylist,
            initialName = "",
            confirmLabel = strings.create,
            onConfirm = { name -> onEvent(PlaylistsUiEvent.OnCreatePlaylist(name)) },
            onDismiss = { onEvent(PlaylistsUiEvent.OnDismissCreateDialog) },
        )
    }

    uiState.renameTarget?.let { target ->
        PlaylistNameDialog(
            title = strings.renamePlaylist,
            initialName = target.name,
            confirmLabel = strings.save,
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
        if (playlists.isEmpty()) {
            item(key = "empty_playlists", contentType = "empty_playlists") {
                val strings = ZyroTheme.strings
                ZyroEmptyState(
                    icon = ZyroIcons.Playlist,
                    title = strings.noPlaylistsTitle,
                    description = strings.noPlaylistsDesc,
                    actionLabel = strings.createPlaylist,
                    onActionClick = { onEvent(PlaylistsUiEvent.OnShowCreateDialog) },
                )
            }
        } else {
            itemsIndexed(
                items = playlists,
                key = { _, playlist -> playlist.id },
                contentType = { _, _ -> "playlist_row" },
            ) { index, playlist ->
                Column {
                    ZyroListRow(
                        title = playlist.name,
                        subtitle = "${playlist.itemCount} $videosLabel",
                        leadingContent = {
                            ZyroIconBadge(
                                icon = ZyroIcons.Playlist,
                                size = PLAYLIST_BADGE_SIZE_DP.dp,
                                containerColor = ZyroTheme.colors.accentContainer,
                                iconTint = ZyroTheme.colors.accent,
                            )
                        },
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        onEvent(PlaylistsUiEvent.OnShowRenameDialog(playlist))
                                    },
                                    modifier = Modifier.size(COMPACT_ACTION_BUTTON_DP.dp),
                                ) {
                                    Icon(
                                        imageVector = ZyroIcons.Edit,
                                        contentDescription = "Rename playlist",
                                        tint = ZyroTheme.colors.textSecondary,
                                        modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onEvent(PlaylistsUiEvent.OnDeletePlaylist(playlist.id))
                                    },
                                    modifier = Modifier.size(COMPACT_ACTION_BUTTON_DP.dp),
                                ) {
                                    Icon(
                                        imageVector = ZyroIcons.Trash,
                                        contentDescription = "Delete playlist",
                                        tint = ZyroTheme.colors.textSecondary,
                                        modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                                    )
                                }
                                Icon(
                                    imageVector = ZyroIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = ZyroTheme.colors.textTertiary,
                                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                                )
                            }
                        },
                        onClick = { onEvent(PlaylistsUiEvent.OnOpenPlaylist(playlist.id)) },
                    )
                    if (index < playlists.lastIndex) {
                        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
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
            .widthIn(max = ZyroTheme.dimens.maxContentWidth)
            .fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = ZyroTheme.spacing.lg,
            vertical = ZyroTheme.spacing.md,
        ),
    ) {
        if (detail.items.isEmpty()) {
            item(key = "empty_detail", contentType = "empty_detail") {
                val strings = ZyroTheme.strings
                ZyroEmptyState(
                    icon = ZyroIcons.Playlist,
                    title = strings.playlistEmpty,
                    description = strings.playlistEmptyDesc,
                )
            }
        } else {
            itemsIndexed(
                items = detail.items,
                key = { _, item -> item.id },
                contentType = { _, _ -> "playlist_video_row" },
            ) { index, video ->
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ZyroTheme.shapes.lg)
                            .clickable { onPlayAt(index) }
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (index > 0) {
                                IconButton(
                                    onClick = {
                                        onEvent(PlaylistsUiEvent.OnMoveItem(index, index - 1))
                                    },
                                ) {
                                    Icon(
                                        imageVector = ZyroIcons.ArrowUp,
                                        contentDescription = "Move up",
                                        tint = ZyroTheme.colors.textSecondary,
                                        modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                                    )
                                }
                            }
                            if (index < detail.items.lastIndex) {
                                IconButton(
                                    onClick = {
                                        onEvent(PlaylistsUiEvent.OnMoveItem(index, index + 1))
                                    },
                                ) {
                                    Icon(
                                        imageVector = ZyroIcons.ArrowDown,
                                        contentDescription = "Move down",
                                        tint = ZyroTheme.colors.textSecondary,
                                        modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onEvent(PlaylistsUiEvent.OnRemoveItem(video.id)) },
                            ) {
                                Icon(
                                    imageVector = ZyroIcons.Close,
                                    contentDescription = "Remove from playlist",
                                    tint = ZyroTheme.colors.textSecondary,
                                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                                )
                            }
                        }
                    }
                    if (index < detail.items.lastIndex) {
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
        containerColor = ZyroTheme.colors.surfaceElevated,
        shape = ZyroTheme.shapes.xl,
        title = {
            Text(
                text = title,
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
            )
        },
        text = {
            ZyroTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = "Playlist name",
                onImeAction = {
                    if (text.isNotBlank()) {
                        onConfirm(text.trim())
                    }
                },
            )
        },
        confirmButton = {
            ZyroPrimaryButton(
                onClick = {
                    if (text.isNotBlank()) {
                        onConfirm(text.trim())
                    }
                },
                enabled = text.isNotBlank(),
            ) {
                Text(confirmLabel, style = ZyroTheme.typography.label)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = ZyroTheme.strings.cancel,
                    style = ZyroTheme.typography.label,
                    color = ZyroTheme.colors.textSecondary,
                )
            }
        },
    )
}
