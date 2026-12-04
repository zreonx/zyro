package com.zyro.data.media

import com.zyro.core.database.dao.FavoriteDao
import com.zyro.core.database.dao.HiddenMediaDao
import com.zyro.core.database.dao.HistoryDao
import com.zyro.core.database.dao.MediaDao
import com.zyro.core.database.dao.PlaybackProgressDao
import com.zyro.core.database.dao.PlaylistDao
import com.zyro.core.database.dao.SubtitlePreferenceDao
import com.zyro.core.database.entity.MediaFolderEntity
import com.zyro.core.database.entity.PlaybackProgressEntity
import com.zyro.core.media.MediaScanSnapshot
import com.zyro.core.media.MediaStoreVideoScanner
import com.zyro.core.media.SafFolderScanner
import com.zyro.core.media.ScannedMediaFolder
import com.zyro.core.media.ScannedMediaItem
import com.zyro.core.media.ScannedSourceType
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MediaRepositoriesImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Test
    fun scanLibraryReplacesMediaStoreSnapshotAndRescansSafFolders() = runTest(testDispatcher) {
        val mediaDao: MediaDao = mockk(relaxed = true)
        val favoriteDao: FavoriteDao = mockk(relaxed = true)
        val historyDao: HistoryDao = mockk(relaxed = true)
        val mediaStoreScanner: MediaStoreVideoScanner = mockk()
        val safScanner: SafFolderScanner = mockk()

        coEvery { mediaStoreScanner.scan() } returns MediaScanSnapshot(
            items = listOf(
                ScannedMediaItem(
                    id = "content://1",
                    uri = "content://1",
                    title = "Clip",
                    displayName = "Clip.mp4",
                    folderId = "ms_1",
                    folderName = "Movies",
                    durationMs = 10_000L,
                    sizeBytes = 500L,
                    width = 1280,
                    height = 720,
                    mimeType = "video/mp4",
                    dateAddedEpochSec = 10L,
                    dateModifiedEpochSec = 10L,
                    sourceType = ScannedSourceType.MEDIASTORE,
                ),
            ),
            folders = listOf(
                ScannedMediaFolder("ms_1", "Movies", null, ScannedSourceType.MEDIASTORE, 1, 10_000L, 10L),
            ),
            permissionGranted = true,
        )
        coEvery { mediaDao.getFoldersBySource(ScannedSourceType.SAF.name) } returns listOf(
            MediaFolderEntity("saf_1", "External", "content://tree/1", ScannedSourceType.SAF.name, 0, 0L, 0L),
        )
        coEvery { safScanner.scanFolders(listOf("content://tree/1")) } returns MediaScanSnapshot(
            items = emptyList(),
            folders = emptyList(),
            permissionGranted = true,
        )

        val repo = MediaLibraryRepositoryImpl(
            mediaDao = mediaDao,
            favoriteDao = favoriteDao,
            historyDao = historyDao,
            mediaStoreScanner = mediaStoreScanner,
            safScanner = safScanner,
            ioDispatcher = testDispatcher,
        )

        val result = repo.scanLibrary()

        assertTrue(result.mediaStorePermissionGranted)
        assertEquals(1, result.totalVideosScanned)
        coVerify(exactly = 1) {
            mediaDao.replaceSourceSnapshot(ScannedSourceType.MEDIASTORE.name, any(), any(), true)
            mediaDao.replaceSourceSnapshot(ScannedSourceType.SAF.name, emptyList(), emptyList(), false)
        }
    }

    @Test
    fun playbackProgressMarksCompletedAtNinetyFivePercent() = runTest(testDispatcher) {
        val progressDao: PlaybackProgressDao = mockk(relaxed = true)
        val historyDao: HistoryDao = mockk(relaxed = true)
        val subtitleDao: SubtitlePreferenceDao = mockk(relaxed = true)
        val repo = PlaybackProgressRepositoryImpl(progressDao, historyDao, subtitleDao, testDispatcher)

        repo.saveProgress(
            mediaId = "content://1",
            positionMs = 96_000L,
            durationMs = 100_000L,
            recordHistory = true,
        )

        coVerify(exactly = 1) {
            progressDao.upsertProgress(
                match<PlaybackProgressEntity> { it.mediaId == "content://1" && it.completed },
            )
            historyDao.recordPlay("content://1", any())
        }
    }

    @Test
    fun playlistAndHiddenRepositoriesDelegateCleanly() = runTest(testDispatcher) {
        val playlistDao: PlaylistDao = mockk(relaxed = true)
        val hiddenDao: HiddenMediaDao = mockk(relaxed = true)
        coEvery { playlistDao.insertPlaylist(any()) } returns 7L

        val playlistRepo = PlaylistRepositoryImpl(playlistDao, testDispatcher)
        val hiddenRepo = HiddenMediaRepositoryImpl(hiddenDao, testDispatcher)

        val createdId = playlistRepo.createPlaylist("Favorites Mix")
        playlistRepo.addMediaToPlaylist(createdId, listOf("a", "b", "a"))
        hiddenRepo.hideMedia(listOf("x"))
        hiddenRepo.unhideMedia("x")

        assertEquals(7L, createdId)
        coVerify(exactly = 1) {
            playlistDao.addItemsToPlaylist(7L, listOf("a", "b"), any())
            hiddenDao.hide(match { it.mediaId == "x" })
            hiddenDao.unhide("x")
        }
    }
}
