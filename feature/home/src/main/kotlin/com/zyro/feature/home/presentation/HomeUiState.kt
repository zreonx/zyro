package com.zyro.feature.home.presentation

import androidx.compose.runtime.Immutable
import com.zyro.domain.media.LibraryViewMode
import com.zyro.domain.media.MediaFilter
import com.zyro.domain.media.PlaylistSummary
import com.zyro.domain.media.SortOrder
import com.zyro.domain.media.VideoMedia
import com.zyro.domain.media.VideoSortField

enum class HomeSheet {
    NONE,
    SORT,
    HISTORY,
    DETAILS,
    ADD_TO_PLAYLIST,
}

/**
 * Immutable UI state for the Home media library screen.
 */
@Immutable
data class HomeUiState(
    val videos: List<VideoMedia> = emptyList(),
    val continueWatching: List<VideoMedia> = emptyList(),
    val recentHistory: List<VideoMedia> = emptyList(),
    val playlists: List<PlaylistSummary> = emptyList(),
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val selectedFilter: MediaFilter = MediaFilter.ALL,
    val sortField: VideoSortField = VideoSortField.DATE_ADDED,
    val sortOrder: SortOrder = SortOrder.DESCENDING,
    val viewMode: LibraryViewMode = LibraryViewMode.LIST,
    val isScanning: Boolean = false,
    val hasStoragePermission: Boolean = false,
    val showHistory: Boolean = true,
    val hasPromptedInitialPermission: Boolean = false,
    val isSettingsLoaded: Boolean = false,
    val selectedIds: Set<String> = emptySet(),
    val detailsTarget: VideoMedia? = null,
    val playlistTargetIds: List<String> = emptyList(),
    val activeSheet: HomeSheet = HomeSheet.NONE,
) {
    val isSelectionMode: Boolean
        get() = selectedIds.isNotEmpty()
}
