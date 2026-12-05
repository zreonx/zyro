package com.zyro.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.domain.media.AddMediaToPlaylistUseCase
import com.zyro.domain.media.ClearHistoryUseCase
import com.zyro.domain.media.CreatePlaylistUseCase
import com.zyro.domain.media.HideMediaUseCase
import com.zyro.domain.media.LibraryViewMode
import com.zyro.domain.media.MediaFilter
import com.zyro.domain.media.MediaSortFilterEngine
import com.zyro.domain.media.ObserveContinueWatchingUseCase
import com.zyro.domain.media.ObserveLibraryVideosUseCase
import com.zyro.domain.media.ObservePlaylistsUseCase
import com.zyro.domain.media.ObserveRecentHistoryUseCase
import com.zyro.domain.media.ScanMediaLibraryUseCase
import com.zyro.domain.media.SortOrder
import com.zyro.domain.media.ToggleFavoriteUseCase
import com.zyro.domain.media.VideoMedia
import com.zyro.domain.media.VideoSortField
import com.zyro.domain.settings.ObserveAppSettingsUseCase
import com.zyro.domain.settings.UpdateGeneralPreferencesUseCase
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.api.PlaybackMediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
@Suppress("LongParameterList", "TooManyFunctions")
class HomeViewModel @Inject constructor(
    observeLibraryVideos: ObserveLibraryVideosUseCase,
    observeContinueWatching: ObserveContinueWatchingUseCase,
    observeRecentHistory: ObserveRecentHistoryUseCase,
    observePlaylists: ObservePlaylistsUseCase,
    observeAppSettings: ObserveAppSettingsUseCase,
    private val updateGeneralPreferences: UpdateGeneralPreferencesUseCase,
    private val scanMediaLibrary: ScanMediaLibraryUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val clearHistory: ClearHistoryUseCase,
    private val createPlaylist: CreatePlaylistUseCase,
    private val addMediaToPlaylist: AddMediaToPlaylistUseCase,
    private val hideMedia: HideMediaUseCase,
    private val playbackController: PlaybackController,
    val thumbnailLoader: VideoThumbnailLoader,
) : ViewModel() {

    private val localState = MutableStateFlow(HomeLocalState())

    private val libraryDataFlow = combine(
        observeLibraryVideos(),
        observeContinueWatching(),
        observeRecentHistory(),
        observePlaylists(),
    ) { allVideos, continueWatching, history, playlists ->
        LibrarySnapshot(allVideos, continueWatching, history, playlists)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        libraryDataFlow,
        observeAppSettings().map { it.general }.distinctUntilChanged(),
        localState,
    ) { snapshot, generalPrefs, local ->
        val filteredSorted = MediaSortFilterEngine.apply(
            videos = snapshot.allVideos,
            searchQuery = local.searchQuery,
            filter = local.selectedFilter,
            sortField = local.sortField,
            sortOrder = local.sortOrder,
        )
        HomeUiState(
            videos = filteredSorted,
            continueWatching = snapshot.continueWatching,
            recentHistory = snapshot.history,
            playlists = snapshot.playlists,
            searchQuery = local.searchQuery,
            isSearchVisible = local.isSearchVisible,
            selectedFilter = local.selectedFilter,
            sortField = local.sortField,
            sortOrder = local.sortOrder,
            viewMode = local.viewMode,
            isScanning = local.isScanning,
            hasStoragePermission = local.hasStoragePermission,
            showHistory = generalPrefs.showHistory,
            hasPromptedInitialPermission = generalPrefs.hasPromptedInitialPermission,
            isSettingsLoaded = true,
            selectedIds = local.selectedIds,
            detailsTarget = local.detailsTarget,
            playlistTargetIds = local.playlistTargetIds,
            activeSheet = local.activeSheet,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HomeUiState(),
    )

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.OnToggleSearch -> toggleSearch()
            is HomeUiEvent.OnSearchQueryChanged -> localState.update { it.copy(searchQuery = event.query) }
            is HomeUiEvent.OnFilterSelected -> localState.update { it.copy(selectedFilter = event.filter) }
            is HomeUiEvent.OnSortSelected -> localState.update {
                it.copy(
                    sortField = event.field,
                    sortOrder = event.order,
                    activeSheet = HomeSheet.NONE,
                )
            }
            HomeUiEvent.OnToggleViewMode -> toggleViewMode()
            HomeUiEvent.OnRescanLibrary -> triggerScan()
            is HomeUiEvent.OnPermissionResult -> handlePermissionResult(event.granted)
            HomeUiEvent.OnMarkInitialPermissionPrompted -> viewModelScope.launch {
                updateGeneralPreferences { it.copy(hasPromptedInitialPermission = true) }
            }
            is HomeUiEvent.OnVideosPicked -> handleVideosPicked(event.items)
            is HomeUiEvent.OnPlayVideo -> playVideoInQueue(event.video, event.queueSource)
            else -> handleSecondaryEvent(event)
        }
    }

    private fun handleSecondaryEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.OnToggleFavorite -> viewModelScope.launch { toggleFavorite(event.mediaId) }
            is HomeUiEvent.OnToggleSelection -> toggleSelection(event.mediaId)
            HomeUiEvent.OnClearSelection -> localState.update { it.copy(selectedIds = emptySet()) }
            HomeUiEvent.OnPlaySelectedQueue -> playSelectedQueue()
            HomeUiEvent.OnHideSelected -> hideSelected()
            HomeUiEvent.OnOpenAddSelectedToPlaylist -> openPlaylistPicker(localState.value.selectedIds.toList())
            else -> handleSheetAndItemEvent(event)
        }
    }

    private fun handleSheetAndItemEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.OnOpenDetails -> localState.update {
                it.copy(detailsTarget = event.video, activeSheet = HomeSheet.DETAILS)
            }
            is HomeUiEvent.OnHideSingle -> hideSingle(event.mediaId)
            is HomeUiEvent.OnOpenAddSingleToPlaylist -> openPlaylistPicker(listOf(event.mediaId))
            is HomeUiEvent.OnAddTargetsToPlaylist -> addTargetsToPlaylist(event.playlistId)
            is HomeUiEvent.OnCreatePlaylistAndAddTargets -> createAndAddTargets(event.name)
            is HomeUiEvent.OnOpenSheet -> localState.update { it.copy(activeSheet = event.sheet) }
            HomeUiEvent.OnDismissSheet -> localState.update {
                it.copy(activeSheet = HomeSheet.NONE, detailsTarget = null)
            }
            HomeUiEvent.OnClearHistory -> viewModelScope.launch { clearHistory() }
            else -> Unit
        }
    }

    private fun toggleSearch() {
        localState.update { state ->
            val nextVisible = !state.isSearchVisible
            state.copy(
                isSearchVisible = nextVisible,
                searchQuery = if (nextVisible) state.searchQuery else "",
            )
        }
    }

    private fun toggleViewMode() {
        localState.update { state ->
            val next = if (state.viewMode == LibraryViewMode.LIST) {
                LibraryViewMode.GRID
            } else {
                LibraryViewMode.LIST
            }
            state.copy(viewMode = next)
        }
    }

    private fun handlePermissionResult(granted: Boolean) {
        localState.update { it.copy(hasStoragePermission = granted) }
        triggerScan()
    }

    private fun triggerScan() {
        if (localState.value.isScanning) return
        viewModelScope.launch {
            localState.update { it.copy(isScanning = true) }
            runCatching { scanMediaLibrary() }
                .onSuccess { result ->
                    localState.update {
                        it.copy(
                            isScanning = false,
                            hasStoragePermission = result.mediaStorePermissionGranted,
                        )
                    }
                }
                .onFailure {
                    localState.update { it.copy(isScanning = false) }
                }
        }
    }

    private fun handleVideosPicked(items: List<PlaybackMediaItem>) {
        if (items.isNotEmpty()) {
            playbackController.setQueue(
                items = items,
                startIndex = 0,
                autoPlay = true,
            )
        }
    }

    private fun playVideoInQueue(video: VideoMedia, queueSource: List<VideoMedia>) {
        val list = queueSource.ifEmpty { listOf(video) }
        val startIndex = list.indexOfFirst { it.id == video.id }.coerceAtLeast(0)
        playbackController.setQueue(
            items = list.map { it.toPlaybackMediaItem() },
            startIndex = startIndex,
            startPositionMs = if (video.completed) 0L else video.progressPositionMs,
            autoPlay = true,
        )
    }

    private fun toggleSelection(mediaId: String) {
        localState.update { state ->
            val updated = state.selectedIds.toMutableSet()
            if (!updated.add(mediaId)) {
                updated.remove(mediaId)
            }
            state.copy(selectedIds = updated)
        }
    }

    private fun playSelectedQueue() {
        val selected = uiState.value.videos.filter { it.id in localState.value.selectedIds }
        if (selected.isEmpty()) return
        playbackController.setQueue(
            items = selected.map { it.toPlaybackMediaItem() },
            startIndex = 0,
            autoPlay = true,
        )
        localState.update { it.copy(selectedIds = emptySet()) }
    }

    private fun hideSelected() {
        val ids = localState.value.selectedIds.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            hideMedia(ids)
            localState.update { it.copy(selectedIds = emptySet()) }
        }
    }

    private fun hideSingle(mediaId: String) {
        viewModelScope.launch {
            hideMedia(listOf(mediaId))
            localState.update { it.copy(activeSheet = HomeSheet.NONE, detailsTarget = null) }
        }
    }

    private fun openPlaylistPicker(ids: List<String>) {
        if (ids.isEmpty()) return
        localState.update {
            it.copy(
                playlistTargetIds = ids,
                activeSheet = HomeSheet.ADD_TO_PLAYLIST,
            )
        }
    }

    private fun addTargetsToPlaylist(playlistId: Long) {
        val ids = localState.value.playlistTargetIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            addMediaToPlaylist(playlistId, ids)
            localState.update {
                it.copy(
                    playlistTargetIds = emptyList(),
                    selectedIds = emptySet(),
                    activeSheet = HomeSheet.NONE,
                )
            }
        }
    }

    private fun createAndAddTargets(name: String) {
        val ids = localState.value.playlistTargetIds
        viewModelScope.launch {
            val newId = createPlaylist(name)
            if (ids.isNotEmpty()) {
                addMediaToPlaylist(newId, ids)
            }
            localState.update {
                it.copy(
                    playlistTargetIds = emptyList(),
                    selectedIds = emptySet(),
                    activeSheet = HomeSheet.NONE,
                )
            }
        }
    }

    private fun VideoMedia.toPlaybackMediaItem(): PlaybackMediaItem = PlaybackMediaItem(
        id = id,
        uri = uri,
        title = title,
        mimeType = mimeType,
        durationMs = durationMs,
    )

    private data class LibrarySnapshot(
        val allVideos: List<VideoMedia>,
        val continueWatching: List<VideoMedia>,
        val history: List<VideoMedia>,
        val playlists: List<com.zyro.domain.media.PlaylistSummary>,
    )

    private data class HomeLocalState(
        val searchQuery: String = "",
        val isSearchVisible: Boolean = false,
        val selectedFilter: MediaFilter = MediaFilter.ALL,
        val sortField: VideoSortField = VideoSortField.DATE_ADDED,
        val sortOrder: SortOrder = SortOrder.DESCENDING,
        val viewMode: LibraryViewMode = LibraryViewMode.LIST,
        val isScanning: Boolean = false,
        val hasStoragePermission: Boolean = false,
        val selectedIds: Set<String> = emptySet(),
        val detailsTarget: VideoMedia? = null,
        val playlistTargetIds: List<String> = emptyList(),
        val activeSheet: HomeSheet = HomeSheet.NONE,
    )
}
