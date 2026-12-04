package com.zyro.core.media

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.provider.MediaStore
import com.zyro.core.common.coroutines.Dispatcher
import com.zyro.core.common.coroutines.ZyroDispatchers
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Discovers local video content URIs from Android's [MediaStore] without assuming raw paths.
 */
class MediaStoreVideoScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    @Dispatcher(ZyroDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun scan(): MediaScanSnapshot = withContext(ioDispatcher) {
        if (!StoragePermissionHelper.hasVideoStoragePermission(context)) {
            return@withContext MediaScanSnapshot(
                items = emptyList(),
                folders = emptyList(),
                permissionGranted = false,
            )
        }

        val items = mutableListOf<ScannedMediaItem>()
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.DATE_MODIFIED,
            MediaStore.Video.Media.BUCKET_ID,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
        )

        val queryResult = runCatching {
            context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Video.Media.DATE_ADDED} DESC",
            )?.use { cursor ->
                val indices = ColumnIndices(cursor)
                while (cursor.moveToNext()) {
                    parseRow(cursor, indices)?.let(items::add)
                }
            }
        }

        if (queryResult.isFailure) {
            return@withContext MediaScanSnapshot(
                items = emptyList(),
                folders = emptyList(),
                permissionGranted = StoragePermissionHelper.hasVideoStoragePermission(context),
            )
        }

        val folders = buildFolders(items)
        MediaScanSnapshot(
            items = items,
            folders = folders,
            permissionGranted = true,
        )
    }

    private fun parseRow(
        cursor: Cursor,
        indices: ColumnIndices,
    ): ScannedMediaItem? {
        val id = cursor.getLong(indices.id)
        val contentUri = ContentUris.withAppendedId(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            id,
        ).toString()

        val displayName = cursor.getStringOrNull(indices.displayName).orEmpty()
        val rawTitle = cursor.getStringOrNull(indices.title).orEmpty()
        val title = rawTitle.ifBlank {
            displayName.substringBeforeLast('.').ifBlank { "Video" }
        }
        val bucketId = cursor.getStringOrNull(indices.bucketId) ?: "mediastore_root"
        val bucketName = cursor.getStringOrNull(indices.bucketName) ?: "Device Videos"

        return ScannedMediaItem(
            id = contentUri,
            uri = contentUri,
            title = title,
            displayName = displayName.ifBlank { title },
            folderId = "ms_$bucketId",
            folderName = bucketName,
            durationMs = cursor.getLong(indices.duration).coerceAtLeast(0L),
            sizeBytes = cursor.getLong(indices.size).coerceAtLeast(0L),
            width = cursor.getInt(indices.width).coerceAtLeast(0),
            height = cursor.getInt(indices.height).coerceAtLeast(0),
            mimeType = cursor.getStringOrNull(indices.mimeType),
            dateAddedEpochSec = cursor.getLong(indices.dateAdded).coerceAtLeast(0L),
            dateModifiedEpochSec = cursor.getLong(indices.dateModified).coerceAtLeast(0L),
            sourceType = ScannedSourceType.MEDIASTORE,
        )
    }

    private fun buildFolders(items: List<ScannedMediaItem>): List<ScannedMediaFolder> =
        items.groupBy { it.folderId }.map { (folderId, folderItems) ->
            val first = folderItems.first()
            ScannedMediaFolder(
                id = folderId,
                name = first.folderName,
                treeUri = null,
                sourceType = ScannedSourceType.MEDIASTORE,
                itemCount = folderItems.size,
                totalDurationMs = folderItems.sumOf { it.durationMs },
                lastUpdatedEpochSec = folderItems.maxOfOrNull { it.dateModifiedEpochSec } ?: 0L,
            )
        }

    private fun Cursor.getStringOrNull(columnIndex: Int): String? =
        if (columnIndex >= 0 && !isNull(columnIndex)) getString(columnIndex) else null

    private class ColumnIndices(cursor: Cursor) {
        val id = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
        val title = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
        val displayName = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
        val duration = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
        val size = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
        val width = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
        val height = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
        val mimeType = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
        val dateAdded = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
        val dateModified = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_MODIFIED)
        val bucketId = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_ID)
        val bucketName = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
    }
}
