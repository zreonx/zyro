package com.zyro.feature.home.presentation

import com.zyro.domain.media.MediaFilter
import com.zyro.domain.media.SortOrder
import com.zyro.domain.media.VideoMedia
import com.zyro.domain.media.VideoSortField
import com.zyro.playback.api.PlaybackMediaItem

/**
 * User actions emitted from the Home screen.
 */
sealed interface HomeUiEvent {
    data object OnToggleSearch : HomeUiEvent
    data class OnSearchQueryChanged(val query: String) : HomeUiEvent
    data class OnFilterSelected(val filter: MediaFilter) : HomeUiEvent
    data class OnSortSelected(val field: VideoSortField, val order: SortOrder) : HomeUiEvent
    data object OnToggleViewMode : HomeUiEvent
    data object OnRescanLibrary : HomeUiEvent
    data class OnPermissionResult(val granted: Boolean) : HomeUiEvent
    data object OnMarkInitialPermissionPrompted : HomeUiEvent
    data class OnVideosPicked(val items: List<PlaybackMediaItem>) : HomeUiEvent
    data class OnPlayVideo(val video: VideoMedia, val queueSource: List<VideoMedia>) : HomeUiEvent
    data class OnToggleFavorite(val mediaId: String) : HomeUiEvent
    data class OnToggleSelection(val mediaId: String) : HomeUiEvent
    data object OnClearSelection : HomeUiEvent
    data object OnPlaySelectedQueue : HomeUiEvent
    data object OnHideSelected : HomeUiEvent
    data object OnOpenAddSelectedToPlaylist : HomeUiEvent
    data class OnOpenDetails(val video: VideoMedia) : HomeUiEvent
    data class OnHideSingle(val mediaId: String) : HomeUiEvent
    data class OnOpenAddSingleToPlaylist(val mediaId: String) : HomeUiEvent
    data class OnAddTargetsToPlaylist(val playlistId: Long) : HomeUiEvent
    data class OnCreatePlaylistAndAddTargets(val name: String) : HomeUiEvent
    data class OnOpenSheet(val sheet: HomeSheet) : HomeUiEvent
    data object OnDismissSheet : HomeUiEvent
    data object OnClearHistory : HomeUiEvent
}
