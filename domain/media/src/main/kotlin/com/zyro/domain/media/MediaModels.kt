package com.zyro.domain.media

enum class MediaSourceType {
    MEDIASTORE,
    SAF,
}

enum class VideoSortField {
    TITLE,
    DATE_ADDED,
    DURATION,
    SIZE,
}

enum class SortOrder {
    ASCENDING,
    DESCENDING,
}

enum class LibraryViewMode {
    LIST,
    GRID,
}

enum class MediaFilter {
    ALL,
    FAVORITES,
    UNWATCHED,
    IN_PROGRESS,
}

data class VideoMedia(
    val id: String,
    val uri: String,
    val title: String,
    val displayName: String,
    val folderId: String,
    val folderName: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val mimeType: String?,
    val dateAddedEpochSec: Long,
    val dateModifiedEpochSec: Long,
    val sourceType: MediaSourceType,
    val progressPositionMs: Long = 0L,
    val completed: Boolean = false,
    val isFavorite: Boolean = false,
    val lastPlayedAtEpochMs: Long? = null,
    val playCount: Int = 0,
) {
    val progressFraction: Float
        get() = if (durationMs > 0L && progressPositionMs > 0L) {
            (progressPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

    val isInProgress: Boolean
        get() = !completed && progressPositionMs > 0L
}

data class VideoFolder(
    val id: String,
    val name: String,
    val treeUri: String?,
    val sourceType: MediaSourceType,
    val itemCount: Int,
    val totalDurationMs: Long,
    val lastUpdatedEpochSec: Long,
)

data class PlaylistSummary(
    val id: Long,
    val name: String,
    val itemCount: Int,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

data class PlaylistDetail(
    val id: Long,
    val name: String,
    val items: List<VideoMedia>,
)

data class SubtitleMediaPreference(
    val mediaId: String,
    val externalSubtitleUri: String?,
    val trackLanguage: String?,
    val syncOffsetMs: Long,
    val enabled: Boolean,
)

data class LibraryScanResult(
    val mediaStorePermissionGranted: Boolean,
    val totalVideosScanned: Int,
    val totalFoldersScanned: Int,
)
