package com.zyro.playback.api

/**
 * Engine-agnostic media item passed into ZYRO's playback layer.
 */
data class PlaybackMediaItem(
    val id: String,
    val uri: String,
    val title: String,
    val mimeType: String? = null,
    val durationMs: Long = 0L,
)
