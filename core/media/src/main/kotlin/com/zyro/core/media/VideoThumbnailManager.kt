package com.zyro.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import android.util.LruCache
import android.util.Size
import com.zyro.core.common.coroutines.ApplicationScope
import com.zyro.core.common.coroutines.Dispatcher
import com.zyro.core.common.coroutines.ZyroDispatchers
import com.zyro.core.common.media.VideoThumbnailLoader
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlin.math.roundToInt

private const val MAX_MEMORY_CACHE_BYTES = 32 * 1024 * 1024
private const val MEMORY_FRACTION = 6
private const val MAX_DISK_CACHE_BYTES = 32L * 1024L * 1024L
private const val THUMBNAIL_WIDTH = 320
private const val THUMBNAIL_HEIGHT = 180
private const val JPEG_QUALITY = 82
private const val FRAME_TIME_US = 1_000_000L
private const val DISK_READ_PERMITS = 4
private const val DECODE_PERMITS = 2
private const val DISK_WRITE_PERMITS = 1
private const val MAX_FAILED_CACHE_ENTRIES = 500
private const val PRUNE_EVERY_N_WRITES = 20
private const val HIGH_NIBBLE_SHIFT = 4
private const val NIBBLE_MASK = 0x0F
private const val BYTE_MASK = 0xFF
private val HEX_CHARS = "0123456789abcdef".toCharArray()

