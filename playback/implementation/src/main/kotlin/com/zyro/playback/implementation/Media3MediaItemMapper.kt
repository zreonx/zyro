package com.zyro.playback.implementation

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import com.zyro.playback.api.PlaybackMediaItem
import com.zyro.playback.api.RepeatMode
import java.util.Locale

private val SNIFFABLE_CONTAINERS = setOf(
    "video/x-matroska",
    "application/x-matroska",
    "video/mkv",
    "application/mkv",
    "application/octet-stream",
    "application/vnd.rn-realmedia",
    "application/ogg",
    "video/*",
    "*/*",
)

/**
 * Bidirectional mapper between ZYRO's domain playback models and Media3 types.
 */
object Media3MediaItemMapper {

    fun toMedia3Item(item: PlaybackMediaItem): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(item.title)
            .setDisplayTitle(item.title)
            .setArtist("ZYRO")
            .build()

        val resolvedMimeType = sanitizeMimeType(item.mimeType)

        return MediaItem.Builder()
            .setMediaId(item.id)
            .setUri(item.uri)
            .apply {
                if (resolvedMimeType != null) {
                    setMimeType(resolvedMimeType)
                }
            }
            .setMediaMetadata(metadata)
            .build()
    }

    fun toPlaybackItem(
        mediaItem: MediaItem,
        fallbackDurationMs: Long = 0L,
    ): PlaybackMediaItem {
        val uriString = mediaItem.localConfiguration?.uri?.toString().orEmpty()
        val title = mediaItem.mediaMetadata.title?.toString()
            ?.takeIf { it.isNotBlank() }
            ?: "Video"
        return PlaybackMediaItem(
            id = mediaItem.mediaId.ifBlank { uriString },
            uri = uriString,
            title = title,
            mimeType = mediaItem.localConfiguration?.mimeType,
            durationMs = fallbackDurationMs,
        )
    }

    fun toMedia3RepeatMode(mode: RepeatMode): Int = when (mode) {
        RepeatMode.OFF -> Player.REPEAT_MODE_OFF
        RepeatMode.ONE -> Player.REPEAT_MODE_ONE
        RepeatMode.ALL -> Player.REPEAT_MODE_ALL
    }

    fun toDomainRepeatMode(repeatMode: Int): RepeatMode = when (repeatMode) {
        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
        else -> RepeatMode.OFF
    }

    internal fun sanitizeMimeType(rawMimeType: String?): String? {
        val normalized = rawMimeType?.trim()?.lowercase(Locale.US)?.takeIf { it.isNotBlank() }
        return if (normalized == null || normalized in SNIFFABLE_CONTAINERS) {
            null
        } else {
            normalized
        }
    }
}
