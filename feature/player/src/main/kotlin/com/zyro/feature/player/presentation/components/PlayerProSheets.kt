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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroFilterPill
import com.zyro.core.designsystem.component.ZyroIconBadge
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroModalBottomSheet
import com.zyro.core.designsystem.component.ZyroPrimaryButton
import com.zyro.core.designsystem.component.ZyroSheetHeader
import com.zyro.core.designsystem.component.ZyroSwitch
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.EqualizerPreset
import com.zyro.core.model.VisualEnhancerPreferences
import com.zyro.core.model.VisualEnhancerPreset
import com.zyro.feature.player.presentation.PlayerUiState
import java.util.Locale

private val EQ_BAND_LABELS = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")
private const val MIN_EQ_DB = -12f
private const val MAX_EQ_DB = 12f
private const val MAX_BASS_STRENGTH = 1000f
private const val MAX_VOLUME_BOOST = 100f
private const val BASE_VOLUME_PERCENT = 100
private const val MIN_CONTRAST = 0.6f
private const val MAX_CONTRAST = 1.5f
private const val MIN_SATURATION = 0.0f
private const val MAX_SATURATION = 2.0f
private const val MIN_WARMTH = -0.4f
private const val MAX_WARMTH = 0.4f
private const val PERCENT_MULTIPLIER = 100
private const val BADGE_SIZE_DP = 40
private const val BUTTON_ICON_DP = 16
private const val SWATCH_DOT_SIZE_DP = 10
private const val PRESET_CHIP_VPAD_DP = 8

/**
 * 5-band Equalizer, Bass Boost, and Volume Boost sheet wired to Android AudioFX.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EqualizerSheet(
    prefs: EqualizerPreferences,
    onUpdate: ((EqualizerPreferences) -> EqualizerPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = ZyroTheme.spacing.sm),
        ) {
            item(key = "header") {
                ZyroSheetHeader(
                    title = "Equalizer & Sound Boost",
                    subtitle = "5-band DSP • Bass Boost • Volume Gain",
                    trailing = {
                        TextButton(
                            onClick = { onUpdate { EqualizerPreferences(enabled = it.enabled) } },
                        ) {
                            Text("Reset", style = ZyroTheme.typography.label)
                        }
                    },
                )
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            }
            item(key = "enable") {
                ZyroListRow(
                    title = "Enable Equalizer",
                    subtitle = "Apply preset curves & audio boost",
                    leadingIcon = ZyroIcons.Equalizer,
                    trailing = {
                        ZyroSwitch(
                            checked = prefs.enabled,
                            onCheckedChange = { enabled ->
                                onUpdate { it.copy(enabled = enabled) }
                            },
                        )
                    },
                )
            }
            item(key = "presets") {
                FlowRow(
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.lg,
                        vertical = ZyroTheme.spacing.sm,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    EqualizerPreset.entries.filter { it != EqualizerPreset.CUSTOM }.forEach { preset ->
                        ZyroFilterPill(
                            label = preset.displayName,
                            selected = prefs.preset == preset,
                            onClick = {
                                onUpdate {
                                    it.copy(
                                        enabled = true,
                                        preset = preset,
                                        bandLevelsDb = preset.defaultBandLevelsDb(),
                                    )
                                }
                            },
                        )
                    }
                }
            }
            item(key = "bands") {
                Column(
                    modifier = Modifier.padding(horizontal = ZyroTheme.spacing.xl),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                ) {
                    EQ_BAND_LABELS.forEachIndexed { index, label ->
                        val levelDb = prefs.bandLevelsDb.getOrElse(index) { 0f }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(label, style = ZyroTheme.typography.caption)
                            Text(
                                text = String.format(Locale.US, "%+.1f dB", levelDb),
                                style = ZyroTheme.typography.numeric,
                                color = ZyroTheme.colors.textSecondary,
                            )
                        }
                        Slider(
                            value = levelDb.coerceIn(MIN_EQ_DB, MAX_EQ_DB),
                            onValueChange = { next ->
                                onUpdate { current ->
                                    val updatedBands = current.bandLevelsDb.toMutableList()
                                    while (updatedBands.size < EQ_BAND_LABELS.size) {
                                        updatedBands.add(0f)
                                    }
                                    updatedBands[index] = next
                                    current.copy(
                                        enabled = true,
                                        preset = EqualizerPreset.CUSTOM,
                                        bandLevelsDb = updatedBands,
                                    )
                                }
                            },
                            valueRange = MIN_EQ_DB..MAX_EQ_DB,
                            colors = zyroSliderColors(),
                        )
                    }
                }
            }
            item(key = "boosters") {
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
                Column(
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.xl,
                        vertical = ZyroTheme.spacing.md,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                ) {
                    SliderLabelRow(
                        label = "Bass Boost",
                        valueText = "${(prefs.bassBoostStrength * PERCENT_MULTIPLIER) / MAX_BASS_STRENGTH.toInt()}%",
                    )
                    Slider(
                        value = prefs.bassBoostStrength.toFloat().coerceIn(0f, MAX_BASS_STRENGTH),
                        onValueChange = { strength ->
                            onUpdate {
                                it.copy(enabled = true, bassBoostStrength = strength.toInt())
                            }
                        },
                        valueRange = 0f..MAX_BASS_STRENGTH,
                        colors = zyroSliderColors(),
                    )
                    SliderLabelRow(
                        label = "Volume Boost",
                        valueText = "${BASE_VOLUME_PERCENT + prefs.volumeBoostPercent}%",
                    )
                    Slider(
                        value = prefs.volumeBoostPercent.toFloat().coerceIn(0f, MAX_VOLUME_BOOST),
                        onValueChange = { pct ->
                            onUpdate {
                                it.copy(enabled = true, volumeBoostPercent = pct.toInt())
                            }
                        },
                        valueRange = 0f..MAX_VOLUME_BOOST,
                        colors = zyroSliderColors(),
                    )
                }
            }
        }
    }
}

/**
 * XPlayer-style visual picture enhancer with color presets, night mode, mirror, and fine sliders.
 */
