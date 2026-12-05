package com.zyro.feature.player.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.DecoderMode
import com.zyro.feature.player.presentation.PlayerSheet
import com.zyro.feature.player.presentation.PlayerUiEvent
import com.zyro.feature.player.presentation.PlayerUiState
import com.zyro.playback.api.RepeatMode
import java.util.Locale

private const val TOP_SCRIM_ALPHA = 0.82f
private const val MID_WASH_ALPHA = 0.14f
private const val BOTTOM_SCRIM_ALPHA = 0.90f
private const val GLASS_BG_ALPHA = 0.42f
private const val GLASS_BORDER_ALPHA = 0.16f
private const val SUBTLE_WHITE_ALPHA = 0.72f
private const val DISABLED_ALPHA = 0.36f
private const val LOCKED_PILL_BG_ALPHA = 0.68f
private const val MILLIS_PER_MINUTE = 60_000L
private const val ZOOM_ACTIVE_THRESHOLD = 1.02f
private const val PLAY_BUTTON_SIZE_DP = 58
private const val PLAY_ICON_SIZE_DP = 26
private const val GLASS_BUTTON_SIZE_DP = 40
private const val SIDE_BUTTON_SIZE_DP = 44
private const val ACTION_ICON_SIZE_DP = 20
private const val PILL_ICON_SIZE_DP = 14
private const val TOP_SCRIM_HEIGHT_DP = 180
private const val BOTTOM_SCRIM_HEIGHT_DP = 216

/**
 * Modernized XPlayer-inspired playback layout:
 * Top bar + quick-action pill strip, floating edge Lock/Rotate buttons,
 * and a sleek bottom timeline & symmetric transport deck.
 */
