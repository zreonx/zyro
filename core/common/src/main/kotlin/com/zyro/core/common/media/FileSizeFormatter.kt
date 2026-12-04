package com.zyro.core.common.media

import java.util.Locale

private const val BYTES_PER_KB = 1_024.0
private const val BYTES_PER_MB = BYTES_PER_KB * 1_024.0
private const val BYTES_PER_GB = BYTES_PER_MB * 1_024.0

/**
 * Formats byte counts cleanly for video file sizes and storage summaries.
 */
object FileSizeFormatter {

    fun formatBytes(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L).toDouble()
        return when {
            safe >= BYTES_PER_GB -> String.format(Locale.US, "%.2f GB", safe / BYTES_PER_GB)
            safe >= BYTES_PER_MB -> String.format(Locale.US, "%.1f MB", safe / BYTES_PER_MB)
            safe >= BYTES_PER_KB -> String.format(Locale.US, "%.0f KB", safe / BYTES_PER_KB)
            else -> "${bytes.coerceAtLeast(0L)} B"
        }
    }
}
