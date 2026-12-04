package com.zyro.feature.home.presentation

import android.graphics.Bitmap
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.testing.MainDispatcherRule
import com.zyro.domain.media.AddMediaToPlaylistUseCase
import com.zyro.domain.media.ClearHistoryUseCase
import com.zyro.domain.media.CreatePlaylistUseCase
import com.zyro.domain.media.HideMediaUseCase
import com.zyro.domain.media.LibraryScanResult
import com.zyro.domain.media.LibraryViewMode
import com.zyro.domain.media.MediaFilter
import com.zyro.domain.media.MediaLibraryRepository
import com.zyro.domain.media.MediaSourceType
import com.zyro.domain.media.ObserveContinueWatchingUseCase
import com.zyro.domain.media.ObserveLibraryVideosUseCase
import com.zyro.domain.media.ObservePlaylistsUseCase
import com.zyro.domain.media.ObserveRecentHistoryUseCase
import com.zyro.domain.media.PlaylistDetail
import com.zyro.domain.media.PlaylistRepository
import com.zyro.domain.media.PlaylistSummary
import com.zyro.domain.media.ScanMediaLibraryUseCase
import com.zyro.domain.media.ToggleFavoriteUseCase
import com.zyro.domain.media.VideoFolder
import com.zyro.domain.media.VideoMedia
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.api.PlaybackMediaItem
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val playbackController: PlaybackController = mockk(relaxed = true)

    @Test
    fun searchFilterViewModeAndPickerUpdateHomeState() = runTest {
        val sample = VideoMedia(
            id = "content://1",
            uri = "content://1",
            title = "Holiday",
            displayName = "Holiday.mp4",
            folderId = "ms_1",
            folderName = "Camera",
            durationMs = 15_000L,
            sizeBytes = 1_024L,
            width = 1920,
            height = 1080,
            mimeType = "video/mp4",
            dateAddedEpochSec = 10L,
            dateModifiedEpochSec = 10L,
            sourceType = MediaSourceType.MEDIASTORE,
            isFavorite = true,
        )
        val mediaRepo = FakeMediaLibraryRepository(listOf(sample))
        val playlistRepo = mockk<PlaylistRepository>(relaxed = true) {
            coEvery { observePlaylists() } returns MutableStateFlow(emptyList<PlaylistSummary>())
            coEvery { observePlaylistDetail(any()) } returns MutableStateFlow<PlaylistDetail?>(null)
        }
        val hiddenRepo = mockk<com.zyro.domain.media.HiddenMediaRepository>(relaxed = true)
        val loader = object : VideoThumbnailLoader {
            override suspend fun loadThumbnail(uri: String, modifiedEpochSec: Long): Bitmap? = null
            override fun clearCaches() = Unit
        }

        val viewModel = HomeViewModel(
            observeLibraryVideos = ObserveLibraryVideosUseCase(mediaRepo),
            observeContinueWatching = ObserveContinueWatchingUseCase(mediaRepo),
            observeRecentHistory = ObserveRecentHistoryUseCase(mediaRepo),
            observePlaylists = ObservePlaylistsUseCase(playlistRepo),
            scanMediaLibrary = ScanMediaLibraryUseCase(mediaRepo),
            toggleFavorite = ToggleFavoriteUseCase(mediaRepo),
            clearHistory = ClearHistoryUseCase(mediaRepo),
            createPlaylist = CreatePlaylistUseCase(playlistRepo),
            addMediaToPlaylist = AddMediaToPlaylistUseCase(playlistRepo),
            hideMedia = HideMediaUseCase(hiddenRepo),
            playbackController = playbackController,
            thumbnailLoader = loader,
        )

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onEvent(HomeUiEvent.OnToggleSearch)
        assertTrue(viewModel.uiState.value.isSearchVisible)

        viewModel.onEvent(HomeUiEvent.OnSearchQueryChanged("nomatch"))
        assertTrue(viewModel.uiState.value.videos.isEmpty())

        viewModel.onEvent(HomeUiEvent.OnSearchQueryChanged("hol"))
        assertEquals(1, viewModel.uiState.value.videos.size)

        viewModel.onEvent(HomeUiEvent.OnFilterSelected(MediaFilter.FAVORITES))
        assertEquals(1, viewModel.uiState.value.videos.size)

        viewModel.onEvent(HomeUiEvent.OnToggleViewMode)
        assertEquals(LibraryViewMode.GRID, viewModel.uiState.value.viewMode)

        viewModel.onEvent(HomeUiEvent.OnToggleSearch)
        assertFalse(viewModel.uiState.value.isSearchVisible)

        val picked = listOf(PlaybackMediaItem("1", "content://video/1", "Clip.mp4"))
        viewModel.onEvent(HomeUiEvent.OnVideosPicked(picked))
        verify(exactly = 1) {
            playbackController.setQueue(items = picked, startIndex = 0, startPositionMs = 0L, autoPlay = true)
        }

        viewModel.onEvent(HomeUiEvent.OnToggleSelection("content://1"))
        viewModel.onEvent(HomeUiEvent.OnHideSelected)
        coVerify(exactly = 1) { hiddenRepo.hideMedia(listOf("content://1")) }

        collectJob.cancel()
    }

    private class FakeMediaLibraryRepository(initial: List<VideoMedia>) : MediaLibraryRepository {
        private val videos = MutableStateFlow(initial)
        override fun observeLibraryVideos(): Flow<List<VideoMedia>> = videos
        override fun observeContinueWatching(): Flow<List<VideoMedia>> = MutableStateFlow(emptyList())
        override fun observeFolders(): Flow<List<VideoFolder>> = MutableStateFlow(emptyList())
        override fun observeRecentHistory(): Flow<List<VideoMedia>> = MutableStateFlow(emptyList())
        override suspend fun scanLibrary(): LibraryScanResult = LibraryScanResult(true, 1, 1)
        override suspend fun addSafFolder(treeUri: String): LibraryScanResult = LibraryScanResult(true, 0, 1)
        override suspend fun removeSafFolder(folderId: String) = Unit
        override suspend fun toggleFavorite(mediaId: String): Boolean = true
        override suspend fun clearHistory() = Unit
    }
}