@Composable
fun PlayerControlsOverlay(
    uiState: PlayerUiState,
    onEvent: (PlayerUiEvent) -> Unit,
    onBack: () -> Unit,
    onRotateScreen: () -> Unit,
    onEnterPip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playback = uiState.playbackState
    val title = playback.currentItem?.title ?: "No video selected"
    val metadataLine = buildMetadataLine(uiState)

    if (uiState.isLocked) {
        LockedOverlayPill(
            onUnlock = { onEvent(PlayerUiEvent.OnToggleLock) },
            modifier = modifier,
        )
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = MID_WASH_ALPHA)),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(TOP_SCRIM_HEIGHT_DP.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = TOP_SCRIM_ALPHA),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(BOTTOM_SCRIM_HEIGHT_DP.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = BOTTOM_SCRIM_ALPHA),
                        ),
                    ),
                ),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(
                    horizontal = ZyroTheme.spacing.lg,
                    vertical = ZyroTheme.spacing.md,
                ),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
            ) {
                PlayerTopBar(
                    title = title,
                    subtitle = metadataLine,
                    subtitlesActive = playback.subtitlesEnabled && playback.subtitleTracks.isNotEmpty(),
                    onBack = onBack,
                    onOpenCast = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.CAST)) },
                    onOpenAudio = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.AUDIO)) },
                    onOpenSubtitles = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.SUBTITLES)) },
                    onOpenMore = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.MORE)) },
                )
                XPlayerQuickActionStrip(
                    uiState = uiState,
                    onEvent = onEvent,
                    onEnterPip = onEnterPip,
                )
            }

            // Floating XPlayer-style side controls: Lock on left, Rotate on right
            GlassIconButton(
                icon = ZyroIcons.Lock,
                description = "Lock screen",
                buttonSizeDp = SIDE_BUTTON_SIZE_DP,
                onClick = { onEvent(PlayerUiEvent.OnToggleLock) },
                modifier = Modifier.align(Alignment.CenterStart),
            )

            GlassIconButton(
                icon = ZyroIcons.RotateScreen,
                description = "Rotate screen",
                buttonSizeDp = SIDE_BUTTON_SIZE_DP,
                onClick = onRotateScreen,
                modifier = Modifier.align(Alignment.CenterEnd),
            )

            PlayerBottomDeck(
                uiState = uiState,
                onEvent = onEvent,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

private fun buildMetadataLine(uiState: PlayerUiState): String {
    val playback = uiState.playbackState
    val parts = mutableListOf<String>()
    val decoderTag = when (uiState.playerPreferences.decoderMode) {
        DecoderMode.AUTO -> "HW+"
        DecoderMode.HARDWARE_ONLY -> "HW"
        DecoderMode.SOFTWARE -> "SW"
    }
    parts += decoderTag
    if (playback.queue.isNotEmpty() && playback.currentIndex >= 0) {
        parts += "${playback.currentIndex + 1} / ${playback.queue.size}"
    }
    playback.sleepTimerRemainingMs?.let { remaining ->
        val mins = ((remaining + MILLIS_PER_MINUTE - 1L) / MILLIS_PER_MINUTE).coerceAtLeast(1L)
        parts += "Sleep ${mins}m"
    }
    if (playback.abRepeat.isActive) {
        parts += "A-B"
    }
    if (uiState.zoomScale > ZOOM_ACTIVE_THRESHOLD) {
        parts += String.format(Locale.US, "%.1fx", uiState.zoomScale)
    }
    return parts.joinToString(" • ")
}

@Composable
private fun LockedOverlayPill(
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(ZyroTheme.spacing.lg),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .clip(ZyroTheme.shapes.full)
                .background(Color.Black.copy(alpha = LOCKED_PILL_BG_ALPHA))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = GLASS_BORDER_ALPHA),
                    shape = ZyroTheme.shapes.full,
                )
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onUnlock()
                }
                .padding(horizontal = ZyroTheme.spacing.lg, vertical = ZyroTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
        ) {
            Icon(
                imageVector = ZyroIcons.Unlock,
                contentDescription = "Unlock screen",
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Locked • Tap to unlock",
                style = ZyroTheme.typography.label,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun PlayerTopBar(
    title: String,
    subtitle: String,
    subtitlesActive: Boolean,
    onBack: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenMore: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
    ) {
        GlassIconButton(
            icon = ZyroIcons.ArrowBack,
            description = "Navigate back",
            onClick = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = ZyroTheme.spacing.xs),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = ZyroTheme.typography.title,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = ZyroTheme.typography.caption,
                color = Color.White.copy(alpha = SUBTLE_WHITE_ALPHA),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        IconButton(
            onClick = onOpenCast,
            modifier = Modifier.semantics { contentDescription = "Cast to display" },
        ) {
            Icon(
                imageVector = ZyroIcons.Cast,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
            )
        }

        IconButton(
            onClick = onOpenAudio,
            modifier = Modifier.semantics { contentDescription = "Audio tracks" },
        ) {
            Icon(
                imageVector = ZyroIcons.AudioTrack,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
            )
        }

        IconButton(
            onClick = onOpenSubtitles,
            modifier = Modifier.semantics { contentDescription = "Subtitles" },
        ) {
            Icon(
                imageVector = ZyroIcons.Subtitles,
                contentDescription = null,
                tint = if (subtitlesActive) ZyroTheme.colors.accent else Color.White,
                modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
            )
        }

        IconButton(
            onClick = onOpenMore,
            modifier = Modifier.semantics { contentDescription = "More playback options" },
        ) {
            Icon(
                imageVector = ZyroIcons.MoreVert,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
            )
        }
    }
}

@Composable
private fun XPlayerQuickActionStrip(
    uiState: PlayerUiState,
    onEvent: (PlayerUiEvent) -> Unit,
    onEnterPip: () -> Unit,
) {
    val playback = uiState.playbackState
    LazyRow(
        contentPadding = PaddingValues(end = ZyroTheme.spacing.md),
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
    ) {
        item(key = "bg") {
            QuickGlassPill(
                label = if (playback.isBackgroundPlaybackEnabled) "BG On" else "BG Off",
                icon = ZyroIcons.Headphones,
                active = playback.isBackgroundPlaybackEnabled,
                onClick = { onEvent(PlayerUiEvent.OnToggleBackgroundPlayback) },
            )
        }
        item(key = "speed") {
            QuickGlassPill(
                label = formatSpeedLabel(playback.playbackSpeed),
                icon = ZyroIcons.Speed,
                active = playback.playbackSpeed != 1.0f,
                onClick = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.SPEED)) },
            )
        }
        item(key = "queue") {
            QuickGlassPill(
                label = "Queue",
                icon = ZyroIcons.QueueList,
                active = false,
                contentDescriptionOverride = "Open playback queue",
                onClick = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.QUEUE)) },
            )
        }
        item(key = "eq") {
            QuickGlassPill(
                label = "EQ",
                icon = ZyroIcons.Equalizer,
                active = uiState.equalizer.enabled,
                onClick = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.EQUALIZER)) },
            )
        }
        item(key = "enhance") {
            QuickGlassPill(
                label = "Enhance",
                icon = ZyroIcons.Sparkles,
                active = uiState.visualEnhancer.hasColorAdjustments,
                onClick = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.VISUAL_ENHANCER)) },
            )
        }
        item(key = "night") {
            QuickGlassPill(
                label = "Night",
                icon = ZyroIcons.Moon,
                active = uiState.visualEnhancer.nightModeEnabled,
                onClick = { onEvent(PlayerUiEvent.OnToggleNightMode) },
            )
        }
        item(key = "mirror") {
            QuickGlassPill(
                label = "Mirror",
                icon = ZyroIcons.FlipHorizontal,
                active = uiState.visualEnhancer.mirrorHorizontal,
                onClick = { onEvent(PlayerUiEvent.OnToggleMirror) },
            )
        }
        item(key = "mute") {
            QuickGlassPill(
                label = if (playback.isMuted) "Muted" else "Mute",
                icon = if (playback.isMuted) ZyroIcons.VolumeOff else ZyroIcons.Volume,
                active = playback.isMuted,
                onClick = { onEvent(PlayerUiEvent.OnToggleMute) },
            )
        }
        item(key = "pip") {
            QuickGlassPill(
                label = "PiP",
                icon = ZyroIcons.Pip,
                active = false,
                onClick = onEnterPip,
            )
        }
        item(key = "capture") {
            QuickGlassPill(
                label = "Capture",
                icon = ZyroIcons.Camera,
                active = false,
                onClick = { onEvent(PlayerUiEvent.OnRequestScreenshot) },
            )
        }
        item(key = "ab") {
            QuickGlassPill(
                label = "A-B",
                icon = ZyroIcons.RepeatAB,
                active = playback.abRepeat.isActive || playback.abRepeat.pointAMs != null,
                onClick = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.MORE)) },
            )
        }
    }
}

