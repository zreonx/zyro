package com.zyro.feature.playlists.presentation

import com.zyro.domain.media.PlaylistSummary

sealed interface PlaylistsUiEvent {
    data class OnOpenPlaylist(val playlistId: Long) : PlaylistsUiEvent
    data object OnClosePlaylist : PlaylistsUiEvent
    data object OnShowCreateDialog : PlaylistsUiEvent
    data object OnDismissCreateDialog : PlaylistsUiEvent
    data class OnCreatePlaylist(val name: String) : PlaylistsUiEvent
    data class OnShowRenameDialog(val playlist: PlaylistSummary) : PlaylistsUiEvent
    data object OnDismissRenameDialog : PlaylistsUiEvent
    data class OnRenamePlaylist(val playlistId: Long, val name: String) : PlaylistsUiEvent
    data class OnDeletePlaylist(val playlistId: Long) : PlaylistsUiEvent
    data class OnPlayPlaylist(val startIndex: Int) : PlaylistsUiEvent
    data class OnRemoveItem(val mediaId: String) : PlaylistsUiEvent
    data class OnMoveItem(val fromIndex: Int, val toIndex: Int) : PlaylistsUiEvent
}
