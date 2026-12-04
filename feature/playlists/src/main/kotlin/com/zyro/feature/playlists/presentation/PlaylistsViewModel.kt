package com.zyro.feature.playlists.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.domain.media.CreatePlaylistUseCase
import com.zyro.domain.media.DeletePlaylistUseCase
import com.zyro.domain.media.MovePlaylistItemUseCase
import com.zyro.domain.media.ObservePlaylistDetailUseCase
import com.zyro.domain.media.ObservePlaylistsUseCase
import com.zyro.domain.media.RemoveMediaFromPlaylistUseCase
import com.zyro.domain.media.RenamePlaylistUseCase
import com.zyro.domain.media.PlaylistSummary
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.api.PlaybackMediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("LongParameterList")
class PlaylistsViewModel @Inject constructor(
    observePlaylists: ObservePlaylistsUseCase,
    private val observePlaylistDetail: ObservePlaylistDetailUseCase,
    private val createPlaylist: CreatePlaylistUseCase,
    private val renamePlaylist: RenamePlaylistUseCase,
    private val deletePlaylist: DeletePlaylistUseCase,
    private val removeMediaFromPlaylist: RemoveMediaFromPlaylistUseCase,
    private val movePlaylistItem: MovePlaylistItemUseCase,
    private val playbackController: PlaybackController,
    val thumbnailLoader: VideoThumbnailLoader,
) : ViewModel() {

    private val selectedPlaylistId = MutableStateFlow<Long?>(null)
    private val isCreateVisible = MutableStateFlow(false)
    private val renameTarget = MutableStateFlow<PlaylistSummary?>(null)

    private val selectedDetailFlow = selectedPlaylistId.flatMapLatest { id ->
        if (id == null) flowOf(null) else observePlaylistDetail(id)
    }

    val uiState: StateFlow<PlaylistsUiState> = combine(
        observePlaylists(),
        selectedDetailFlow,
        isCreateVisible,
        renameTarget,
    ) { playlists, detail, createVisible, rename ->
        PlaylistsUiState(
            playlists = playlists,
            selectedPlaylist = detail,
            isCreateDialogVisible = createVisible,
            renameTarget = rename,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PlaylistsUiState(),
    )

    fun onEvent(event: PlaylistsUiEvent) {
        when (event) {
            is PlaylistsUiEvent.OnOpenPlaylist -> selectedPlaylistId.value = event.playlistId
            PlaylistsUiEvent.OnClosePlaylist -> selectedPlaylistId.value = null
            PlaylistsUiEvent.OnShowCreateDialog -> isCreateVisible.value = true
            PlaylistsUiEvent.OnDismissCreateDialog -> isCreateVisible.value = false
            is PlaylistsUiEvent.OnCreatePlaylist -> create(event.name)
            is PlaylistsUiEvent.OnShowRenameDialog -> renameTarget.value = event.playlist
            PlaylistsUiEvent.OnDismissRenameDialog -> renameTarget.value = null
            is PlaylistsUiEvent.OnRenamePlaylist -> rename(event.playlistId, event.name)
            is PlaylistsUiEvent.OnDeletePlaylist -> delete(event.playlistId)
            is PlaylistsUiEvent.OnPlayPlaylist -> playFromIndex(event.startIndex)
            is PlaylistsUiEvent.OnRemoveItem -> removeItem(event.mediaId)
            is PlaylistsUiEvent.OnMoveItem -> moveItem(event.fromIndex, event.toIndex)
        }
    }

    private fun create(name: String) {
        viewModelScope.launch {
            createPlaylist(name)
            isCreateVisible.value = false
        }
    }

    private fun rename(playlistId: Long, name: String) {
        viewModelScope.launch {
            renamePlaylist(playlistId, name)
            renameTarget.value = null
        }
    }

    private fun delete(playlistId: Long) {
        viewModelScope.launch {
            if (selectedPlaylistId.value == playlistId) {
                selectedPlaylistId.value = null
            }
            deletePlaylist(playlistId)
        }
    }

    private fun removeItem(mediaId: String) {
        val playlistId = selectedPlaylistId.value ?: return
        viewModelScope.launch {
            removeMediaFromPlaylist(playlistId, mediaId)
        }
    }

    private fun moveItem(fromIndex: Int, toIndex: Int) {
        val playlistId = selectedPlaylistId.value ?: return
        viewModelScope.launch {
            movePlaylistItem(playlistId, fromIndex, toIndex)
        }
    }

    private fun playFromIndex(startIndex: Int) {
        val items = uiState.value.selectedPlaylist?.items.orEmpty()
        if (items.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, items.lastIndex)
        playbackController.setQueue(
            items = items.map {
                PlaybackMediaItem(
                    id = it.id,
                    uri = it.uri,
                    title = it.title,
                    mimeType = it.mimeType,
                    durationMs = it.durationMs,
                )
            },
            startIndex = safeIndex,
            autoPlay = true,
        )
    }
}
