package com.zyro.feature.home.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import com.zyro.playback.api.PlaybackMediaItem

/**
 * Resolves document picker [Uri]s into domain [PlaybackMediaItem]s using [android.content.ContentResolver].
 */
internal object LocalMediaPickerHelper {

    fun resolveItems(context: Context, uris: List<Uri>): List<PlaybackMediaItem> =
        uris.map { uri -> resolveItem(context, uri) }

    fun resolveItem(context: Context, uri: Uri): PlaybackMediaItem {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }

        val displayName = queryDisplayName(context, uri)
            ?: uri.lastPathSegment?.substringAfterLast('/')
            ?: "Local Video"

        val mimeType = runCatching { context.contentResolver.getType(uri) }.getOrNull()

        return PlaybackMediaItem(
            id = uri.toString(),
            uri = uri.toString(),
            title = displayName,
            mimeType = mimeType,
        )
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            val columnIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (columnIndex >= 0 && cursor.moveToFirst()) {
                cursor.getString(columnIndex)?.takeIf { it.isNotBlank() }
            } else {
                null
            }
        }
    }.getOrNull()
}