@Composable
fun VisualEnhancerSheet(
    prefs: VisualEnhancerPreferences,
    onUpdate: ((VisualEnhancerPreferences) -> VisualEnhancerPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = ZyroTheme.strings
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = ZyroTheme.spacing.sm),
        ) {
            item(key = "header") {
                ZyroSheetHeader(
                    title = strings.visualEnhancer,
                    subtitle = "Preset color filters, eye-care night vision, and mirror",
                    trailing = {
                        TextButton(onClick = { onUpdate { VisualEnhancerPreferences() } }) {
                            Text(strings.original, style = ZyroTheme.typography.label)
                        }
                    },
                )
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            }
            item(key = "presets") {
                VisualEnhancerPresetStrip(
                    selectedPreset = prefs.preset,
                    onSelectPreset = { preset ->
                        onUpdate { VisualEnhancerPreferences.fromPreset(preset, it) }
                    },
                )
            }
            item(key = "toggles") {
                ZyroListRow(
                    title = strings.nightVisionComfort,
                    subtitle = "Soft warm amber tint to reduce blue-light glare",
                    leadingIcon = ZyroIcons.Moon,
                    trailing = {
                        ZyroSwitch(
                            checked = prefs.nightModeEnabled,
                            onCheckedChange = { enabled ->
                                onUpdate { it.copy(nightModeEnabled = enabled) }
                            },
                        )
                    },
                )
                ZyroListRow(
                    title = strings.horizontalMirror,
                    subtitle = "Flip video horizontally for dance or choreography",
                    leadingIcon = ZyroIcons.FlipHorizontal,
                    trailing = {
                        ZyroSwitch(
                            checked = prefs.mirrorHorizontal,
                            onCheckedChange = { enabled ->
                                onUpdate { it.copy(mirrorHorizontal = enabled) }
                            },
                        )
                    },
                )
            }
            item(key = "sliders") {
                Column(
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.xl,
                        vertical = ZyroTheme.spacing.sm,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                ) {
                    SliderLabelRow(strings.contrast, String.format(Locale.US, "%.2fx", prefs.contrast))
                    Slider(
                        value = prefs.contrast.coerceIn(MIN_CONTRAST, MAX_CONTRAST),
                        onValueChange = { c ->
                            onUpdate { it.copy(preset = VisualEnhancerPreset.CUSTOM, contrast = c) }
                        },
                        valueRange = MIN_CONTRAST..MAX_CONTRAST,
                        colors = zyroSliderColors(),
                    )
                    SliderLabelRow(strings.saturation, String.format(Locale.US, "%.2fx", prefs.saturation))
                    Slider(
                        value = prefs.saturation.coerceIn(MIN_SATURATION, MAX_SATURATION),
                        onValueChange = { s ->
                            onUpdate { it.copy(preset = VisualEnhancerPreset.CUSTOM, saturation = s) }
                        },
                        valueRange = MIN_SATURATION..MAX_SATURATION,
                        colors = zyroSliderColors(),
                    )
                    SliderLabelRow(strings.colorWarmth, String.format(Locale.US, "%+.2f", prefs.warmth))
                    Slider(
                        value = prefs.warmth.coerceIn(MIN_WARMTH, MAX_WARMTH),
                        onValueChange = { w ->
                            onUpdate { it.copy(preset = VisualEnhancerPreset.CUSTOM, warmth = w) }
                        },
                        valueRange = MIN_WARMTH..MAX_WARMTH,
                        colors = zyroSliderColors(),
                    )
                }
            }
        }
    }
}

