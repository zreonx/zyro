package com.zyro.feature.playlists.presentation

import android.graphics.Bitmap
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.testing.MainDispatcherRule
import com.zyro.domain.media.CreatePlaylistUseCase
import com.zyro.domain.media.DeletePlaylistUseCase
import com.zyro.domain.media.MovePlaylistItemUseCase
import com.zyro.domain.media.ObservePlaylistDetailUseCase
import com.zyro.domain.media.ObservePlaylistsUseCase
import com.zyro.domain.media.PlaylistDetail
import com.zyro.domain.media.PlaylistRepository
import com.zyro.domain.media.PlaylistSummary
import com.zyro.domain.media.RemoveMediaFromPlaylistUseCase
import com.zyro.domain.media.RenamePlaylistUseCase
import com.zyro.playback.api.PlaybackController
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlaylistsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun playlistCrudEventsDelegateToRepository() = runTest {
        val summary = PlaylistSummary(1L, "Watch Later", 0, 1L, 1L)
        val repo = mockk<PlaylistRepository>(relaxed = true) {
            every { observePlaylists() } returns MutableStateFlow(listOf(summary))
            every { observePlaylistDetail(1L) } returns MutableStateFlow(PlaylistDetail(1L, "Watch Later", emptyList()))
            coEvery { createPlaylist(any()) } returns 2L
        }
        val playbackController: PlaybackController = mockk(relaxed = true)
        val loader = object : VideoThumbnailLoader {
            override suspend fun loadThumbnail(uri: String, modifiedEpochSec: Long): Bitmap? = null
            override fun clearCaches() = Unit
        }

        val viewModel = PlaylistsViewModel(
            observePlaylists = ObservePlaylistsUseCase(repo),
            observePlaylistDetail = ObservePlaylistDetailUseCase(repo),
            createPlaylist = CreatePlaylistUseCase(repo),
            renamePlaylist = RenamePlaylistUseCase(repo),
            deletePlaylist = DeletePlaylistUseCase(repo),
            removeMediaFromPlaylist = RemoveMediaFromPlaylistUseCase(repo),
            movePlaylistItem = MovePlaylistItemUseCase(repo),
            playbackController = playbackController,
            thumbnailLoader = loader,
        )

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(1, viewModel.uiState.value.playlists.size)

        viewModel.onEvent(PlaylistsUiEvent.OnCreatePlaylist("Favorites"))
        viewModel.onEvent(PlaylistsUiEvent.OnRenamePlaylist(1L, "Renamed"))
        viewModel.onEvent(PlaylistsUiEvent.OnDeletePlaylist(1L))

        coVerify(exactly = 1) {
            repo.createPlaylist("Favorites")
            repo.renamePlaylist(1L, "Renamed")
            repo.deletePlaylist(1L)
        }

        collectJob.cancel()
    }
}
