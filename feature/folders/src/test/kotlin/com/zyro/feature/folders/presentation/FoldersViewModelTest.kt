package com.zyro.feature.folders.presentation

import android.graphics.Bitmap
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.testing.MainDispatcherRule
import com.zyro.domain.media.AddSafFolderUseCase
import com.zyro.domain.media.LibraryScanResult
import com.zyro.domain.media.MediaLibraryRepository
import com.zyro.domain.media.MediaSourceType
import com.zyro.domain.media.ObserveFoldersUseCase
import com.zyro.domain.media.ObserveLibraryVideosUseCase
import com.zyro.domain.media.RemoveSafFolderUseCase
import com.zyro.domain.media.ScanMediaLibraryUseCase
import com.zyro.domain.media.VideoFolder
import com.zyro.domain.media.VideoMedia
import com.zyro.playback.api.PlaybackController
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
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
class FoldersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun selectingFolderFiltersVideosAndPlaysFolderQueue() = runTest {
        val folder = VideoFolder("ms_1", "Movies", null, MediaSourceType.MEDIASTORE, 1, 10_000L, 10L)
        val video = VideoMedia(
            id = "v1",
            uri = "content://v1",
            title = "Movie",
            displayName = "Movie.mp4",
            folderId = "ms_1",
            folderName = "Movies",
            durationMs = 10_000L,
            sizeBytes = 100L,
            width = 1920,
            height = 1080,
            mimeType = "video/mp4",
            dateAddedEpochSec = 10L,
            dateModifiedEpochSec = 10L,
            sourceType = MediaSourceType.MEDIASTORE,
        )
        val repo = mockk<MediaLibraryRepository>(relaxed = true) {
            every { observeFolders() } returns MutableStateFlow(listOf(folder))
            every { observeLibraryVideos() } returns MutableStateFlow(listOf(video))
            coEvery { addSafFolder(any()) } returns LibraryScanResult(true, 0, 1)
        }
        val playbackController: PlaybackController = mockk(relaxed = true)
        val loader = object : VideoThumbnailLoader {
            override suspend fun loadThumbnail(uri: String, modifiedEpochSec: Long): Bitmap? = null
            override fun clearCaches() = Unit
        }

        val viewModel = FoldersViewModel(
            observeFolders = ObserveFoldersUseCase(repo),
            observeLibraryVideos = ObserveLibraryVideosUseCase(repo),
            addSafFolder = AddSafFolderUseCase(repo),
            removeSafFolder = RemoveSafFolderUseCase(repo),
            scanMediaLibrary = ScanMediaLibraryUseCase(repo),
            playbackController = playbackController,
            thumbnailLoader = loader,
        )

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onEvent(FoldersUiEvent.OnSelectFolder(folder))
        assertEquals("Movies", viewModel.uiState.value.selectedFolder?.name)
        assertEquals(1, viewModel.uiState.value.folderVideos.size)

        viewModel.onEvent(FoldersUiEvent.OnPlayVideo(video))
        verify(exactly = 1) { playbackController.setQueue(any(), 0, 0L, true) }

        viewModel.onEvent(FoldersUiEvent.OnSafTreeGranted("content://tree/abc"))
        coVerify(exactly = 1) { repo.addSafFolder("content://tree/abc") }

        collectJob.cancel()
    }
}
