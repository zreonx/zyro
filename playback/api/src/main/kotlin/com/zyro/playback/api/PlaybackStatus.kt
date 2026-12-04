package com.zyro.playback.api

/**
 * Explicit playback state machine states for ZYRO.
 */
enum class PlaybackStatus {
    IDLE,
    INITIALIZING,
    LOADING,
    READY,
    PLAYING,
    PAUSED,
    BUFFERING,
    ENDED,
    ERROR,
    RELEASED,
}