/**
 * Bounded two-tier (RGB_565 L1 memory + JPEG L2 disk) thumbnail generator with
 * bounded concurrency and scroll-aware coroutine cancellation.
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

    private val failedKeys = ConcurrentHashMap<String, Boolean>()
    private val diskReadSemaphore = Semaphore(permits = DISK_READ_PERMITS)
    private val decodeSemaphore = Semaphore(permits = DECODE_PERMITS)
    private val diskWriteSemaphore = Semaphore(permits = DISK_WRITE_PERMITS)
    private val writeCounter = AtomicInteger(0)
    private val cacheDirectory: File by lazy {
        File(context.cacheDir, "zyro_thumbnails").apply { mkdirs() }
    }

    override fun getCachedThumbnail(uri: String, modifiedEpochSec: Long): Bitmap? =
        memoryCache.get(buildMemoryKey(uri, modifiedEpochSec))

    override suspend fun loadThumbnail(uri: String, modifiedEpochSec: Long): Bitmap? {
        val memoryKey = buildMemoryKey(uri, modifiedEpochSec)
        memoryCache.get(memoryKey)?.let { return it }
        if (failedKeys.containsKey(memoryKey)) return null

        return withContext(ioDispatcher) {
            memoryCache.get(memoryKey)?.let { return@withContext it }

            val diskKey = hashDiskKey(memoryKey)
            val fromDisk = diskReadSemaphore.withPermit {
                currentCoroutineContext().ensureActive()
                readFromDisk(diskKey)
            }
            if (fromDisk != null) {
                memoryCache.put(memoryKey, fromDisk)
                return@withContext fromDisk
            }

            val generated = decodeSemaphore.withPermit {
                currentCoroutineContext().ensureActive()
                generateThumbnail(uri)
            }
            if (generated != null) {
                memoryCache.put(memoryKey, generated)
                scheduleDiskWrite(diskKey, generated)
            } else if (currentCoroutineContext().isActive) {
                recordFailedKey(memoryKey)
            }
            generated
        }
    }

    override fun clearCaches() {
        memoryCache.evictAll()
        failedKeys.clear()
        writeCounter.set(0)
        runCatching {
            cacheDirectory.listFiles()?.forEach { it.delete() }
        }
    }

    private fun scheduleDiskWrite(diskKey: String, bitmap: Bitmap) {
        applicationScope.launch(ioDispatcher) {
            diskWriteSemaphore.withPermit {
                writeToDisk(diskKey, bitmap)
            }
        }
    }

    private fun recordFailedKey(memoryKey: String) {
        if (failedKeys.size >= MAX_FAILED_CACHE_ENTRIES) {
            failedKeys.clear()
        }
        failedKeys[memoryKey] = true
    }

    private suspend fun generateThumbnail(uriString: String): Bitmap? {
        val parsedUri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return null
        val systemThumbnail = loadSystemThumbnail(parsedUri)
        if (systemThumbnail != null) {
            return normalizeThumbnail(systemThumbnail)
        }
        currentCoroutineContext().ensureActive()
        val retrieverFrame = extractRetrieverFrame(parsedUri)
        return retrieverFrame?.let(::normalizeThumbnail)
    }

    private suspend fun loadSystemThumbnail(parsedUri: Uri): Bitmap? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val signal = CancellationSignal()
        val jobHandle = currentCoroutineContext()[Job]?.invokeOnCompletion { cause ->
            if (cause is CancellationException) {
                signal.cancel()
            }
        }
        return try {
            context.contentResolver.loadThumbnail(
                parsedUri,
                Size(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT),
                signal,
            )
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Exception) {
            null
        } finally {
            jobHandle?.dispose()
        }
    }

    private fun extractRetrieverFrame(parsedUri: Uri): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, parsedUri)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                retriever.getScaledFrameAtTime(
                    FRAME_TIME_US,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    THUMBNAIL_WIDTH,
                    THUMBNAIL_HEIGHT,
                ) ?: retriever.frameAtTime
            } else {
                retriever.getFrameAtTime(
                    FRAME_TIME_US,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                ) ?: retriever.frameAtTime
            }
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun readFromDisk(diskKey: String): Bitmap? {
        val file = File(cacheDirectory, "$diskKey.jpg")
        if (!file.exists()) return null
        val options = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return runCatching {
            BitmapFactory.decodeFile(file.absolutePath, options)?.also { it.prepareToDraw() }
        }.getOrNull()
    }

    private fun writeToDisk(diskKey: String, bitmap: Bitmap) {
        runCatching {
            val file = File(cacheDirectory, "$diskKey.jpg")
            FileOutputStream(file).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
            }
            if (writeCounter.incrementAndGet() % PRUNE_EVERY_N_WRITES == 0) {
                pruneDiskCache(cacheDirectory)
            }
        }
    }
}

private fun buildMemoryKey(uri: String, modifiedEpochSec: Long): String = "$uri|$modifiedEpochSec"

private fun hashDiskKey(memoryKey: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(memoryKey.toByteArray(Charsets.UTF_8))
    val chars = CharArray(digest.size * 2)
    digest.forEachIndexed { index, byte ->
        val unsigned = byte.toInt() and BYTE_MASK
        chars[index * 2] = HEX_CHARS[unsigned ushr HIGH_NIBBLE_SHIFT]
        chars[index * 2 + 1] = HEX_CHARS[unsigned and NIBBLE_MASK]
    }
    return String(chars)
}

private fun normalizeThumbnail(source: Bitmap): Bitmap {
    val scaled = if (source.width > THUMBNAIL_WIDTH || source.height > THUMBNAIL_HEIGHT) {
        val scale = min(
            THUMBNAIL_WIDTH.toFloat() / source.width.toFloat(),
            THUMBNAIL_HEIGHT.toFloat() / source.height.toFloat(),
        )
        val targetWidth = (source.width * scale).roundToInt().coerceAtLeast(1)
        val targetHeight = (source.height * scale).roundToInt().coerceAtLeast(1)
        Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true).also {
            if (it !== source) {
                source.recycle()
            }
        }
    } else {
        source
    }
    val rgb565 = if (scaled.config != Bitmap.Config.RGB_565) {
        runCatching { scaled.copy(Bitmap.Config.RGB_565, false) }.getOrNull()?.also {
            scaled.recycle()
        } ?: scaled
    } else {
        scaled
    }
    rgb565.prepareToDraw()
    return rgb565
}

private fun pruneDiskCache(cacheDirectory: File) {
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
