package com.zyro.playback.api

import kotlinx.coroutines.flow.StateFlow

/**
 * Application-owned playback contract isolating UI and features from Media3/ExoPlayer.
 */
@Suppress("TooManyFunctions")
interface PlaybackController {
    val state: StateFlow<PlaybackState>

    fun connect()

    fun setQueue(
        items: List<PlaybackMediaItem>,
        startIndex: Int = 0,
        startPositionMs: Long = 0L,
        autoPlay: Boolean = true,
    )

    fun addToQueue(item: PlaybackMediaItem)

    fun removeFromQueue(index: Int)

    fun clearQueue()

    fun play()

    fun pause()

    fun togglePlayPause()

    fun seekTo(positionMs: Long)

    fun seekBy(deltaMs: Long)

    fun skipToNext()

    fun skipToPrevious()

    fun skipToIndex(index: Int)

    fun setPlaybackSpeed(speed: Float)

    fun setRepeatMode(mode: RepeatMode)

    fun cycleRepeatMode()

    fun setBackgroundPlaybackEnabled(enabled: Boolean)

    fun selectAudioTrack(groupIndex: Int, trackIndex: Int)

    fun selectSubtitleTrack(groupIndex: Int, trackIndex: Int)

    fun setSubtitlesEnabled(enabled: Boolean)

    fun attachExternalSubtitle(uri: String, mimeType: String?, label: String)

    fun setSubtitleSyncOffsetMs(offsetMs: Long)

    fun setAudioOnlyMode(enabled: Boolean)

    fun setMuted(muted: Boolean) = Unit

    fun toggleMute() = Unit

    fun setSleepTimer(durationMs: Long?)

    fun setAbRepeatPointA()

    fun setAbRepeatPointB()

    fun clearAbRepeat()

    fun clearError()

    fun retry()

    fun release()
}
