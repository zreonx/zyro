package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroFilterPill
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroModalBottomSheet
import com.zyro.core.designsystem.component.ZyroSecondaryButton
import com.zyro.core.designsystem.component.ZyroSegmentedSelector
import com.zyro.core.designsystem.component.ZyroSheetHeader
import com.zyro.core.designsystem.component.ZyroSwitch
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.DecoderMode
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
private const val CHECK_ICON_SIZE_DP = 18
private const val ACTION_ICON_SIZE_DP = 16
private const val PREVIEW_SURFACE_HEX = 0xFF10131C

@Composable
fun AudioTrackSheet(
    tracks: List<AudioTrackInfo>,
    onSelectTrack: (groupIndex: Int, trackIndex: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = "Audio Tracks",
            subtitle = if (tracks.isEmpty()) "No alternate tracks" else "${tracks.size} available",
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        if (tracks.isEmpty()) {
            Text(
                text = "No selectable audio tracks found in this media.",
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textSecondary,
                modifier = Modifier.padding(ZyroTheme.spacing.xl),
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(vertical = ZyroTheme.spacing.xs)) {
                items(
                    items = tracks,
                    key = { "${it.groupIndex}_${it.trackIndex}" },
                ) { track ->
                    ZyroListRow(
                        title = track.label,
                        subtitle = track.language,
                        modifier = Modifier.background(
                            if (track.isSelected) ZyroTheme.colors.accentContainer else Color.Transparent,
                        ),
                        trailing = if (track.isSelected) {
                            {
                                Icon(
                                    imageVector = ZyroIcons.Check,
                                    contentDescription = "Selected",
                                    tint = ZyroTheme.colors.accent,
                                    modifier = Modifier.size(CHECK_ICON_SIZE_DP.dp),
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
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = "Subtitles",
            trailing = {
                ZyroSecondaryButton(onClick = onPickExternalSubtitle) {
                    Text(
                        text = "Load File",
                        style = ZyroTheme.typography.label,
                    )
                }
            },
        )
        ZyroListRow(
            title = "Show Subtitles",
            trailing = {
                ZyroSwitch(
                    checked = subtitlesEnabled,
                    onCheckedChange = onToggleEnabled,
                )
            },
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ZyroTheme.spacing.xl, vertical = ZyroTheme.spacing.xs)
                .clip(ZyroTheme.shapes.md)
                .background(Color(PREVIEW_SURFACE_HEX))
                .border(
                    width = ZyroTheme.dimens.borderHairline,
                    color = ZyroTheme.colors.borderSubtle,
                    shape = ZyroTheme.shapes.md,
                )
                .padding(vertical = ZyroTheme.spacing.md, horizontal = ZyroTheme.spacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = Color.Black.copy(alpha = style.backgroundAlpha.coerceIn(0f, 1f)),
                        shape = ZyroTheme.shapes.sm,
                    )
                    .padding(horizontal = ZyroTheme.spacing.md, vertical = ZyroTheme.spacing.xs),
            ) {
                Text(
                    text = "Sample subtitle preview",
                    color = Color(style.textColorArgb.toInt()),
                    fontSize = style.fontSizeSp.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Column(
            modifier = Modifier.padding(
                horizontal = ZyroTheme.spacing.xl,
                vertical = ZyroTheme.spacing.sm,
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Sync Offset",
                    style = ZyroTheme.typography.caption,
                    color = ZyroTheme.colors.textSecondary,
                )
                Text(
                    text = "${syncOffsetMs} ms",
                    style = ZyroTheme.typography.numeric,
                    color = ZyroTheme.colors.textPrimary,
                )
            }
            Slider(
                value = syncOffsetMs.toFloat().coerceIn(-SYNC_RANGE_MS, SYNC_RANGE_MS),
                onValueChange = { onSyncOffsetChanged(it.toLong()) },
                valueRange = -SYNC_RANGE_MS..SYNC_RANGE_MS,
                colors = SliderDefaults.colors(
                    thumbColor = ZyroTheme.colors.accent,
                    activeTrackColor = ZyroTheme.colors.accent,
                    inactiveTrackColor = ZyroTheme.colors.border,
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Font Size",
                    style = ZyroTheme.typography.caption,
                    color = ZyroTheme.colors.textSecondary,
                )
                Text(
                    text = "${style.fontSizeSp.toInt()} sp",
                    style = ZyroTheme.typography.numeric,
                    color = ZyroTheme.colors.textPrimary,
                )
            }
            Slider(
                value = style.fontSizeSp.coerceIn(MIN_SUBTITLE_FONT_SP, MAX_SUBTITLE_FONT_SP),
                onValueChange = onFontSizeChanged,
                valueRange = MIN_SUBTITLE_FONT_SP..MAX_SUBTITLE_FONT_SP,
                colors = SliderDefaults.colors(
                    thumbColor = ZyroTheme.colors.accent,
                    activeTrackColor = ZyroTheme.colors.accent,
                    inactiveTrackColor = ZyroTheme.colors.border,
                ),
            )
        }
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        if (tracks.isEmpty()) {
            Text(
                text = "No embedded subtitles. Tap Load File to attach .srt, .vtt, or .ass.",
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textSecondary,
                modifier = Modifier.padding(ZyroTheme.spacing.xl),
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(vertical = ZyroTheme.spacing.xs)) {
                items(
                    items = tracks,
                    key = { "${it.groupIndex}_${it.trackIndex}" },
                ) { track ->
                    ZyroListRow(
                        title = track.label,
                        subtitle = if (track.isExternal) "External" else track.mimeType,
                        modifier = Modifier.background(
                            if (track.isSelected) ZyroTheme.colors.accentContainer else Color.Transparent,
                        ),
                        trailing = if (track.isSelected) {
                            {
                                Icon(
                                    imageVector = ZyroIcons.Check,
                                    contentDescription = "Selected",
                                    tint = ZyroTheme.colors.accent,
                                    modifier = Modifier.size(CHECK_ICON_SIZE_DP.dp),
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MorePlaybackOptionsSheet(
    aspectRatioMode: VideoAspectRatioMode,
    decoderMode: DecoderMode,
    isAudioOnlyMode: Boolean,
    sleepTimerRemainingMs: Long?,
    abRepeat: AbRepeatRange,
    onSelectAspectRatio: (VideoAspectRatioMode) -> Unit,
    onSelectDecoderMode: (DecoderMode) -> Unit,
    onToggleAudioOnly: (Boolean) -> Unit,
    onSetSleepTimer: (Long?) -> Unit,
    onSetPointA: () -> Unit,
    onSetPointB: () -> Unit,
    onClearAbRepeat: () -> Unit,
    onRotateScreen: () -> Unit,
    onEnterPip: () -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = ZyroTheme.spacing.sm),
        ) {
            item(key = "header") {
                ZyroSheetHeader(
                    title = "Playback Options",
                    subtitle = "Display, sleep timer, A-B loop, and aspect ratio",
                )
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            }
            item(key = "audio_only") {
                ZyroListRow(
                    title = "Audio-Only Mode",
                    subtitle = "Disable video track to save battery",
                    leadingIcon = ZyroIcons.Headphones,
                    trailing = {
                        ZyroSwitch(
                            checked = isAudioOnlyMode,
                            onCheckedChange = onToggleAudioOnly,
                        )
                    },
                )
            }
            item(key = "decoder_mode") {
                Column(
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.lg,
                        vertical = ZyroTheme.spacing.sm,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Text(
                        text = "Decoder Engine",
                        style = ZyroTheme.typography.bodyLarge,
                        color = ZyroTheme.colors.textPrimary,
                    )
                    ZyroSegmentedSelector(
                        options = DecoderMode.entries,
                        selectedOption = decoderMode,
                        optionLabel = { it.displayName },
                        onOptionSelected = onSelectDecoderMode,
                    )
                }
            }
            item(key = "rotate_pip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ZyroTheme.spacing.lg, vertical = ZyroTheme.spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    ZyroSecondaryButton(onClick = onRotateScreen, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = ZyroIcons.RotateScreen,
                            contentDescription = null,
                            modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                        )
                        Spacer(modifier = Modifier.width(ZyroTheme.spacing.sm))
                        Text("Rotate", style = ZyroTheme.typography.label)
                    }
                    ZyroSecondaryButton(onClick = onEnterPip, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = ZyroIcons.Pip,
                            contentDescription = null,
                            modifier = Modifier.size(ACTION_ICON_SIZE_DP.dp),
                        )
                        Spacer(modifier = Modifier.width(ZyroTheme.spacing.sm))
                        Text("PiP", style = ZyroTheme.typography.label)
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
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "A-B Repeat",
                            style = ZyroTheme.typography.bodyLarge,
                            color = ZyroTheme.colors.textPrimary,
                        )
                        Text(
                            text = "$labelA → $labelB",
                            style = ZyroTheme.typography.numeric,
                            color = ZyroTheme.colors.textSecondary,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm)) {
                        ZyroFilterPill(
                            label = "Set A",
                            selected = abRepeat.pointAMs != null,
                            onClick = onSetPointA,
                        )
                        ZyroFilterPill(
                            label = "Set B",
                            selected = abRepeat.pointBMs != null,
                            onClick = onSetPointB,
                        )
                        TextButton(onClick = onClearAbRepeat) {
                            Text(
                                text = "Clear",
                                style = ZyroTheme.typography.label,
                                color = ZyroTheme.colors.textSecondary,
                            )
                        }
                    }
                }
            }
            item(key = "sleep_timer") {
                val timerText = sleepTimerRemainingMs?.let {
                    TimeFormatter.formatDuration(it)
                } ?: "Off"
                Column(
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.lg,
                        vertical = ZyroTheme.spacing.sm,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Sleep Timer",
                            style = ZyroTheme.typography.bodyLarge,
                            color = ZyroTheme.colors.textPrimary,
                        )
                        Text(
                            text = timerText,
                            style = ZyroTheme.typography.numeric,
                            color = if (sleepTimerRemainingMs != null) {
                                ZyroTheme.colors.accent
                            } else {
                                ZyroTheme.colors.textSecondary
                            },
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                    ) {
                        ZyroFilterPill(
                            label = "Off",
                            selected = sleepTimerRemainingMs == null,
                            onClick = { onSetSleepTimer(null) },
                        )
                        SLEEP_PRESETS_MINUTES.forEach { minutes ->
                            ZyroFilterPill(
                                label = "${minutes}m",
                                selected = false,
                                onClick = { onSetSleepTimer(minutes * MILLIS_PER_MINUTE) },
                            )
                        }
                    }
                }
            }
            item(key = "aspect_header") {
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
                Text(
                    text = "ASPECT RATIO",
                    style = ZyroTheme.typography.overline,
                    color = ZyroTheme.colors.textTertiary,
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.lg,
                        vertical = ZyroTheme.spacing.md,
                    ),
                )
            }
            items(VideoAspectRatioMode.entries) { mode ->
                ZyroListRow(
                    title = formatAspectRatioLabel(mode),
                    modifier = Modifier.background(
                        if (mode == aspectRatioMode) ZyroTheme.colors.accentContainer else Color.Transparent,
                    ),
                    trailing = if (mode == aspectRatioMode) {
                        {
                            Icon(
                                imageVector = ZyroIcons.Check,
                                contentDescription = "Selected",
                                tint = ZyroTheme.colors.accent,
                                modifier = Modifier.size(CHECK_ICON_SIZE_DP.dp),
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

private fun formatAspectRatioLabel(mode: VideoAspectRatioMode): String = when (mode) {
    VideoAspectRatioMode.FIT -> "Fit Screen"
    VideoAspectRatioMode.FILL -> "Fill Screen"
    VideoAspectRatioMode.ZOOM -> "Crop to Fill"
    VideoAspectRatioMode.RATIO_16_9 -> "16 : 9"
    VideoAspectRatioMode.RATIO_4_3 -> "4 : 3"
    VideoAspectRatioMode.ORIGINAL -> "Original"
}