@Composable
private fun QuickGlassPill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    contentDescriptionOverride: String? = null,
) {
    val containerColor = if (active) {
        ZyroTheme.colors.accent
    } else {
        Color.Black.copy(alpha = GLASS_BG_ALPHA)
    }
    val contentColor = if (active) ZyroTheme.colors.onAccent else Color.White

    Row(
        modifier = Modifier
            .clip(ZyroTheme.shapes.full)
            .background(containerColor)
            .border(
                width = 1.dp,
                color = if (active) ZyroTheme.colors.accent else Color.White.copy(alpha = GLASS_BORDER_ALPHA),
                shape = ZyroTheme.shapes.full,
            )
            .clickable(onClick = onClick)
            .then(
                if (contentDescriptionOverride != null) {
                    Modifier.semantics { contentDescription = contentDescriptionOverride }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = ZyroTheme.spacing.md, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(PILL_ICON_SIZE_DP.dp),
        )
        Text(
            text = label,
            style = ZyroTheme.typography.caption,
            color = contentColor,
        )
    }
}

@Composable
private fun GlassIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSizeDp: Int = GLASS_BUTTON_SIZE_DP,
) {
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .size(buttonSizeDp.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = GLASS_BG_ALPHA))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = GLASS_BORDER_ALPHA),
                shape = CircleShape,
            )
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
        )
    }
}

