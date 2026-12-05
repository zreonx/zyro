package com.zyro.core.media

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.zyro.core.common.coroutines.Dispatcher
import com.zyro.core.common.coroutines.ZyroDispatchers
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val MILLIS_DIVISOR = 1_000L

/**
 * Traverses user-selected Storage Access Framework directory trees for video files.
 */
class SafFolderScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    @Dispatcher(ZyroDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun scanFolders(treeUris: List<String>): MediaScanSnapshot = withContext(ioDispatcher) {
        val items = mutableListOf<ScannedMediaItem>()
        val folders = mutableListOf<ScannedMediaFolder>()

        treeUris.forEach { rawUri ->
            val parsedUri = runCatching { Uri.parse(rawUri) }.getOrNull() ?: return@forEach
            val root = runCatching { DocumentFile.fromTreeUri(context, parsedUri) }.getOrNull()
            if (root == null || !root.exists() || !root.canRead()) {
                return@forEach
            }

            val folderId = safFolderId(rawUri)
            val folderName = root.name ?: "Selected Folder"
            val folderItems = mutableListOf<ScannedMediaItem>()
            collectVideos(
                directory = root,
                folderId = folderId,
                folderName = folderName,
                output = folderItems,
            )

            items.addAll(folderItems)
            folders.add(
                ScannedMediaFolder(
                    id = folderId,
                    name = folderName,
                    treeUri = rawUri,
                    sourceType = ScannedSourceType.SAF,
                    itemCount = folderItems.size,
                    totalDurationMs = folderItems.sumOf { it.durationMs },
                    lastUpdatedEpochSec = folderItems.maxOfOrNull { it.dateModifiedEpochSec } ?: 0L,
                ),
            )
        }

        MediaScanSnapshot(
            items = items,
            folders = folders,
            permissionGranted = true,
        )
    }

    private fun collectVideos(
        directory: DocumentFile,
        folderId: String,
        folderName: String,
        output: MutableList<ScannedMediaItem>,
    ) {
        val children = runCatching { directory.listFiles() }.getOrNull() ?: return
        children.forEach { child ->
            if (child.isDirectory) {
                collectVideos(child, folderId, folderName, output)
            } else if (child.isFile && isSupportedVideoFile(child.type, child.name)) {
                output.add(buildSafItem(child, folderId, folderName))
            }
        }
    }

    private fun buildSafItem(
        file: DocumentFile,
        folderId: String,
        folderName: String,
    ): ScannedMediaItem {
        val uriString = file.uri.toString()
        val displayName = file.name ?: "Video"
        val title = displayName.substringBeforeLast('.').ifBlank { displayName }
        val modifiedSec = (file.lastModified() / MILLIS_DIVISOR).coerceAtLeast(0L)
        val metadata = extractBasicMetadata(file.uri)

        return ScannedMediaItem(
            id = uriString,
            uri = uriString,
            title = title,
            displayName = displayName,
            folderId = folderId,
            folderName = folderName,
            durationMs = metadata.durationMs,
            sizeBytes = file.length().coerceAtLeast(0L),
            width = metadata.width,
            height = metadata.height,
            mimeType = file.type,
            dateAddedEpochSec = modifiedSec,
            dateModifiedEpochSec = modifiedSec,
            sourceType = ScannedSourceType.SAF,
        )
    }

    private fun extractBasicMetadata(uri: Uri): BasicVideoMetadata {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val duration = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION,
            )?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
            val width = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH,
            )?.toIntOrNull()?.coerceAtLeast(0) ?: 0
            val height = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT,
            )?.toIntOrNull()?.coerceAtLeast(0) ?: 0
            BasicVideoMetadata(durationMs = duration, width = width, height = height)
        } catch (_: Exception) {
            BasicVideoMetadata()
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun isSupportedVideoFile(mimeType: String?, fileName: String?): Boolean {
        if (mimeType != null && (mimeType.startsWith("video/", ignoreCase = true) ||
                mimeType in CONTAINER_VIDEO_MIME_TYPES)
        ) {
            return true
        }
        val ext = fileName?.substringAfterLast('.', missingDelimiterValue = "")?.lowercase()
        return ext in VIDEO_EXTENSIONS
    }

    private data class BasicVideoMetadata(
        val durationMs: Long = 0L,
        val width: Int = 0,
        val height: Int = 0,
    )

    companion object {
        private val CONTAINER_VIDEO_MIME_TYPES = setOf(
            "application/x-matroska",
            "application/vnd.rn-realmedia",
            "application/vnd.rn-realmedia-vbr",
            "application/ogg",
            "application/mp4",
            "application/mxf",
        )
        private val VIDEO_EXTENSIONS = setOf(
            "mp4", "mkv", "webm", "avi", "mov", "flv", "wmv", "ts", "m2ts",
            "mts", "mpg", "mpeg", "3gp", "3g2", "m4v", "vob", "ogv", "rm",
            "rmvb", "asf", "f4v", "divx", "xvid", "mxf", "iso", "wtv",
        )

        fun safFolderId(treeUri: String): String = "saf_${treeUri.hashCode()}"
    }
}
