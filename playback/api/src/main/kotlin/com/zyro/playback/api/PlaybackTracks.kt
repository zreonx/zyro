package com.zyro.playback.api

/**
 * Embedded or external audio track metadata reported by the playback engine.
 */
data class AudioTrackInfo(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String?,
    val channelCount: Int,
    val isSelected: Boolean,
)

/**
 * Embedded or external subtitle track metadata reported by the playback engine.
 */
data class SubtitleTrackInfo(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String?,
    val mimeType: String?,
    val isExternal: Boolean,
    val isSelected: Boolean,
)

/**
 * A-B loop interval in milliseconds.
 */
data class AbRepeatRange(
    val pointAMs: Long? = null,
    val pointBMs: Long? = null,
) {
    val isActive: Boolean
        get() = pointAMs != null && pointBMs != null && pointBMs > pointAMs
}
