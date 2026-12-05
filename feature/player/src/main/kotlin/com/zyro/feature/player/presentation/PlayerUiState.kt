package com.zyro.feature.player.presentation

import androidx.compose.runtime.Immutable
import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.VideoAspectRatioMode
import com.zyro.core.model.VisualEnhancerPreferences
import com.zyro.playback.api.PlaybackState

/**
 * Active modal sheet on the player screen.
 */
enum class PlayerSheet {
    NONE,
    SPEED,
    QUEUE,
    AUDIO,
    SUBTITLES,
    EQUALIZER,
    VISUAL_ENHANCER,
    CAST,
    PROPERTIES,
    MORE,
}

/**
 * Transient HUD feedback banner displayed during gestures or lock state changes.
 */
@Immutable
sealed interface PlayerHudFeedback {
    data class SeekPreview(val positionMs: Long, val deltaMs: Long) : PlayerHudFeedback
    data class Brightness(val fraction: Float) : PlayerHudFeedback
    data class Volume(val fraction: Float) : PlayerHudFeedback
    data class SpeedBoost(val speed: Float) : PlayerHudFeedback
    data class Message(val text: String) : PlayerHudFeedback
}

/**
 * Immutable UI state for [PlayerScreen].
 */
@Immutable
data class PlayerUiState(
    val playbackState: PlaybackState = PlaybackState(),
    val playerPreferences: PlayerPreferences = PlayerPreferences(),
    val gesturePreferences: GesturePreferences = GesturePreferences(),
    val subtitleStyle: SubtitleStylePreferences = SubtitleStylePreferences(),
    val equalizer: EqualizerPreferences = EqualizerPreferences(),
    val visualEnhancer: VisualEnhancerPreferences = VisualEnhancerPreferences(),
    val areControlsVisible: Boolean = true,
    val isScrubbing: Boolean = false,
    val scrubPositionMs: Long = 0L,
    val isLocked: Boolean = false,
    val aspectRatioMode: VideoAspectRatioMode = VideoAspectRatioMode.FIT,
    val zoomScale: Float = 1f,
    val activeSheet: PlayerSheet = PlayerSheet.NONE,
    val hudFeedback: PlayerHudFeedback? = null,
    val captureTrigger: Int = 0,
) {
    val displayedPositionMs: Long
        get() = if (isScrubbing) scrubPositionMs else playbackState.positionMs
}
