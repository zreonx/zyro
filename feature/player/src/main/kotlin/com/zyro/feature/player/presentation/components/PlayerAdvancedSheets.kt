package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.VideoAspectRatioMode
import com.zyro.playback.api.AbRepeatRange
import com.zyro.playback.api.AudioTrackInfo
import com.zyro.playback.api.SubtitleTrackInfo

private val SLEEP_PRESETS_MINUTES = listOf(15, 30, 45, 60)
private const val MILLIS_PER_MINUTE = 60_000L
private const val SYNC_RANGE_MS = 5_000f
private const val MIN_SUBTITLE_FONT_SP = 12f
private const val MAX_SUBTITLE_FONT_SP = 32f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioTrackSheet(
    tracks: List<AudioTrackInfo>,
    onSelectTrack: (groupIndex: Int, trackIndex: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZyroTheme.colors.surface,
        contentColor = ZyroTheme.colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = ZyroTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
        ) {
            Text(
                text = "Audio Tracks",
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
                modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
            )
            ZyroDivider()
            if (tracks.isEmpty()) {
                Text(
                    text = "No selectable audio tracks found in this media.",
                    style = ZyroTheme.typography.body,
                    color = ZyroTheme.colors.textSecondary,
                    modifier = Modifier.padding(ZyroTheme.spacing.lg),
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = ZyroTheme.spacing.md)) {
                    items(
                        items = tracks,
                        key = { "${it.groupIndex}_${it.trackIndex}" },
                    ) { track ->
                        ZyroListRow(
                            title = track.label,
                            subtitle = track.language,
                            trailing = if (track.isSelected) {
                                {
                                    Icon(
                                        imageVector = ZyroIcons.Check,
                                        contentDescription = "Selected",
                                        tint = ZyroTheme.colors.accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            } else {
                                null
                            },
                            onClick = { onSelectTrack(track.groupIndex, track.trackIndex) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtitleSheet(
    tracks: List<SubtitleTrackInfo>,
    subtitlesEnabled: Boolean,
    syncOffsetMs: Long,
    style: SubtitleStylePreferences,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectTrack: (groupIndex: Int, trackIndex: Int) -> Unit,
    onPickExternalSubtitle: () -> Unit,
    onSyncOffsetChanged: (Long) -> Unit,
    onFontSizeChanged: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZyroTheme.colors.surface,
        contentColor = ZyroTheme.colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = ZyroTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ZyroTheme.spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Subtitles",
                    style = ZyroTheme.typography.title,
                    color = ZyroTheme.colors.textPrimary,
                )
                OutlinedButton(onClick = onPickExternalSubtitle) {
                    Text("Load File")
                }
            }
            ZyroListRow(
                title = "Show Subtitles",
                trailing = {
                    Switch(
                        checked = subtitlesEnabled,
                        onCheckedChange = onToggleEnabled,
                    )
                },
            )
            Column(modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg)) {
                Text(
                    text = "Sync Offset: ${syncOffsetMs} ms",
                    style = ZyroTheme.typography.caption,
                    color = ZyroTheme.colors.textSecondary,
                )
                Slider(
                    value = syncOffsetMs.toFloat().coerceIn(-SYNC_RANGE_MS, SYNC_RANGE_MS),
                    onValueChange = { onSyncOffsetChanged(it.toLong()) },
                    valueRange = -SYNC_RANGE_MS..SYNC_RANGE_MS,
                )
                Text(
                    text = "Font Size: ${style.fontSizeSp.toInt()} sp",
                    style = ZyroTheme.typography.caption,
                    color = ZyroTheme.colors.textSecondary,
                )
                Slider(
                    value = style.fontSizeSp.coerceIn(MIN_SUBTITLE_FONT_SP, MAX_SUBTITLE_FONT_SP),
                    onValueChange = onFontSizeChanged,
                    valueRange = MIN_SUBTITLE_FONT_SP..MAX_SUBTITLE_FONT_SP,
                )
            }
            ZyroDivider()
            if (tracks.isEmpty()) {
                Text(
                    text = "No embedded subtitles. Tap Load File to attach .srt, .vtt, or .ass.",
                    style = ZyroTheme.typography.body,
                    color = ZyroTheme.colors.textSecondary,
                    modifier = Modifier.padding(ZyroTheme.spacing.lg),
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = ZyroTheme.spacing.md)) {
                    items(
                        items = tracks,
                        key = { "${it.groupIndex}_${it.trackIndex}" },
                    ) { track ->
                        ZyroListRow(
                            title = track.label,
                            subtitle = if (track.isExternal) "External" else track.mimeType,
                            trailing = if (track.isSelected) {
                                {
                                    Icon(
                                        imageVector = ZyroIcons.Check,
                                        contentDescription = "Selected",
                                        tint = ZyroTheme.colors.accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            } else {
                                null
                            },
                            onClick = { onSelectTrack(track.groupIndex, track.trackIndex) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorePlaybackOptionsSheet(
    aspectRatioMode: VideoAspectRatioMode,
    isAudioOnlyMode: Boolean,
    sleepTimerRemainingMs: Long?,
    abRepeat: AbRepeatRange,
    onSelectAspectRatio: (VideoAspectRatioMode) -> Unit,
    onToggleAudioOnly: (Boolean) -> Unit,
    onSetSleepTimer: (Long?) -> Unit,
    onSetPointA: () -> Unit,
    onSetPointB: () -> Unit,
    onClearAbRepeat: () -> Unit,
    onRotateScreen: () -> Unit,
    onEnterPip: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZyroTheme.colors.surface,
        contentColor = ZyroTheme.colors.textPrimary,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = ZyroTheme.spacing.xl),
        ) {
            item(key = "header") {
                Text(
                    text = "Playback Options",
                    style = ZyroTheme.typography.title,
                    color = ZyroTheme.colors.textPrimary,
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.lg,
                        vertical = ZyroTheme.spacing.sm,
                    ),
                )
            }
            item(key = "audio_only") {
                ZyroListRow(
                    title = "Audio-Only Mode",
                    subtitle = "Disable video track to save battery",
                    leadingIcon = ZyroIcons.Headphones,
                    trailing = {
                        Switch(
                            checked = isAudioOnlyMode,
                            onCheckedChange = onToggleAudioOnly,
                        )
                    },
                )
            }
            item(key = "rotate_pip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ZyroTheme.spacing.lg, vertical = ZyroTheme.spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    OutlinedButton(onClick = onRotateScreen, modifier = Modifier.weight(1f)) {
                        Text("Rotate Screen")
                    }
                    OutlinedButton(onClick = onEnterPip, modifier = Modifier.weight(1f)) {
                        Text("Picture-in-Picture")
                    }
                }
            }
            item(key = "ab_repeat") {
                val labelA = abRepeat.pointAMs?.let { TimeFormatter.formatDuration(it) } ?: "--:--"
                val labelB = abRepeat.pointBMs?.let { TimeFormatter.formatDuration(it) } ?: "--:--"
                Column(
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.lg,
                        vertical = ZyroTheme.spacing.sm,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                ) {
                    Text(
                        text = "A-B Repeat ($labelA → $labelB)",
                        style = ZyroTheme.typography.bodyLarge,
                        color = ZyroTheme.colors.textPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm)) {
                        OutlinedButton(onClick = onSetPointA) { Text("Set A") }
                        OutlinedButton(onClick = onSetPointB) { Text("Set B") }
                        TextButton(onClick = onClearAbRepeat) { Text("Clear") }
                    }
                }
            }
            item(key = "sleep_timer") {
                val timerText = sleepTimerRemainingMs?.let {
                    "Remaining: ${TimeFormatter.formatDuration(it)}"
                } ?: "Off"
                Column(
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.lg,
                        vertical = ZyroTheme.spacing.sm,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                ) {
                    Text(
                        text = "Sleep Timer ($timerText)",
                        style = ZyroTheme.typography.bodyLarge,
                        color = ZyroTheme.colors.textPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs)) {
                        TextButton(onClick = { onSetSleepTimer(null) }) { Text("Off") }
                        SLEEP_PRESETS_MINUTES.forEach { minutes ->
                            TextButton(
                                onClick = { onSetSleepTimer(minutes * MILLIS_PER_MINUTE) },
                            ) {
                                Text("${minutes}m")
                            }
                        }
                    }
                }
            }
            item(key = "aspect_header") {
                ZyroDivider()
                Text(
                    text = "Aspect Ratio",
                    style = ZyroTheme.typography.label,
                    color = ZyroTheme.colors.textSecondary,
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.lg,
                        vertical = ZyroTheme.spacing.sm,
                    ),
                )
            }
            items(VideoAspectRatioMode.entries) { mode ->
                ZyroListRow(
                    title = mode.name.replace('_', ' '),
                    trailing = if (mode == aspectRatioMode) {
                        {
                            Icon(
                                imageVector = ZyroIcons.Check,
                                contentDescription = "Selected",
                                tint = ZyroTheme.colors.accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = { onSelectAspectRatio(mode) },
                )
            }
        }
    }
}
