package com.zyro.feature.player.presentation

import android.view.SurfaceView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroEmptyState
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.feature.player.presentation.components.AudioTrackSheet
import com.zyro.feature.player.presentation.components.MorePlaybackOptionsSheet
import com.zyro.feature.player.presentation.components.PlaybackQueueSheet
import com.zyro.feature.player.presentation.components.PlaybackSpeedSheet
import com.zyro.feature.player.presentation.components.PlayerControlsOverlay
import com.zyro.feature.player.presentation.components.PlayerErrorOverlay
import com.zyro.feature.player.presentation.components.PlayerGestureLayer
import com.zyro.feature.player.presentation.components.SubtitleOverlay
import com.zyro.feature.player.presentation.components.SubtitleSheet
import com.zyro.feature.player.presentation.components.VideoSurfaceCanvas
import com.zyro.playback.api.PlaybackState
import kotlin.math.roundToInt

private const val HUD_ALPHA = 0.75f
private const val PERCENT_MULTIPLIER = 100
private const val MILLIS_PER_SECOND = 1_000L

@Composable
fun PlayerScreen(
    uiState: PlayerUiState,
    onEvent: (PlayerUiEvent) -> Unit,
    onBack: () -> Unit,
    onSurfaceCreated: (SurfaceView) -> Unit,
    onSurfaceDisposed: (SurfaceView) -> Unit,
    modifier: Modifier = Modifier,
    isInPipMode: Boolean = false,
    currentBrightness: Float = 0.5f,
    currentVolumeFraction: Float = 0.5f,
    onBrightnessChange: (Float) -> Unit = {},
    onVolumeChange: (Float) -> Unit = {},
    onPickExternalSubtitle: () -> Unit = {},
    onRotateScreen: () -> Unit = {},
    onEnterPip: () -> Unit = {},
) {
    val playback = uiState.playbackState

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        VideoSurfaceCanvas(
            videoDimensions = playback.videoDimensions,
            aspectRatioMode = uiState.aspectRatioMode,
            zoomScale = uiState.zoomScale,
            isPlaying = playback.isPlaying,
            isAudioOnlyMode = playback.isAudioOnlyMode && !isInPipMode,
            mediaTitle = playback.currentItem?.title ?: "Audio Playback",
            onSurfaceCreated = onSurfaceCreated,
            onSurfaceDisposed = onSurfaceDisposed,
        )

        SubtitleOverlay(
            cues = playback.activeSubtitleCues,
            subtitlesEnabled = playback.subtitlesEnabled,
            style = uiState.subtitleStyle,
        )

        if (canAcceptGestures(playback, isInPipMode)) {
            PlayerGestureLayer(
                isLocked = uiState.isLocked,
                gestures = uiState.gesturePreferences,
                currentPositionMs = playback.positionMs,
                durationMs = playback.durationMs,
                currentZoomScale = uiState.zoomScale,
                currentBrightness = currentBrightness,
                currentVolumeFraction = currentVolumeFraction,
                onEvent = onEvent,
                onBrightnessChange = onBrightnessChange,
                onVolumeChange = onVolumeChange,
            )
        }

        PlayerOverlays(
            uiState = uiState,
            isInPipMode = isInPipMode,
            onEvent = onEvent,
            onBack = onBack,
        )
    }

    if (!isInPipMode) {
        PlayerActiveSheet(
            uiState = uiState,
            onEvent = onEvent,
            onPickExternalSubtitle = onPickExternalSubtitle,
            onRotateScreen = onRotateScreen,
            onEnterPip = onEnterPip,
        )
    }
}

@Composable
private fun BoxScope.PlayerOverlays(
    uiState: PlayerUiState,
    isInPipMode: Boolean,
    onEvent: (PlayerUiEvent) -> Unit,
    onBack: () -> Unit,
) {
    val playback = uiState.playbackState

    if (shouldShowEmptyState(playback, isInPipMode)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(ZyroTheme.spacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            ZyroEmptyState(
                icon = ZyroIcons.Play,
                title = "No video loaded",
                description = "Select a local video from Home or open a file to begin playback.",
                actionLabel = "Go Back",
                onActionClick = onBack,
            )
        }
    }

    AnimatedVisibility(
        visible = shouldShowControls(uiState, isInPipMode),
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        PlayerControlsOverlay(
            uiState = uiState,
            onEvent = onEvent,
            onBack = onBack,
        )
    }

    if (!isInPipMode) {
        uiState.hudFeedback?.let { feedback ->
            PlayerHudBanner(
                feedback = feedback,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 72.dp),
            )
        }
    }

    playback.error?.let { error ->
        PlayerErrorOverlay(
            error = error,
            onRetry = { onEvent(PlayerUiEvent.OnRetryClicked) },
            onBack = {
                onEvent(PlayerUiEvent.OnDismissError)
                onBack()
            },
        )
    }
}

private fun canAcceptGestures(playback: PlaybackState, isInPipMode: Boolean): Boolean =
    !isInPipMode && playback.currentItem != null && playback.error == null

private fun shouldShowEmptyState(playback: PlaybackState, isInPipMode: Boolean): Boolean =
    !isInPipMode && playback.currentItem == null && playback.error == null && !playback.isLoading

