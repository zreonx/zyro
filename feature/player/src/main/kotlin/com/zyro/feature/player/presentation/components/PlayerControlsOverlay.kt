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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.feature.player.presentation.PlayerSheet
import com.zyro.feature.player.presentation.PlayerUiEvent
import com.zyro.feature.player.presentation.PlayerUiState
import com.zyro.playback.api.RepeatMode
import java.util.Locale

private const val TOP_SCRIM_ALPHA = 0.78f
private const val MID_WASH_ALPHA = 0.16f
private const val BOTTOM_SCRIM_ALPHA = 0.88f
private const val GLASS_BG_ALPHA = 0.36f
private const val GLASS_BORDER_ALPHA = 0.16f
private const val SUBTLE_WHITE_ALPHA = 0.72f
private const val DISABLED_ALPHA = 0.38f
private const val ACTIVE_PILL_BG_ALPHA = 0.22f
private const val LOCKED_PILL_BG_ALPHA = 0.68f
private const val MILLIS_PER_MINUTE = 60_000L
private const val ZOOM_ACTIVE_THRESHOLD = 1.02f
private const val TRANSPORT_CENTER_SIZE_DP = 68
private const val TRANSPORT_SIDE_SIZE_DP = 48
private const val GLASS_BUTTON_SIZE_DP = 40
private const val ACTION_ICON_SIZE_DP = 20

@Composable
fun PlayerControlsOverlay(
    uiState: PlayerUiState,
    onEvent: (PlayerUiEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playback = uiState.playbackState
    val title = playback.currentItem?.title ?: "No video selected"
    val queueLabel = buildMetadataLine(uiState)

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
        // Cinematic top & bottom gradient vignettes keep video vivid while maximizing text legibility.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(148.dp)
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
                .height(212.dp)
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
            PlayerTopControls(
                title = title,
                subtitle = queueLabel,
                isBackgroundPlaybackEnabled = playback.isBackgroundPlaybackEnabled,
                onBack = onBack,
                onToggleLock = { onEvent(PlayerUiEvent.OnToggleLock) },
                onToggleBackgroundPlayback = {
                    onEvent(PlayerUiEvent.OnToggleBackgroundPlayback)
                },
                onOpenQueue = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.QUEUE)) },
                onOpenMore = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.MORE)) },
                modifier = Modifier.align(Alignment.TopCenter),
            )

            PlayerCenterControls(
                isPlaying = playback.isPlaying,
                isLoading = playback.isLoading,
                hasMedia = playback.currentItem != null,
                onRewind = { onEvent(PlayerUiEvent.OnRewindClicked) },
                onPlayPause = { onEvent(PlayerUiEvent.OnPlayPauseClicked) },
                onForward = { onEvent(PlayerUiEvent.OnForwardClicked) },
                modifier = Modifier.align(Alignment.Center),
            )

            PlayerBottomTimelineAndActions(
                displayedPositionMs = uiState.displayedPositionMs,
                bufferedPositionMs = playback.bufferedPositionMs,
                durationMs = playback.durationMs,
                abRepeat = playback.abRepeat,
                playbackSpeed = playback.playbackSpeed,
                repeatMode = playback.repeatMode,
                subtitlesEnabled = playback.subtitlesEnabled && playback.subtitleTracks.isNotEmpty(),
                hasPrevious = playback.hasPrevious,
                hasNext = playback.hasNext,
                onEvent = onEvent,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

private fun buildMetadataLine(uiState: PlayerUiState): String {
    val playback = uiState.playbackState
    val parts = mutableListOf<String>()
    if (playback.queue.isNotEmpty() && playback.currentIndex >= 0) {
        parts += "${playback.currentIndex + 1} / ${playback.queue.size}"
    } else {
        parts += playback.status.name.lowercase(Locale.US).replaceFirstChar { it.uppercase() }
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
        contentAlignment = Alignment.TopStart,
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
private fun PlayerTopControls(
    title: String,
    subtitle: String,
    isBackgroundPlaybackEnabled: Boolean,
    onBack: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleBackgroundPlayback: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier.fillMaxWidth(),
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

        BackgroundPlayChip(
            enabled = isBackgroundPlaybackEnabled,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleBackgroundPlayback()
            },
        )

        IconButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleLock()
            },
            modifier = Modifier.semantics { contentDescription = "Lock screen" },
        ) {
            Icon(
                imageVector = ZyroIcons.Lock,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
            )
        }

        IconButton(
            onClick = onOpenQueue,
            modifier = Modifier.semantics { contentDescription = "Open playback queue" },
        ) {
            Icon(
                imageVector = ZyroIcons.QueueList,
                contentDescription = null,
                tint = Color.White,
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
private fun GlassIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(GLASS_BUTTON_SIZE_DP.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = GLASS_BG_ALPHA))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = GLASS_BORDER_ALPHA),
                shape = CircleShape,
            )
            .clickable(onClick = onClick)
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
private fun BackgroundPlayChip(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (enabled) {
        ZyroTheme.colors.accent
    } else {
        Color.Black.copy(alpha = GLASS_BG_ALPHA)
    }
    val contentColor = if (enabled) ZyroTheme.colors.onAccent else Color.White

    Row(
        modifier = Modifier
            .clip(ZyroTheme.shapes.full)
            .background(containerColor)
            .border(
                width = 1.dp,
                color = if (enabled) {
                    ZyroTheme.colors.accent
                } else {
                    Color.White.copy(alpha = GLASS_BORDER_ALPHA)
                },
                shape = ZyroTheme.shapes.full,
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = ZyroTheme.spacing.md,
                vertical = ZyroTheme.spacing.xs,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
    ) {
        Icon(
            imageVector = ZyroIcons.Headphones,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = if (enabled) "BG On" else "BG Off",
            style = ZyroTheme.typography.caption,
            color = contentColor,
        )
    }
}

@Composable
private fun PlayerCenterControls(
    isPlaying: Boolean,
    isLoading: Boolean,
    hasMedia: Boolean,
    onRewind: () -> Unit,
    onPlayPause: () -> Unit,
    onForward: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.section),
    ) {
        Box(
            modifier = Modifier
                .size(TRANSPORT_SIDE_SIZE_DP.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = GLASS_BG_ALPHA))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = GLASS_BORDER_ALPHA),
                    shape = CircleShape,
                )
                .clickable(enabled = hasMedia) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRewind()
                }
                .semantics { contentDescription = "Rewind 10 seconds" },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = ZyroIcons.Replay10,
                contentDescription = null,
                tint = if (hasMedia) Color.White else Color.White.copy(alpha = DISABLED_ALPHA),
                modifier = Modifier.size(24.dp),
            )
        }

        Box(
            modifier = Modifier
                .size(TRANSPORT_CENTER_SIZE_DP.dp)
                .clip(CircleShape)
                .background(ZyroTheme.colors.accent)
                .clickable(enabled = hasMedia && !isLoading) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPlayPause()
                }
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
                        modifier = Modifier.size(26.dp),
                        color = ZyroTheme.colors.onAccent,
                        strokeWidth = 2.5.dp,
                    )
                    TransportState.PLAYING -> Icon(
                        imageVector = ZyroIcons.Pause,
                        contentDescription = null,
                        tint = ZyroTheme.colors.onAccent,
                        modifier = Modifier.size(28.dp),
                    )
                    TransportState.PAUSED -> Icon(
                        imageVector = ZyroIcons.Play,
                        contentDescription = null,
                        tint = ZyroTheme.colors.onAccent,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(TRANSPORT_SIDE_SIZE_DP.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = GLASS_BG_ALPHA))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = GLASS_BORDER_ALPHA),
                    shape = CircleShape,
                )
                .clickable(enabled = hasMedia) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onForward()
                }
                .semantics { contentDescription = "Forward 10 seconds" },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = ZyroIcons.Forward10,
                contentDescription = null,
                tint = if (hasMedia) Color.White else Color.White.copy(alpha = DISABLED_ALPHA),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

