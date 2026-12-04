package com.zyro.domain.media

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaSortFilterEngineTest {

    private val sampleVideos = listOf(
        video(
            id = "1",
            title = "Beta Clip",
            folderName = "Movies",
            durationMs = 30_000L,
            sizeBytes = 200L,
            dateAdded = 100L,
            progressMs = 0L,
        ).copy(isFavorite = true),
        video(
            id = "2",
            title = "Alpha Clip",
            folderName = "Camera",
            durationMs = 10_000L,
            sizeBytes = 500L,
            dateAdded = 300L,
            progressMs = 5_000L,
        ),
        video(
            id = "3",
            title = "Gamma Clip",
            folderName = "Downloads",
            durationMs = 60_000L,
            sizeBytes = 100L,
            dateAdded = 200L,
            progressMs = 58_000L,
        ).copy(completed = true),
    )

    @Test
    fun filtersByQueryAndMediaFilter() {
        val favorites = MediaSortFilterEngine.apply(
            videos = sampleVideos,
            searchQuery = "",
            filter = MediaFilter.FAVORITES,
            sortField = VideoSortField.TITLE,
            sortOrder = SortOrder.ASCENDING,
        )
        assertEquals(listOf("1"), favorites.map { it.id })

        val inProgress = MediaSortFilterEngine.apply(
            videos = sampleVideos,
            searchQuery = "cam",
            filter = MediaFilter.IN_PROGRESS,
            sortField = VideoSortField.TITLE,
            sortOrder = SortOrder.ASCENDING,
        )
        assertEquals(listOf("2"), inProgress.map { it.id })

        val unwatched = MediaSortFilterEngine.apply(
            videos = sampleVideos,
            searchQuery = "",
            filter = MediaFilter.UNWATCHED,
            sortField = VideoSortField.TITLE,
            sortOrder = SortOrder.ASCENDING,
        )
        assertEquals(listOf("1"), unwatched.map { it.id })
    }

    @Test
    fun sortsByTitleDurationSizeAndDateAdded() {
        val byTitleAsc = MediaSortFilterEngine.apply(
            sampleVideos,
            "",
            MediaFilter.ALL,
            VideoSortField.TITLE,
            SortOrder.ASCENDING,
        )
        assertEquals(listOf("2", "1", "3"), byTitleAsc.map { it.id })

        val byDurationDesc = MediaSortFilterEngine.apply(
            sampleVideos,
            "",
            MediaFilter.ALL,
            VideoSortField.DURATION,
            SortOrder.DESCENDING,
        )
        assertEquals(listOf("3", "1", "2"), byDurationDesc.map { it.id })

        val bySizeDesc = MediaSortFilterEngine.apply(
            sampleVideos,
            "",
            MediaFilter.ALL,
            VideoSortField.SIZE,
            SortOrder.DESCENDING,
        )
        assertEquals(listOf("2", "1", "3"), bySizeDesc.map { it.id })
    }

    private fun video(
        id: String,
        title: String,
        folderName: String,
        durationMs: Long,
        sizeBytes: Long,
        dateAdded: Long,
        progressMs: Long,
    ) = VideoMedia(
        id = id,
        uri = "content://$id",
        title = title,
        displayName = "$title.mp4",
        folderId = "f_$folderName",
        folderName = folderName,
        durationMs = durationMs,
        sizeBytes = sizeBytes,
        width = 1920,
        height = 1080,
        mimeType = "video/mp4",
        dateAddedEpochSec = dateAdded,
        dateModifiedEpochSec = dateAdded,
        sourceType = MediaSourceType.MEDIASTORE,
        progressPositionMs = progressMs,
        completed = false,
        isFavorite = false,
    )
}
