package com.zyro.feature.player.presentation

import com.zyro.core.model.DecoderMode
import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.VideoAspectRatioMode
import com.zyro.core.model.VisualEnhancerPreferences

/**
 * Explicit user actions emitted from [PlayerScreen].
 */
sealed interface PlayerUiEvent {
    data object OnToggleControls : PlayerUiEvent
    data object OnPlayPauseClicked : PlayerUiEvent
    data object OnRewindClicked : PlayerUiEvent
    data object OnForwardClicked : PlayerUiEvent
    data object OnPreviousClicked : PlayerUiEvent
    data object OnNextClicked : PlayerUiEvent
    data class OnScrubChanged(val positionMs: Long) : PlayerUiEvent
    data object OnScrubFinished : PlayerUiEvent
    data class OnSelectSpeed(val speed: Float) : PlayerUiEvent
    data object OnCycleRepeatMode : PlayerUiEvent
    data object OnToggleBackgroundPlayback : PlayerUiEvent
    data object OnToggleLock : PlayerUiEvent
    data object OnToggleMute : PlayerUiEvent
    data object OnToggleNightMode : PlayerUiEvent
    data object OnToggleMirror : PlayerUiEvent
    data object OnRequestScreenshot : PlayerUiEvent
    data class OnScreenshotResult(val saved: Boolean) : PlayerUiEvent
    data class OnSelectAspectRatio(val mode: VideoAspectRatioMode) : PlayerUiEvent
    data object OnCycleAspectRatio : PlayerUiEvent
    data class OnSelectDecoderMode(val mode: DecoderMode) : PlayerUiEvent
    data class OnUpdateEqualizer(
        val transform: (EqualizerPreferences) -> EqualizerPreferences,
    ) : PlayerUiEvent
    data class OnUpdateVisualEnhancer(
        val transform: (VisualEnhancerPreferences) -> VisualEnhancerPreferences,
    ) : PlayerUiEvent
    data class OnSelectAudioTrack(val groupIndex: Int, val trackIndex: Int) : PlayerUiEvent
    data class OnSelectSubtitleTrack(val groupIndex: Int, val trackIndex: Int) : PlayerUiEvent
    data class OnSetSubtitlesEnabled(val enabled: Boolean) : PlayerUiEvent
    data class OnAttachExternalSubtitle(
        val uri: String,
        val mimeType: String?,
        val label: String,
    ) : PlayerUiEvent
    data class OnSubtitleSyncOffsetChanged(val offsetMs: Long) : PlayerUiEvent
    data class OnSetSubtitleFontSize(val fontSizeSp: Float) : PlayerUiEvent
    data class OnSetAudioOnlyMode(val enabled: Boolean) : PlayerUiEvent
    data class OnSetSleepTimer(val durationMs: Long?) : PlayerUiEvent
    data object OnSetAbRepeatA : PlayerUiEvent
    data object OnSetAbRepeatB : PlayerUiEvent
    data object OnClearAbRepeat : PlayerUiEvent
    data class OnPinchZoomChanged(val scale: Float) : PlayerUiEvent
    data class OnGestureSeekPreview(val previewMs: Long, val deltaMs: Long) : PlayerUiEvent
    data class OnGestureSeekCommit(val targetMs: Long) : PlayerUiEvent
    data class OnDoubleTapSeek(val forward: Boolean) : PlayerUiEvent
    data class OnShowBrightnessHud(val fraction: Float) : PlayerUiEvent
    data class OnShowVolumeHud(val fraction: Float) : PlayerUiEvent
    data object OnStartSpeedBoost : PlayerUiEvent
    data object OnEndSpeedBoost : PlayerUiEvent
    data class OnOpenSheet(val sheet: PlayerSheet) : PlayerUiEvent
    data object OnDismissSheet : PlayerUiEvent
    data class OnSelectQueueItem(val index: Int) : PlayerUiEvent
    data class OnRemoveQueueItem(val index: Int) : PlayerUiEvent
    data object OnRetryClicked : PlayerUiEvent
    data object OnDismissError : PlayerUiEvent
}