private fun shouldShowControls(uiState: PlayerUiState, isInPipMode: Boolean): Boolean {
    val playback = uiState.playbackState
    return !isInPipMode &&
        uiState.areControlsVisible &&
        playback.error == null &&
        playback.currentItem != null
}

@Composable
private fun PlayerHudBanner(
    feedback: PlayerHudFeedback,
    modifier: Modifier = Modifier,
) {
    val label = when (feedback) {
        is PlayerHudFeedback.SeekPreview -> {
            val sign = if (feedback.deltaMs >= 0) "+" else "-"
            val absSec = kotlin.math.abs(feedback.deltaMs / MILLIS_PER_SECOND)
            "${TimeFormatter.formatDuration(feedback.positionMs)} ($sign${absSec}s)"
        }
        is PlayerHudFeedback.Brightness ->
            "Brightness ${(feedback.fraction * PERCENT_MULTIPLIER).roundToInt()}%"
        is PlayerHudFeedback.Volume ->
            "Volume ${(feedback.fraction * PERCENT_MULTIPLIER).roundToInt()}%"
        is PlayerHudFeedback.SpeedBoost -> "${feedback.speed}x Speed"
        is PlayerHudFeedback.Message -> feedback.text
    }

    Box(
        modifier = modifier
            .background(
                color = Color.Black.copy(alpha = HUD_ALPHA),
                shape = ZyroTheme.shapes.full,
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.25f),
                shape = ZyroTheme.shapes.full,
            )
            .padding(horizontal = ZyroTheme.spacing.lg, vertical = ZyroTheme.spacing.sm),
    ) {
        Text(
            text = label,
            style = ZyroTheme.typography.label,
            color = Color.White,
        )
    }
}

@Composable
private fun PlayerActiveSheet(
    uiState: PlayerUiState,
    onEvent: (PlayerUiEvent) -> Unit,
    onPickExternalSubtitle: () -> Unit,
    onRotateScreen: () -> Unit,
    onEnterPip: () -> Unit,
) {
    val playback = uiState.playbackState
    when (uiState.activeSheet) {
        PlayerSheet.SPEED -> PlaybackSpeedSheet(
            currentSpeed = playback.playbackSpeed,
            onSelectSpeed = { onEvent(PlayerUiEvent.OnSelectSpeed(it)) },
            onDismiss = { onEvent(PlayerUiEvent.OnDismissSheet) },
        )
        PlayerSheet.QUEUE -> PlaybackQueueSheet(
            queue = playback.queue,
            currentIndex = playback.currentIndex,
            onSelectItem = { onEvent(PlayerUiEvent.OnSelectQueueItem(it)) },
            onRemoveItem = { onEvent(PlayerUiEvent.OnRemoveQueueItem(it)) },
            onDismiss = { onEvent(PlayerUiEvent.OnDismissSheet) },
        )
        PlayerSheet.AUDIO -> AudioTrackSheet(
            tracks = playback.audioTracks,
            onSelectTrack = { group, track ->
                onEvent(PlayerUiEvent.OnSelectAudioTrack(group, track))
            },
            onDismiss = { onEvent(PlayerUiEvent.OnDismissSheet) },
        )
        PlayerSheet.SUBTITLES -> SubtitleSheet(
            tracks = playback.subtitleTracks,
            subtitlesEnabled = playback.subtitlesEnabled,
            syncOffsetMs = playback.subtitleSyncOffsetMs,
            style = uiState.subtitleStyle,
            onToggleEnabled = { onEvent(PlayerUiEvent.OnSetSubtitlesEnabled(it)) },
            onSelectTrack = { group, track ->
                onEvent(PlayerUiEvent.OnSelectSubtitleTrack(group, track))
            },
            onPickExternalSubtitle = onPickExternalSubtitle,
            onSyncOffsetChanged = { onEvent(PlayerUiEvent.OnSubtitleSyncOffsetChanged(it)) },
            onFontSizeChanged = { onEvent(PlayerUiEvent.OnSetSubtitleFontSize(it)) },
            onDismiss = { onEvent(PlayerUiEvent.OnDismissSheet) },
        )
        PlayerSheet.MORE -> MorePlaybackOptionsSheet(
            aspectRatioMode = uiState.aspectRatioMode,
            isAudioOnlyMode = playback.isAudioOnlyMode,
            sleepTimerRemainingMs = playback.sleepTimerRemainingMs,
            abRepeat = playback.abRepeat,
            onSelectAspectRatio = { onEvent(PlayerUiEvent.OnSelectAspectRatio(it)) },
            onToggleAudioOnly = { onEvent(PlayerUiEvent.OnSetAudioOnlyMode(it)) },
            onSetSleepTimer = { onEvent(PlayerUiEvent.OnSetSleepTimer(it)) },
            onSetPointA = { onEvent(PlayerUiEvent.OnSetAbRepeatA) },
            onSetPointB = { onEvent(PlayerUiEvent.OnSetAbRepeatB) },
            onClearAbRepeat = { onEvent(PlayerUiEvent.OnClearAbRepeat) },
            onRotateScreen = onRotateScreen,
            onEnterPip = {
                onEvent(PlayerUiEvent.OnDismissSheet)
                onEnterPip()
            },
            onDismiss = { onEvent(PlayerUiEvent.OnDismissSheet) },
        )
        PlayerSheet.NONE -> Unit
    }
}
