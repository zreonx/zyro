package com.zyro.feature.playlists.presentation

import androidx.compose.runtime.Immutable
import com.zyro.domain.media.PlaylistDetail
import com.zyro.domain.media.PlaylistSummary

@Immutable
data class PlaylistsUiState(
    val playlists: List<PlaylistSummary> = emptyList(),
    val selectedPlaylist: PlaylistDetail? = null,
    val isCreateDialogVisible: Boolean = false,
    val renameTarget: PlaylistSummary? = null,
)
