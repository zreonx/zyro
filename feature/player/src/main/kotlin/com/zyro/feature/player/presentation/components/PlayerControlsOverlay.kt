package com.zyro.feature.player.presentation.components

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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

private const val SCRIM_ALPHA = 0.56f
private const val SUBTLE_WHITE_ALPHA = 0.72f
private const val TRACK_INACTIVE_ALPHA = 0.30f

@Composable
fun PlayerControlsOverlay(
    uiState: PlayerUiState,
    onEvent: (PlayerUiEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playback = uiState.playbackState
    val title = playback.currentItem?.title ?: "No video selected"
    val queueLabel = if (playback.queue.isNotEmpty() && playback.currentIndex >= 0) {
        "${playback.currentIndex + 1} / ${playback.queue.size}"
    } else {
        playback.status.name.lowercase(Locale.US).replaceFirstChar { it.uppercase() }
    }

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
            .background(Color.Black.copy(alpha = SCRIM_ALPHA))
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
            durationMs = playback.durationMs,
            playbackSpeed = playback.playbackSpeed,
            repeatMode = playback.repeatMode,
            hasPrevious = playback.hasPrevious,
            hasNext = playback.hasNext,
            onEvent = onEvent,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun LockedOverlayPill(
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                .background(Color.Black.copy(alpha = SCRIM_ALPHA))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.25f),
                    shape = ZyroTheme.shapes.full,
                )
                .clickable(onClick = onUnlock)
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
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.semantics { contentDescription = "Navigate back" },
        ) {
            Icon(
                imageVector = ZyroIcons.ArrowBack,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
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
            onClick = onToggleBackgroundPlayback,
        )

        IconButton(
            onClick = onToggleLock,
            modifier = Modifier.semantics { contentDescription = "Lock screen" },
        ) {
            Icon(
                imageVector = ZyroIcons.Lock,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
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
                modifier = Modifier.size(20.dp),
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
                modifier = Modifier.size(20.dp),
            )
        }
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
        Color.White.copy(alpha = 0.14f)
    }
    val contentColor = if (enabled) ZyroTheme.colors.onAccent else Color.White

    Row(
        modifier = Modifier
            .clip(ZyroTheme.shapes.full)
            .background(containerColor)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.25f),
                shape = ZyroTheme.shapes.full,
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = ZyroTheme.spacing.md,
                vertical = ZyroTheme.spacing.sm,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
    ) {
        Icon(
            imageVector = ZyroIcons.Headphones,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp),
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
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xxl),
    ) {
        IconButton(
            onClick = onRewind,
            enabled = hasMedia,
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = "Rewind 10 seconds" },
        ) {
            Icon(
                imageVector = ZyroIcons.Replay10,
                contentDescription = null,
                tint = if (hasMedia) Color.White else Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(26.dp),
            )
        }

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ZyroTheme.colors.accent)
                .clickable(enabled = hasMedia && !isLoading, onClick = onPlayPause)
                .semantics {
                    contentDescription = if (isPlaying) "Pause" else "Play"
                },
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = ZyroTheme.colors.onAccent,
                    strokeWidth = 2.5.dp,
                )
            } else {
                Icon(
                    imageVector = if (isPlaying) ZyroIcons.Pause else ZyroIcons.Play,
                    contentDescription = null,
                    tint = ZyroTheme.colors.onAccent,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        IconButton(
            onClick = onForward,
            enabled = hasMedia,
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = "Forward 10 seconds" },
        ) {
            Icon(
                imageVector = ZyroIcons.Forward10,
                contentDescription = null,
                tint = if (hasMedia) Color.White else Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun PlayerBottomTimelineAndActions(
    displayedPositionMs: Long,
    durationMs: Long,
    playbackSpeed: Float,
    repeatMode: RepeatMode,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onEvent: (PlayerUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    val sliderValue = displayedPositionMs.coerceIn(0L, safeDuration).toFloat()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
        ) {
            Text(
                text = TimeFormatter.formatDuration(displayedPositionMs),
                style = ZyroTheme.typography.caption,
                color = Color.White,
            )
            Slider(
                value = sliderValue,
                onValueChange = { value ->
                    onEvent(PlayerUiEvent.OnScrubChanged(value.toLong()))
                },
                onValueChangeFinished = {
                    onEvent(PlayerUiEvent.OnScrubFinished)
                },
                valueRange = 0f..safeDuration.toFloat(),
                enabled = durationMs > 0L,
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = "Playback timeline" },
                colors = SliderDefaults.colors(
                    thumbColor = ZyroTheme.colors.accent,
                    activeTrackColor = ZyroTheme.colors.accent,
                    inactiveTrackColor = Color.White.copy(alpha = TRACK_INACTIVE_ALPHA),
                ),
            )
            Text(
                text = TimeFormatter.formatDuration(durationMs),
                style = ZyroTheme.typography.caption,
                color = Color.White.copy(alpha = SUBTLE_WHITE_ALPHA),
            )
        }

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
                    tint = if (hasPrevious) Color.White else Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp),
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
                    modifier = Modifier.size(20.dp),
                )
            }

            IconButton(
                onClick = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.SUBTITLES)) },
                modifier = Modifier.semantics { contentDescription = "Subtitles" },
            ) {
                Icon(
                    imageVector = ZyroIcons.Subtitles,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }

            TextButton(
                onClick = { onEvent(PlayerUiEvent.OnOpenSheet(PlayerSheet.SPEED)) },
            ) {
                Text(
                    text = formatSpeedLabel(playbackSpeed),
                    style = ZyroTheme.typography.label,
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
                    modifier = Modifier.size(20.dp),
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
                    modifier = Modifier.size(20.dp),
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
                    tint = if (hasNext) Color.White else Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(ZyroTheme.spacing.xs))
    }
}

private fun formatSpeedLabel(speed: Float): String =
    String.format(Locale.US, "%.2gx", speed)
