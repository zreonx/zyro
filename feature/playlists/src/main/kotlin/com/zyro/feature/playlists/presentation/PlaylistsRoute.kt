package com.zyro.feature.playlists.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PlaylistsRoute(
    onOpenPlayer: () -> Unit,
    viewModel: PlaylistsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PlaylistsScreen(
        uiState = uiState,
        thumbnailLoader = viewModel.thumbnailLoader,
        onEvent = viewModel::onEvent,
        onPlayPlaylistAndOpen = { startIndex ->
            viewModel.onEvent(PlaylistsUiEvent.OnPlayPlaylist(startIndex))
            onOpenPlayer()
        },
    )
}
