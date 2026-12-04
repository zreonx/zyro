package com.zyro.feature.folders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.domain.media.AddSafFolderUseCase
import com.zyro.domain.media.ObserveFoldersUseCase
import com.zyro.domain.media.ObserveLibraryVideosUseCase
import com.zyro.domain.media.RemoveSafFolderUseCase
import com.zyro.domain.media.ScanMediaLibraryUseCase
import com.zyro.domain.media.VideoMedia
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.api.PlaybackMediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
class FoldersViewModel @Inject constructor(
    observeFolders: ObserveFoldersUseCase,
    observeLibraryVideos: ObserveLibraryVideosUseCase,
    private val addSafFolder: AddSafFolderUseCase,
    private val removeSafFolder: RemoveSafFolderUseCase,
    private val scanMediaLibrary: ScanMediaLibraryUseCase,
    private val playbackController: PlaybackController,
    val thumbnailLoader: VideoThumbnailLoader,
) : ViewModel() {

    private val selectedFolderId = MutableStateFlow<String?>(null)
    private val isScanning = MutableStateFlow(false)

    val uiState: StateFlow<FoldersUiState> = combine(
        observeFolders(),
        observeLibraryVideos(),
        selectedFolderId,
        isScanning,
    ) { folders, allVideos, activeFolderId, scanning ->
        val activeFolder = folders.firstOrNull { it.id == activeFolderId }
        val videosInFolder = if (activeFolder != null) {
            allVideos.filter { it.folderId == activeFolder.id }
        } else {
            emptyList()
        }
        FoldersUiState(
            folders = folders,
            selectedFolder = activeFolder,
            folderVideos = videosInFolder,
            isScanning = scanning,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FoldersUiState(),
    )

    fun onEvent(event: FoldersUiEvent) {
        when (event) {
            is FoldersUiEvent.OnSelectFolder -> selectedFolderId.value = event.folder.id
            FoldersUiEvent.OnBackToFolders -> selectedFolderId.value = null
            is FoldersUiEvent.OnSafTreeGranted -> addFolderTree(event.treeUri)
            is FoldersUiEvent.OnRemoveSafFolder -> removeFolder(event.folderId)
            FoldersUiEvent.OnRescan -> rescan()
            is FoldersUiEvent.OnPlayVideo -> playInFolderQueue(event.video)
        }
    }

    private fun addFolderTree(treeUri: String) {
        viewModelScope.launch {
            isScanning.value = true
            runCatching { addSafFolder(treeUri) }
            isScanning.value = false
        }
    }

    private fun removeFolder(folderId: String) {
        viewModelScope.launch {
            if (selectedFolderId.value == folderId) {
                selectedFolderId.value = null
            }
            removeSafFolder(folderId)
        }
    }

    private fun rescan() {
        if (isScanning.value) return
        viewModelScope.launch {
            isScanning.value = true
            runCatching { scanMediaLibrary() }
            isScanning.value = false
        }
    }

    private fun playInFolderQueue(video: VideoMedia) {
        val list = uiState.value.folderVideos.ifEmpty { listOf(video) }
        val startIndex = list.indexOfFirst { it.id == video.id }.coerceAtLeast(0)
        playbackController.setQueue(
            items = list.map {
                PlaybackMediaItem(
                    id = it.id,
                    uri = it.uri,
                    title = it.title,
                    mimeType = it.mimeType,
                    durationMs = it.durationMs,
                )
            },
            startIndex = startIndex,
            startPositionMs = if (video.completed) 0L else video.progressPositionMs,
            autoPlay = true,
        )
    }
}
