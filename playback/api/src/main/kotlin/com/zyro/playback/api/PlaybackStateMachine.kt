package com.zyro.playback.api

/**
 * Low-level engine lifecycle signals normalized for [PlaybackStateMachine].
 */
enum class EngineLifecycle {
    IDLE,
    BUFFERING,
    READY,
    ENDED,
}

/**
 * Snapshot of player signals used to resolve a deterministic [PlaybackStatus].
 */
data class PlaybackSignalSnapshot(
    val isReleased: Boolean = false,
    val hasError: Boolean = false,
    val isInitializing: Boolean = false,
    val hasMedia: Boolean = false,
    val engineLifecycle: EngineLifecycle = EngineLifecycle.IDLE,
    val isPlaying: Boolean = false,
    val playWhenReady: Boolean = false,
    val hasStartedPlayback: Boolean = false,
)

/**
 * Deterministic state resolution and transition validation for ZYRO playback.
 */
object PlaybackStateMachine {

    fun resolveStatus(signals: PlaybackSignalSnapshot): PlaybackStatus = when {
        signals.isReleased -> PlaybackStatus.RELEASED
        signals.hasError -> PlaybackStatus.ERROR
        signals.isInitializing -> PlaybackStatus.INITIALIZING
        !signals.hasMedia -> PlaybackStatus.IDLE
        signals.engineLifecycle == EngineLifecycle.ENDED -> PlaybackStatus.ENDED
        signals.engineLifecycle == EngineLifecycle.BUFFERING -> {
            if (signals.hasStartedPlayback) PlaybackStatus.BUFFERING else PlaybackStatus.LOADING
        }
        signals.engineLifecycle == EngineLifecycle.IDLE -> PlaybackStatus.LOADING
        signals.isPlaying -> PlaybackStatus.PLAYING
        signals.playWhenReady || signals.hasStartedPlayback -> PlaybackStatus.PAUSED
        else -> PlaybackStatus.READY
    }

    fun isValidTransition(from: PlaybackStatus, to: PlaybackStatus): Boolean {
        if (from == to) return true
        return when (from) {
            PlaybackStatus.RELEASED -> to == PlaybackStatus.INITIALIZING
            PlaybackStatus.IDLE -> to in setOf(
                PlaybackStatus.INITIALIZING,
                PlaybackStatus.LOADING,
                PlaybackStatus.READY,
                PlaybackStatus.ERROR,
                PlaybackStatus.RELEASED,
            )
            PlaybackStatus.INITIALIZING -> to in setOf(
                PlaybackStatus.IDLE,
                PlaybackStatus.LOADING,
                PlaybackStatus.READY,
                PlaybackStatus.ERROR,
                PlaybackStatus.RELEASED,
            )
            PlaybackStatus.ERROR -> to in setOf(
                PlaybackStatus.IDLE,
                PlaybackStatus.INITIALIZING,
                PlaybackStatus.LOADING,
                PlaybackStatus.READY,
                PlaybackStatus.RELEASED,
            )
            PlaybackStatus.LOADING,
            PlaybackStatus.READY,
            PlaybackStatus.PLAYING,
            PlaybackStatus.PAUSED,
            PlaybackStatus.BUFFERING,
            PlaybackStatus.ENDED,
            -> true
        }
    }
}