@Composable
private fun VisualEnhancerPresetStrip(
    selectedPreset: VisualEnhancerPreset,
    onSelectPreset: (VisualEnhancerPreset) -> Unit,
) {
    val presets = VisualEnhancerPreset.entries.filter { it != VisualEnhancerPreset.CUSTOM }
    LazyRow(
        contentPadding = PaddingValues(
            horizontal = ZyroTheme.spacing.lg,
            vertical = ZyroTheme.spacing.md,
        ),
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
    ) {
        items(items = presets, key = { it.name }) { preset ->
            val selected = preset == selectedPreset
            Row(
                modifier = Modifier
                    .clip(ZyroTheme.shapes.full)
                    .background(
                        if (selected) ZyroTheme.colors.accentContainer else ZyroTheme.colors.surfaceSubtle,
                    )
                    .border(
                        width = ZyroTheme.dimens.borderHairline,
                        color = if (selected) ZyroTheme.colors.accent else ZyroTheme.colors.border,
                        shape = ZyroTheme.shapes.full,
                    )
                    .clickable { onSelectPreset(preset) }
                    .padding(horizontal = ZyroTheme.spacing.md, vertical = PRESET_CHIP_VPAD_DP.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
            ) {
                Box(
                    modifier = Modifier
                        .size(SWATCH_DOT_SIZE_DP.dp)
                        .clip(CircleShape)
                        .background(Color(preset.previewColorArgb)),
                )
                Text(
                    text = preset.displayName,
                    style = ZyroTheme.typography.label,
                    color = if (selected) ZyroTheme.colors.accent else ZyroTheme.colors.textPrimary,
                )
            }
        }
    }
}

/**
 * Detailed media stream and active playback settings properties viewer.
 */
@Composable
fun VideoPropertiesSheet(
    uiState: PlayerUiState,
    onDismiss: () -> Unit,
) {
    val playback = uiState.playbackState
    val item = playback.currentItem
    val dims = playback.videoDimensions
    val resolutionText = if (dims.width > 0 && dims.height > 0) {
        "${dims.width} × ${dims.height}"
    } else {
        "Detecting"
    }
    val selectedAudio = playback.audioTracks.firstOrNull { it.isSelected }?.label ?: "Default"
    val selectedSub = playback.subtitleTracks.firstOrNull { it.isSelected }?.label ?: "None"
    val eqSummary = if (uiState.equalizer.enabled) {
        "${uiState.equalizer.preset.displayName} (+${uiState.equalizer.volumeBoostPercent}% gain)"
    } else {
        "Off"
    }

    val strings = ZyroTheme.strings
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = strings.mediaAndPlaybackProperties,
            subtitle = item?.title ?: strings.noVideoSelected,
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        LazyColumn(contentPadding = PaddingValues(bottom = ZyroTheme.spacing.sm)) {
            item(key = "title") {
                PropertyRow("Title", item?.title ?: "Unknown")
                PropertyRow("Duration", TimeFormatter.formatDuration(playback.durationMs))
                PropertyRow("Resolution", resolutionText)
                PropertyRow("Container / MIME", item?.mimeType ?: "Auto-detected stream")
                PropertyRow("Decoder Engine", uiState.playerPreferences.decoderMode.displayName)
                PropertyRow("Source URI", item?.uri ?: "Unavailable")
            }
            item(key = "tracks") {
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
                PropertyRow(
                    label = "Audio Tracks",
                    value = "$selectedAudio (${playback.audioTracks.size} available)",
                )
                PropertyRow(
                    label = "Subtitle Tracks",
                    value = "$selectedSub (${playback.subtitleTracks.size} available)",
                )
            }
            item(key = "active_settings") {
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
                PropertyRow("Speed & Aspect", "${playback.playbackSpeed}x • ${uiState.aspectRatioMode.name}")
                PropertyRow("Visual Preset", uiState.visualEnhancer.preset.displayName)
                PropertyRow("Equalizer", eqSummary)
                PropertyRow(
                    label = "Background Play",
                    value = if (playback.isBackgroundPlaybackEnabled) "Enabled" else "Off",
                )
            }
        }
    }
}

