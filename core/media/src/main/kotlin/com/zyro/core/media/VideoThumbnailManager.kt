package com.zyro.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import com.zyro.core.common.coroutines.ApplicationScope
import com.zyro.core.common.coroutines.Dispatcher
import com.zyro.core.common.coroutines.ZyroDispatchers
import com.zyro.core.common.media.VideoThumbnailLoader
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

private const val MAX_MEMORY_CACHE_BYTES = 24 * 1024 * 1024
private const val MEMORY_FRACTION = 8
private const val MAX_DISK_CACHE_BYTES = 32L * 1024L * 1024L
private const val THUMBNAIL_WIDTH = 320
private const val THUMBNAIL_HEIGHT = 180
private const val JPEG_QUALITY = 82
private const val FRAME_TIME_US = 1_000_000L

/**
 * Bounded memory + disk thumbnail generator with in-flight deduplication and IO-only execution.
 */
@Singleton
class VideoThumbnailManager @Inject constructor(
    @ApplicationContext private val context: Context,
    @ApplicationScope private val applicationScope: CoroutineScope,
    @Dispatcher(ZyroDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : VideoThumbnailLoader {

    private val memoryCache: LruCache<String, Bitmap> by lazy {
        val runtimeLimit = (Runtime.getRuntime().maxMemory() / MEMORY_FRACTION).toInt()
        val cacheSizeBytes = min(runtimeLimit, MAX_MEMORY_CACHE_BYTES)
        object : LruCache<String, Bitmap>(cacheSizeBytes) {
            override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
        }
    }

    private val inFlightRequests = ConcurrentHashMap<String, Deferred<Bitmap?>>()
    private val cacheDirectory: File by lazy {
        File(context.cacheDir, "zyro_thumbnails").apply { mkdirs() }
    }

    override suspend fun loadThumbnail(uri: String, modifiedEpochSec: Long): Bitmap? {
        val cacheKey = buildCacheKey(uri, modifiedEpochSec)
        memoryCache.get(cacheKey)?.let { return it }

        val existingJob = inFlightRequests[cacheKey]
        if (existingJob != null) {
            return existingJob.await()
        }

        val deferred = applicationScope.async(ioDispatcher) {
            try {
                readFromDisk(cacheKey)?.also { memoryCache.put(cacheKey, it) }
                    ?: generateThumbnail(uri)?.also { bitmap ->
                        memoryCache.put(cacheKey, bitmap)
                        writeToDisk(cacheKey, bitmap)
                    }
            } finally {
                inFlightRequests.remove(cacheKey)
            }
        }

        val activeJob = inFlightRequests.putIfAbsent(cacheKey, deferred)?.also {
            deferred.cancel()
        } ?: deferred
        return activeJob.await()
    }

    override fun clearCaches() {
        memoryCache.evictAll()
        inFlightRequests.values.forEach { it.cancel() }
        inFlightRequests.clear()
        runCatching {
            cacheDirectory.listFiles()?.forEach { it.delete() }
        }
    }

    private suspend fun generateThumbnail(uriString: String): Bitmap? = withContext(ioDispatcher) {
        val parsedUri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return@withContext null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val loaded = runCatching {
                context.contentResolver.loadThumbnail(
                    parsedUri,
                    Size(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT),
                    null,
                )
            }.getOrNull()
            if (loaded != null) {
                return@withContext loaded
            }
        }

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, parsedUri)
            retriever.getFrameAtTime(
                FRAME_TIME_US,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
            ) ?: retriever.frameAtTime
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun readFromDisk(cacheKey: String): Bitmap? {
        val file = File(cacheDirectory, "$cacheKey.jpg")
        if (!file.exists()) return null
        return runCatching {
            BitmapFactory.decodeFile(file.absolutePath)
        }.getOrNull()
    }

    private fun writeToDisk(cacheKey: String, bitmap: Bitmap) {
        runCatching {
            val file = File(cacheDirectory, "$cacheKey.jpg")
            FileOutputStream(file).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
            }
            pruneDiskCacheIfNeeded()
        }
    }

    private fun pruneDiskCacheIfNeeded() {
        val files = cacheDirectory.listFiles()?.toList().orEmpty()
        var totalSize = files.sumOf { it.length() }
        if (totalSize <= MAX_DISK_CACHE_BYTES) return

        val oldestFirst = files.sortedBy { it.lastModified() }
        for (file in oldestFirst) {
            if (totalSize <= MAX_DISK_CACHE_BYTES) break
            val length = file.length()
            if (file.delete()) {
                totalSize -= length
            }
        }
    }

    private fun buildCacheKey(uri: String, modifiedEpochSec: Long): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$uri|$modifiedEpochSec".toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }
}
