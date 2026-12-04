package com.zyro.core.media

enum class ScannedSourceType {
    MEDIASTORE,
    SAF,
}

data class ScannedMediaItem(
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
    val sourceType: ScannedSourceType,
)

data class ScannedMediaFolder(
    val id: String,
    val name: String,
    val treeUri: String?,
    val sourceType: ScannedSourceType,
    val itemCount: Int,
    val totalDurationMs: Long,
    val lastUpdatedEpochSec: Long,
)

data class MediaScanSnapshot(
    val items: List<ScannedMediaItem>,
    val folders: List<ScannedMediaFolder>,
    val permissionGranted: Boolean,
)
