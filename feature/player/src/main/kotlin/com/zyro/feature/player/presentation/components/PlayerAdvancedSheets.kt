package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
private const val TILE_ICON_SIZE_DP = 20
private const val PREVIEW_SURFACE_HEX = 0xFF10131C

@Composable
fun AudioTrackSheet(
    tracks: List<AudioTrackInfo>,
    onSelectTrack: (groupIndex: Int, trackIndex: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = ZyroTheme.strings.audioTracks,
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
            title = ZyroTheme.strings.subtitles,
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
    onOpenProperties: () -> Unit = {},
) {
    val strings = ZyroTheme.strings
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = ZyroTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
        ) {
            item(key = "header") {
                ZyroSheetHeader(title = strings.moreOptions)
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            }
            item(key = "quick_tiles") {
                QuickOptionTileGrid(
                    isAudioOnlyMode = isAudioOnlyMode,
                    audioOnlyLabel = strings.audioOnlyMode,
                    rotateLabel = strings.rotate,
                    pipLabel = strings.pip,
                    propertiesLabel = strings.properties,
                    onToggleAudioOnly = { onToggleAudioOnly(!isAudioOnlyMode) },
                    onRotateScreen = onRotateScreen,
                    onEnterPip = onEnterPip,
                    onOpenProperties = onOpenProperties,
                )
            }
            item(key = "decoder_mode") {
                Column(
                    modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Text(
                        text = strings.decoderEngine,
                        style = ZyroTheme.typography.label,
                        color = ZyroTheme.colors.textSecondary,
                    )
                    ZyroSegmentedSelector(
                        options = DecoderMode.entries,
                        selectedOption = decoderMode,
                        optionLabel = { it.displayName },
                        onOptionSelected = onSelectDecoderMode,
                    )
                }
            }
            item(key = "aspect_ratio") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Text(
                        text = strings.aspectRatio,
                        style = ZyroTheme.typography.label,
                        color = ZyroTheme.colors.textSecondary,
                        modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = ZyroTheme.spacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                    ) {
                        items(items = VideoAspectRatioMode.entries, key = { it.name }) { mode ->
                            ZyroFilterPill(
                                label = formatAspectRatioLabel(mode),
                                selected = mode == aspectRatioMode,
                                onClick = { onSelectAspectRatio(mode) },
                            )
                        }
                    }
                }
            }
            item(key = "sleep_timer") {
                val timerText = sleepTimerRemainingMs?.let {
                    TimeFormatter.formatDuration(it)
                } ?: strings.off
                Column(
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ZyroTheme.spacing.lg),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.sleepTimer,
                            style = ZyroTheme.typography.label,
                            color = ZyroTheme.colors.textSecondary,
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
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = ZyroTheme.spacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                    ) {
                        item(key = "sleep_off") {
                            ZyroFilterPill(
                                label = strings.off,
                                selected = sleepTimerRemainingMs == null,
                                onClick = { onSetSleepTimer(null) },
                            )
                        }
                        items(items = SLEEP_PRESETS_MINUTES, key = { it }) { minutes ->
                            ZyroFilterPill(
                                label = "${minutes}m",
                                selected = false,
                                onClick = { onSetSleepTimer(minutes * MILLIS_PER_MINUTE) },
                            )
                        }
                    }
                }
            }
            item(key = "ab_repeat") {
                val labelA = abRepeat.pointAMs?.let { TimeFormatter.formatDuration(it) } ?: "--:--"
                val labelB = abRepeat.pointBMs?.let { TimeFormatter.formatDuration(it) } ?: "--:--"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ZyroTheme.spacing.lg),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "A-B Repeat",
                            style = ZyroTheme.typography.label,
                            color = ZyroTheme.colors.textSecondary,
                        )
                        Text(
                            text = "$labelA → $labelB",
                            style = ZyroTheme.typography.numeric,
                            color = ZyroTheme.colors.textPrimary,
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs)) {
                        ZyroFilterPill(
                            label = "A",
                            selected = abRepeat.pointAMs != null,
                            onClick = onSetPointA,
                        )
                        ZyroFilterPill(
                            label = "B",
                            selected = abRepeat.pointBMs != null,
                            onClick = onSetPointB,
                        )
                        TextButton(onClick = onClearAbRepeat) {
                            Text(
                                text = strings.clear,
                                style = ZyroTheme.typography.label,
                                color = ZyroTheme.colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickOptionTileGrid(
    isAudioOnlyMode: Boolean,
    audioOnlyLabel: String,
    rotateLabel: String,
    pipLabel: String,
    propertiesLabel: String,
    onToggleAudioOnly: () -> Unit,
    onRotateScreen: () -> Unit,
    onEnterPip: () -> Unit,
    onOpenProperties: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ZyroTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
        ) {
            OptionActionTile(
                icon = ZyroIcons.Headphones,
                label = audioOnlyLabel,
                active = isAudioOnlyMode,
                onClick = onToggleAudioOnly,
                modifier = Modifier.weight(1f),
            )
            OptionActionTile(
                icon = ZyroIcons.RotateScreen,
                label = rotateLabel,
                active = false,
                onClick = onRotateScreen,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
        ) {
            OptionActionTile(
                icon = ZyroIcons.Pip,
                label = pipLabel,
                active = false,
                onClick = onEnterPip,
                modifier = Modifier.weight(1f),
            )
            OptionActionTile(
                icon = ZyroIcons.Info,
                label = propertiesLabel,
                active = false,
                onClick = onOpenProperties,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun OptionActionTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (active) ZyroTheme.colors.accentContainer else ZyroTheme.colors.surfaceSubtle
    val borderColor = if (active) ZyroTheme.colors.accent else ZyroTheme.colors.borderSubtle
    val tint = if (active) ZyroTheme.colors.accent else ZyroTheme.colors.textPrimary

    Row(
        modifier = modifier
            .clip(ZyroTheme.shapes.md)
            .background(bgColor)
            .border(
                width = ZyroTheme.dimens.borderHairline,
                color = borderColor,
                shape = ZyroTheme.shapes.md,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = ZyroTheme.spacing.md, vertical = ZyroTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(TILE_ICON_SIZE_DP.dp),
        )
        Spacer(modifier = Modifier.width(ZyroTheme.spacing.sm))
        Text(
            text = label,
            style = ZyroTheme.typography.label,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatAspectRatioLabel(mode: VideoAspectRatioMode): String = when (mode) {
    VideoAspectRatioMode.FIT -> "Fit"
    VideoAspectRatioMode.FILL -> "Fill"
    VideoAspectRatioMode.ZOOM -> "Crop"
    VideoAspectRatioMode.RATIO_16_9 -> "16:9"
    VideoAspectRatioMode.RATIO_4_3 -> "4:3"
    VideoAspectRatioMode.ORIGINAL -> "Original"
}
