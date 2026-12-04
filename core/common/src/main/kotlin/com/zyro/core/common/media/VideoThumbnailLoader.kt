package com.zyro.core.common.media

import android.graphics.Bitmap

/**
 * Asynchronous, cache-backed video thumbnail loader decoupled from MediaStore/retriever details.
 */
interface VideoThumbnailLoader {
    suspend fun loadThumbnail(uri: String, modifiedEpochSec: Long): Bitmap?

    fun clearCaches()
}