@Composable
private fun PropertyRow(label: String, value: String) {
    ZyroListRow(
        title = label,
        subtitle = value,
    )
}

/**
 * Offline Wireless Cast / Miracast / External Display selector sheet.
 */
@Composable
fun CastSheet(
    externalDisplays: List<String>,
    onOpenSystemCast: () -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = "Cast & Wireless Display",
            subtitle = "Offline wireless screen mirroring & external displays",
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ZyroTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
        ) {
            if (externalDisplays.isEmpty()) {
                Text(
                    text = "No external display currently connected. Connect via Smart View, " +
                        "Miracast, or USB-C HDMI in system Cast settings.",
                    style = ZyroTheme.typography.body,
                    color = ZyroTheme.colors.textSecondary,
                )
            } else {
                externalDisplays.forEach { name ->
                    ZyroListRow(
                        title = name,
                        subtitle = "Active display output",
                        leadingContent = {
                            ZyroIconBadge(
                                icon = ZyroIcons.Cast,
                                size = BADGE_SIZE_DP.dp,
                                containerColor = ZyroTheme.colors.accentContainer,
                                iconTint = ZyroTheme.colors.accent,
                            )
                        },
                    )
                }
            }
            ZyroPrimaryButton(
                onClick = {
                    onDismiss()
                    onOpenSystemCast()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = ZyroIcons.Cast,
                    contentDescription = null,
                    modifier = Modifier.size(BUTTON_ICON_DP.dp),
                )
                Spacer(modifier = Modifier.width(ZyroTheme.spacing.sm))
                Text("Open System Cast / Wireless Display", style = ZyroTheme.typography.label)
            }
        }
    }
}

@Composable
private fun SliderLabelRow(label: String, valueText: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = ZyroTheme.typography.caption)
        Text(
            text = valueText,
            style = ZyroTheme.typography.numeric,
            color = ZyroTheme.colors.textSecondary,
        )
    }
}

@Composable
private fun zyroSliderColors() = SliderDefaults.colors(
    thumbColor = ZyroTheme.colors.accent,
    activeTrackColor = ZyroTheme.colors.accent,
    inactiveTrackColor = ZyroTheme.colors.border,
)
