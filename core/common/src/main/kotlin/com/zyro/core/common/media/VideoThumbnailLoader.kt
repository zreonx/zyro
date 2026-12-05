package com.zyro.core.common.media

import android.graphics.Bitmap

/**
 * Asynchronous, cache-backed video thumbnail loader decoupled from MediaStore/retriever details.
 */
interface VideoThumbnailLoader {
    fun getCachedThumbnail(uri: String, modifiedEpochSec: Long): Bitmap? = null

    suspend fun loadThumbnail(uri: String, modifiedEpochSec: Long): Bitmap?

    fun clearCaches()
}
