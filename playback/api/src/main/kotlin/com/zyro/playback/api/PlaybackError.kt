package com.zyro.playback.api

/**
 * Categorized playback error codes mapped from the underlying player engine.
 */
enum class PlaybackErrorCode {
    UNSUPPORTED_FORMAT,
    DECODER_INIT_FAILED,
    MEDIA_UNAVAILABLE,
    PERMISSION_DENIED,
    PLAYBACK_INIT_FAILED,
    IO_ERROR,
    UNKNOWN,
}

/**
 * User-friendly playback error paired with safe diagnostic metadata.
 */
data class PlaybackError(
    val code: PlaybackErrorCode,
    val userMessage: String,
    val diagnosticDetail: String? = null,
)