@Composable
private fun PlayerBottomDeck(
    uiState: PlayerUiState,
    onEvent: (PlayerUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val playback = uiState.playbackState
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
    ) {
        CinemaTimelineScrubber(
            positionMs = uiState.displayedPositionMs,
            bufferedPositionMs = playback.bufferedPositionMs,
            durationMs = playback.durationMs,
            abRepeat = playback.abRepeat,
            onScrubChanged = { pos -> onEvent(PlayerUiEvent.OnScrubChanged(pos)) },
            onScrubFinished = { onEvent(PlayerUiEvent.OnScrubFinished) },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = { onEvent(PlayerUiEvent.OnCycleRepeatMode) },
                modifier = Modifier.semantics { contentDescription = "Repeat mode" },
            ) {
                val icon = if (playback.repeatMode == RepeatMode.ONE) {
                    ZyroIcons.RepeatOne
                } else {
                    ZyroIcons.Repeat
                }
                val tint = if (playback.repeatMode == RepeatMode.OFF) {
                    Color.White.copy(alpha = SUBTLE_WHITE_ALPHA)
                } else {
                    ZyroTheme.colors.accent
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                )
            }

            IconButton(
                onClick = { onEvent(PlayerUiEvent.OnPreviousClicked) },
                enabled = playback.hasPrevious,
                modifier = Modifier.semantics { contentDescription = "Previous video" },
            ) {
                Icon(
                    imageVector = ZyroIcons.SkipPrevious,
                    contentDescription = null,
                    tint = if (playback.hasPrevious) Color.White else Color.White.copy(alpha = DISABLED_ALPHA),
                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                )
            }

            IconButton(
                onClick = { onEvent(PlayerUiEvent.OnRewindClicked) },
                enabled = playback.currentItem != null,
                modifier = Modifier.semantics { contentDescription = "Rewind 10 seconds" },
            ) {
                Icon(
                    imageVector = ZyroIcons.Replay10,
                    contentDescription = null,
                    tint = if (playback.currentItem != null) {
                        Color.White
                    } else {
                        Color.White.copy(alpha = DISABLED_ALPHA)
                    },
                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                )
            }

            // Prominent centered Play/Pause button
            CenterPlayPauseButton(
                isPlaying = playback.isPlaying,
                isLoading = playback.isLoading,
                enabled = playback.currentItem != null && !playback.isLoading,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onEvent(PlayerUiEvent.OnPlayPauseClicked)
                },
            )

            IconButton(
                onClick = { onEvent(PlayerUiEvent.OnForwardClicked) },
                enabled = playback.currentItem != null,
                modifier = Modifier.semantics { contentDescription = "Forward 10 seconds" },
            ) {
                Icon(
                    imageVector = ZyroIcons.Forward10,
                    contentDescription = null,
                    tint = if (playback.currentItem != null) {
                        Color.White
                    } else {
                        Color.White.copy(alpha = DISABLED_ALPHA)
                    },
                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                )
            }

            IconButton(
                onClick = { onEvent(PlayerUiEvent.OnNextClicked) },
                enabled = playback.hasNext,
                modifier = Modifier.semantics { contentDescription = "Next video" },
            ) {
                Icon(
                    imageVector = ZyroIcons.SkipNext,
                    contentDescription = null,
                    tint = if (playback.hasNext) Color.White else Color.White.copy(alpha = DISABLED_ALPHA),
                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                )
            }

            IconButton(
                onClick = { onEvent(PlayerUiEvent.OnCycleAspectRatio) },
                modifier = Modifier.semantics { contentDescription = "Aspect ratio" },
            ) {
                Icon(
                    imageVector = ZyroIcons.AspectRatio,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(ZyroTheme.spacing.xs))
    }
}

@Composable
private fun CenterPlayPauseButton(
    isPlaying: Boolean,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(PLAY_BUTTON_SIZE_DP.dp)
            .clip(CircleShape)
            .background(ZyroTheme.colors.accent)
            .clickable(enabled = enabled, onClick = onClick)
            .semantics {
                contentDescription = if (isPlaying) "Pause" else "Play"
            },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = when {
                isLoading -> TransportState.LOADING
                isPlaying -> TransportState.PLAYING
                else -> TransportState.PAUSED
            },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "transport_state",
        ) { state ->
            when (state) {
                TransportState.LOADING -> CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = ZyroTheme.colors.onAccent,
                    strokeWidth = 2.5.dp,
                )
                TransportState.PLAYING -> Icon(
                    imageVector = ZyroIcons.Pause,
                    contentDescription = null,
                    tint = ZyroTheme.colors.onAccent,
                    modifier = Modifier.size(PLAY_ICON_SIZE_DP.dp),
                )
                TransportState.PAUSED -> Icon(
                    imageVector = ZyroIcons.Play,
                    contentDescription = null,
                    tint = ZyroTheme.colors.onAccent,
                    modifier = Modifier.size(PLAY_ICON_SIZE_DP.dp),
                )
            }
        }
    }
}

private enum class TransportState {
    LOADING,
    PLAYING,
    PAUSED,
}

private fun formatSpeedLabel(speed: Float): String =
    String.format(Locale.US, "%.2gx", speed)
