package com.zyro.playback.api

/**
 * Single source of truth for observable playback state across UI and app chrome.
 */
data class PlaybackState(
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val queue: List<PlaybackMediaItem> = emptyList(),
    val currentIndex: Int = -1,
    val positionMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = PlaybackSpeeds.DEFAULT_SPEED,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val videoDimensions: VideoDimensions = VideoDimensions(),
    val isBackgroundPlaybackEnabled: Boolean = true,
    val audioTracks: List<AudioTrackInfo> = emptyList(),
    val subtitleTracks: List<SubtitleTrackInfo> = emptyList(),
    val activeSubtitleCues: List<String> = emptyList(),
    val subtitlesEnabled: Boolean = true,
    val subtitleSyncOffsetMs: Long = 0L,
    val isAudioOnlyMode: Boolean = false,
    val isMuted: Boolean = false,
    val sleepTimerRemainingMs: Long? = null,
    val abRepeat: AbRepeatRange = AbRepeatRange(),
    val error: PlaybackError? = null,
) {
    val currentItem: PlaybackMediaItem?
        get() = queue.getOrNull(currentIndex)

    val isPlaying: Boolean
        get() = status == PlaybackStatus.PLAYING

    val isLoading: Boolean
        get() = status == PlaybackStatus.INITIALIZING ||
            status == PlaybackStatus.LOADING ||
            status == PlaybackStatus.BUFFERING

    val hasNext: Boolean
        get() = queue.isNotEmpty() && (
            currentIndex in 0 until queue.lastIndex || repeatMode == RepeatMode.ALL
            )

    val hasPrevious: Boolean
        get() = queue.isNotEmpty() && (
            currentIndex > 0 || repeatMode == RepeatMode.ALL
            )

    val hasActiveMedia: Boolean
        get() = currentItem != null &&
            status != PlaybackStatus.IDLE &&
            status != PlaybackStatus.RELEASED
}