private enum class TransportState {
    LOADING,
    PLAYING,
    PAUSED,
}

@Composable
private fun PlayerBottomTimelineAndActions(
    displayedPositionMs: Long,
    bufferedPositionMs: Long,
    durationMs: Long,
    abRepeat: com.zyro.playback.api.AbRepeatRange,
    playbackSpeed: Float,
    repeatMode: RepeatMode,
    subtitlesEnabled: Boolean,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onEvent: (PlayerUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
    ) {
        CinemaTimelineScrubber(
            positionMs = displayedPositionMs,
            bufferedPositionMs = bufferedPositionMs,
            durationMs = durationMs,
            abRepeat = abRepeat,
            onScrubChanged = { pos -> onEvent(PlayerUiEvent.OnScrubChanged(pos)) },
            onScrubFinished = { onEvent(PlayerUiEvent.OnScrubFinished) },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = { onEvent(PlayerUiEvent.OnPreviousClicked) },
                enabled = hasPrevious,
                modifier = Modifier.semantics { contentDescription = "Previous video" },
            ) {
                Icon(
                    imageVector = ZyroIcons.SkipPrevious,
                    contentDescription = null,
                    tint = if (hasPrevious) Color.White else Color.White.copy(alpha = DISABLED_ALPHA),
                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                )
            }

            IconButton(
                onClick = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.AUDIO)) },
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
                onClick = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.SUBTITLES)) },
                modifier = Modifier.semantics { contentDescription = "Subtitles" },
            ) {
                Icon(
                    imageVector = ZyroIcons.Subtitles,
                    contentDescription = null,
                    tint = if (subtitlesEnabled) ZyroTheme.colors.accent else Color.White,
                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                )
            }

            Box(
                modifier = Modifier
                    .clip(ZyroTheme.shapes.full)
                    .background(Color.White.copy(alpha = ACTIVE_PILL_BG_ALPHA))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = GLASS_BORDER_ALPHA),
                        shape = ZyroTheme.shapes.full,
                    )
                    .clickable { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.SPEED)) }
                    .padding(horizontal = ZyroTheme.spacing.md, vertical = ZyroTheme.spacing.xs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = formatSpeedLabel(playbackSpeed),
                    style = ZyroTheme.typography.numeric,
                    color = Color.White,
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

            IconButton(
                onClick = { onEvent(PlayerUiEvent.OnCycleRepeatMode) },
                modifier = Modifier.semantics { contentDescription = "Repeat mode" },
            ) {
                val icon = if (repeatMode == RepeatMode.ONE) {
                    ZyroIcons.RepeatOne
                } else {
                    ZyroIcons.Repeat
                }
                val tint = if (repeatMode == RepeatMode.OFF) {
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
                onClick = { onEvent(PlayerUiEvent.OnNextClicked) },
                enabled = hasNext,
                modifier = Modifier.semantics { contentDescription = "Next video" },
            ) {
                Icon(
                    imageVector = ZyroIcons.SkipNext,
                    contentDescription = null,
                    tint = if (hasNext) Color.White else Color.White.copy(alpha = DISABLED_ALPHA),
                    modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(ZyroTheme.spacing.xs))
    }
}

private fun formatSpeedLabel(speed: Float): String =
    String.format(Locale.US, "%.2gx", speed)
