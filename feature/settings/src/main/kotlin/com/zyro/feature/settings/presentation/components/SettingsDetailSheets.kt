package com.zyro.feature.settings.presentation.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroFilterPill
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroModalBottomSheet
import com.zyro.core.designsystem.component.ZyroSegmentedSelector
import com.zyro.core.designsystem.component.ZyroSheetHeader
import com.zyro.core.designsystem.component.ZyroSwitch
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.DecoderMode
import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.EqualizerPreset
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.VideoAspectRatioMode
import com.zyro.core.model.VisualEnhancerPreferences
import com.zyro.core.model.VisualEnhancerPreset
import java.util.Locale

private val SEEK_STEPS = listOf(5, 10, 15, 30)
private val SPEED_STEPS = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
private val BOOST_SPEED_STEPS = listOf(1.5f, 2.0f, 2.5f, 3.0f)
private val EQ_BAND_LABELS = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")
private const val MIN_SUBTITLE_FONT_SP = 12f
private const val MAX_SUBTITLE_FONT_SP = 32f
private const val MIN_BOTTOM_PADDING_DP = 8f
private const val MAX_BOTTOM_PADDING_DP = 96f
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
private const val SWATCH_SIZE_DP = 30
private const val SELECTED_RING_WIDTH_DP = 2
private const val PREVIEW_SURFACE_HEX = 0xFF10131C
private val SUBTITLE_COLORS = listOf(
    "White" to 0xFFFFFFFFL,
    "Yellow" to 0xFFFFEB3BL,
    "Cyan" to 0xFF80DEEAL,
)

@Composable
fun PlayerPreferencesSheet(
    prefs: PlayerPreferences,
    onUpdate: ((PlayerPreferences) -> PlayerPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = ZyroTheme.spacing.sm),
        ) {
            item(key = "header") {
                ZyroSheetHeader(
                    title = "Player & Playback",
                    subtitle = "Decoder mode, speed, skip interval, and aspect ratio",
                )
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            }
            item(key = "decoder_mode") {
                Column(
                    modifier = Modifier.padding(ZyroTheme.spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Text(
                        text = "Decoder Engine",
                        style = ZyroTheme.typography.bodyLarge,
                    )
                    ZyroSegmentedSelector(
                        options = DecoderMode.entries,
                        selectedOption = prefs.decoderMode,
                        optionLabel = { mode ->
                            when (mode) {
                                DecoderMode.AUTO -> "HW+"
                                DecoderMode.HARDWARE_ONLY -> "Hardware"
                                DecoderMode.SOFTWARE -> "FFmpeg SW"
                            }
                        },
                        onOptionSelected = { mode ->
                            onUpdate { it.copy(decoderMode = mode) }
                        },
                    )
                }
            }
            item(key = "resume") {
                ZyroListRow(
                    title = "Resume Playback",
                    subtitle = "Continue videos from saved timeline position",
                    trailing = {
                        ZyroSwitch(
                            checked = prefs.resumePlaybackEnabled,
                            onCheckedChange = { enabled ->
                                onUpdate { it.copy(resumePlaybackEnabled = enabled) }
                            },
                        )
                    },
                )
            }
            item(key = "bg_default") {
                ZyroListRow(
                    title = "Background Playback Default",
                    subtitle = "Keep audio playing when leaving the player screen",
                    trailing = {
                        ZyroSwitch(
                            checked = prefs.backgroundPlaybackDefault,
                            onCheckedChange = { enabled ->
                                onUpdate { it.copy(backgroundPlaybackDefault = enabled) }
                            },
                        )
                    },
                )
            }
            item(key = "seek_step") {
                Column(
                    modifier = Modifier.padding(ZyroTheme.spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Text(
                        text = "Seek Step (${prefs.seekStepSeconds}s)",
                        style = ZyroTheme.typography.bodyLarge,
                    )
                    ZyroSegmentedSelector(
                        options = SEEK_STEPS,
                        selectedOption = prefs.seekStepSeconds,
                        optionLabel = { "${it}s" },
                        onOptionSelected = { sec ->
                            onUpdate { it.copy(seekStepSeconds = sec) }
                        },
                    )
                }
            }
            item(key = "default_speed") {
                Column(
                    modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Text(
                        text = "Default Speed (${prefs.defaultSpeed}x)",
                        style = ZyroTheme.typography.bodyLarge,
                    )
                    ZyroSegmentedSelector(
                        options = SPEED_STEPS,
                        selectedOption = prefs.defaultSpeed,
                        optionLabel = { "${it}x" },
                        onOptionSelected = { speed ->
                            onUpdate { it.copy(defaultSpeed = speed) }
                        },
                    )
                }
            }
            item(key = "aspect") {
                Column(
                    modifier = Modifier.padding(ZyroTheme.spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Text(
                        text = "Default Aspect Ratio",
                        style = ZyroTheme.typography.bodyLarge,
                    )
                    ZyroSegmentedSelector(
                        options = listOf(
                            VideoAspectRatioMode.FIT,
                            VideoAspectRatioMode.FILL,
                            VideoAspectRatioMode.ZOOM,
                        ),
                        selectedOption = prefs.defaultAspectRatio,
                        optionLabel = { it.name },
                        onOptionSelected = { mode ->
                            onUpdate { it.copy(defaultAspectRatio = mode) }
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsEqualizerSheet(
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
                    title = "Audio Equalizer & Boost",
                    subtitle = "5-band curves • Bass Boost • Volume Boost",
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
                    subtitle = "Applies live across all playback",
                    leadingIcon = ZyroIcons.Equalizer,
                    trailing = {
                        ZyroSwitch(
                            checked = prefs.enabled,
                            onCheckedChange = { enabled -> onUpdate { it.copy(enabled = enabled) } },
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
                            colors = settingsSliderColors(),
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Bass Boost", style = ZyroTheme.typography.body)
                        Text(
                            text = "${(prefs.bassBoostStrength * PERCENT_MULTIPLIER) / MAX_BASS_STRENGTH.toInt()}%",
                            style = ZyroTheme.typography.numeric,
                            color = ZyroTheme.colors.textSecondary,
                        )
                    }
                    Slider(
                        value = prefs.bassBoostStrength.toFloat().coerceIn(0f, MAX_BASS_STRENGTH),
                        onValueChange = { strength ->
                            onUpdate {
                                it.copy(enabled = true, bassBoostStrength = strength.toInt())
                            }
                        },
                        valueRange = 0f..MAX_BASS_STRENGTH,
                        colors = settingsSliderColors(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Volume Boost", style = ZyroTheme.typography.body)
                        Text(
                            text = "${BASE_VOLUME_PERCENT + prefs.volumeBoostPercent}%",
                            style = ZyroTheme.typography.numeric,
                            color = ZyroTheme.colors.accent,
                        )
                    }
                    Slider(
                        value = prefs.volumeBoostPercent.toFloat().coerceIn(0f, MAX_VOLUME_BOOST),
                        onValueChange = { pct ->
                            onUpdate {
                                it.copy(enabled = true, volumeBoostPercent = pct.toInt())
                            }
                        },
                        valueRange = 0f..MAX_VOLUME_BOOST,
                        colors = settingsSliderColors(),
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsVisualEnhancerSheet(
    prefs: VisualEnhancerPreferences,
    onUpdate: ((VisualEnhancerPreferences) -> VisualEnhancerPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    val presets = VisualEnhancerPreset.entries.filter { it != VisualEnhancerPreset.CUSTOM }
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = ZyroTheme.spacing.sm),
        ) {
            item(key = "header") {
                ZyroSheetHeader(
                    title = "Visual Enhancer",
                    subtitle = "Preset color filters, eye-care night vision, and mirror",
                    trailing = {
                        TextButton(onClick = { onUpdate { VisualEnhancerPreferences() } }) {
                            Text("Original", style = ZyroTheme.typography.label)
                        }
                    },
                )
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            }
            item(key = "presets") {
                LazyRow(
                    contentPadding = PaddingValues(
                        horizontal = ZyroTheme.spacing.lg,
                        vertical = ZyroTheme.spacing.md,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    items(items = presets, key = { it.name }) { preset ->
                        val selected = prefs.preset == preset
                        Row(
                            modifier = Modifier
                                .clip(ZyroTheme.shapes.full)
                                .background(
                                    if (selected) {
                                        ZyroTheme.colors.accentContainer
                                    } else {
                                        ZyroTheme.colors.surfaceSubtle
                                    },
                                )
                                .border(
                                    width = ZyroTheme.dimens.borderHairline,
                                    color = if (selected) ZyroTheme.colors.accent else ZyroTheme.colors.border,
                                    shape = ZyroTheme.shapes.full,
                                )
                                .clickable {
                                    onUpdate { VisualEnhancerPreferences.fromPreset(preset, it) }
                                }
                                .padding(horizontal = ZyroTheme.spacing.md, vertical = ZyroTheme.spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(ZyroTheme.spacing.sm)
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
            item(key = "toggles") {
                ZyroListRow(
                    title = "Night Vision Comfort",
                    subtitle = "Warm amber tint for comfortable night watching",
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
                    title = "Horizontal Mirror",
                    subtitle = "Flip video horizontally by default",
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
                    Text(
                        text = "Contrast (${String.format(Locale.US, "%.2fx", prefs.contrast)})",
                        style = ZyroTheme.typography.caption,
                    )
                    Slider(
                        value = prefs.contrast.coerceIn(MIN_CONTRAST, MAX_CONTRAST),
                        onValueChange = { c ->
                            onUpdate { it.copy(preset = VisualEnhancerPreset.CUSTOM, contrast = c) }
                        },
                        valueRange = MIN_CONTRAST..MAX_CONTRAST,
                        colors = settingsSliderColors(),
                    )
                    Text(
                        text = "Saturation (${String.format(Locale.US, "%.2fx", prefs.saturation)})",
                        style = ZyroTheme.typography.caption,
                    )
                    Slider(
                        value = prefs.saturation.coerceIn(MIN_SATURATION, MAX_SATURATION),
                        onValueChange = { s ->
                            onUpdate { it.copy(preset = VisualEnhancerPreset.CUSTOM, saturation = s) }
                        },
                        valueRange = MIN_SATURATION..MAX_SATURATION,
                        colors = settingsSliderColors(),
                    )
                    Text(
                        text = "Color Warmth (${String.format(Locale.US, "%+.2f", prefs.warmth)})",
                        style = ZyroTheme.typography.caption,
                    )
                    Slider(
                        value = prefs.warmth.coerceIn(MIN_WARMTH, MAX_WARMTH),
                        onValueChange = { w ->
                            onUpdate { it.copy(preset = VisualEnhancerPreset.CUSTOM, warmth = w) }
                        },
                        valueRange = MIN_WARMTH..MAX_WARMTH,
                        colors = settingsSliderColors(),
                    )
                }
            }
        }
    }
}

@Composable
fun GesturePreferencesSheet(
    prefs: GesturePreferences,
    onUpdate: ((GesturePreferences) -> GesturePreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = ZyroTheme.spacing.sm),
        ) {
            item(key = "header") {
                ZyroSheetHeader(
                    title = "Player Gestures",
                    subtitle = "Configure touch controls during video playback",
                )
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            }
            item(key = "master") {
                GestureToggleRow(
                    title = "Enable Playback Gestures",
                    checked = prefs.gesturesEnabled,
                    onCheckedChange = { enabled -> onUpdate { it.copy(gesturesEnabled = enabled) } },
                )
            }
            item(key = "double_tap") {
                GestureToggleRow(
                    title = "Double-Tap Left/Right Seek",
                    checked = prefs.doubleTapSeekEnabled,
                    onCheckedChange = { enabled ->
                        onUpdate { it.copy(doubleTapSeekEnabled = enabled) }
                    },
                )
            }
            item(key = "horizontal") {
                GestureToggleRow(
                    title = "Horizontal Swipe Seek",
                    checked = prefs.horizontalSwipeSeekEnabled,
                    onCheckedChange = { enabled ->
                        onUpdate { it.copy(horizontalSwipeSeekEnabled = enabled) }
                    },
                )
            }
            item(key = "brightness") {
                GestureToggleRow(
                    title = "Left Vertical Swipe Brightness",
                    checked = prefs.verticalBrightnessEnabled,
                    onCheckedChange = { enabled ->
                        onUpdate { it.copy(verticalBrightnessEnabled = enabled) }
                    },
                )
            }
            item(key = "volume") {
                GestureToggleRow(
                    title = "Right Vertical Swipe Volume",
                    checked = prefs.verticalVolumeEnabled,
                    onCheckedChange = { enabled ->
                        onUpdate { it.copy(verticalVolumeEnabled = enabled) }
                    },
                )
            }
            item(key = "long_press") {
                GestureToggleRow(
                    title = "Long-Press Speed Boost",
                    checked = prefs.longPressSpeedBoostEnabled,
                    onCheckedChange = { enabled ->
                        onUpdate { it.copy(longPressSpeedBoostEnabled = enabled) }
                    },
                )
            }
            item(key = "boost_speed") {
                Column(
                    modifier = Modifier.padding(
                        horizontal = ZyroTheme.spacing.lg,
                        vertical = ZyroTheme.spacing.sm,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
                ) {
                    Text(
                        text = "Boost Speed (${prefs.longPressBoostSpeed}x)",
                        style = ZyroTheme.typography.body,
                        color = ZyroTheme.colors.textSecondary,
                    )
                    ZyroSegmentedSelector(
                        options = BOOST_SPEED_STEPS,
                        selectedOption = prefs.longPressBoostSpeed,
                        optionLabel = { "${it}x" },
                        onOptionSelected = { speed ->
                            onUpdate { it.copy(longPressBoostSpeed = speed) }
                        },
                    )
                }
            }
            item(key = "pinch") {
                GestureToggleRow(
                    title = "Pinch to Zoom",
                    checked = prefs.pinchZoomEnabled,
                    onCheckedChange = { enabled ->
                        onUpdate { it.copy(pinchZoomEnabled = enabled) }
                    },
                )
            }
            item(key = "two_finger") {
                GestureToggleRow(
                    title = "Two-Finger Tap Screen Lock",
                    checked = prefs.twoFingerLockEnabled,
                    onCheckedChange = { enabled ->
                        onUpdate { it.copy(twoFingerLockEnabled = enabled) }
                    },
                )
            }
        }
    }
}

@Composable
private fun GestureToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    ZyroListRow(
        title = title,
        trailing = {
            ZyroSwitch(checked = checked, onCheckedChange = onCheckedChange)
        },
    )
}

@Composable
fun SubtitleStyleSheet(
    prefs: SubtitleStylePreferences,
    onUpdate: ((SubtitleStylePreferences) -> SubtitleStylePreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = "Subtitle Styling",
            subtitle = "Size, background opacity, color, and position",
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ZyroTheme.spacing.xl, vertical = ZyroTheme.spacing.md)
                .clip(ZyroTheme.shapes.md)
                .background(Color(PREVIEW_SURFACE_HEX))
                .border(
                    width = ZyroTheme.dimens.borderHairline,
                    color = ZyroTheme.colors.borderSubtle,
                    shape = ZyroTheme.shapes.md,
                )
                .padding(vertical = ZyroTheme.spacing.lg, horizontal = ZyroTheme.spacing.md),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = Color.Black.copy(alpha = prefs.backgroundAlpha.coerceIn(0f, 1f)),
                        shape = ZyroTheme.shapes.sm,
                    )
                    .padding(horizontal = ZyroTheme.spacing.md, vertical = ZyroTheme.spacing.xs),
            ) {
                Text(
                    text = "Sample subtitle preview",
                    color = Color(prefs.textColorArgb.toInt()),
                    fontSize = prefs.fontSizeSp.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = ZyroTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Font Size", style = ZyroTheme.typography.body)
                Text(
                    text = "${prefs.fontSizeSp.toInt()} sp",
                    style = ZyroTheme.typography.numeric,
                    color = ZyroTheme.colors.textSecondary,
                )
            }
            Slider(
                value = prefs.fontSizeSp.coerceIn(MIN_SUBTITLE_FONT_SP, MAX_SUBTITLE_FONT_SP),
                onValueChange = { size -> onUpdate { it.copy(fontSizeSp = size) } },
                valueRange = MIN_SUBTITLE_FONT_SP..MAX_SUBTITLE_FONT_SP,
                colors = settingsSliderColors(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Background Opacity", style = ZyroTheme.typography.body)
                Text(
                    text = "${(prefs.backgroundAlpha * PERCENT_MULTIPLIER).toInt()}%",
                    style = ZyroTheme.typography.numeric,
                    color = ZyroTheme.colors.textSecondary,
                )
            }
            Slider(
                value = prefs.backgroundAlpha.coerceIn(0f, 1f),
                onValueChange = { alpha -> onUpdate { it.copy(backgroundAlpha = alpha) } },
                valueRange = 0f..1f,
                colors = settingsSliderColors(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Bottom Offset", style = ZyroTheme.typography.body)
                Text(
                    text = "${prefs.bottomPaddingDp} dp",
                    style = ZyroTheme.typography.numeric,
                    color = ZyroTheme.colors.textSecondary,
                )
            }
            Slider(
                value = prefs.bottomPaddingDp.toFloat().coerceIn(
                    MIN_BOTTOM_PADDING_DP,
                    MAX_BOTTOM_PADDING_DP,
                ),
                onValueChange = { pad -> onUpdate { it.copy(bottomPaddingDp = pad.toInt()) } },
                valueRange = MIN_BOTTOM_PADDING_DP..MAX_BOTTOM_PADDING_DP,
                colors = settingsSliderColors(),
            )
        }
        ZyroListRow(
            title = "Text Outline Shadow",
            trailing = {
                ZyroSwitch(
                    checked = prefs.outlineEnabled,
                    onCheckedChange = { enabled ->
                        onUpdate { it.copy(outlineEnabled = enabled) }
                    },
                )
            },
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ZyroTheme.spacing.xl, vertical = ZyroTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Text Color",
                style = ZyroTheme.typography.bodyLarge,
                color = ZyroTheme.colors.textPrimary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
                SUBTITLE_COLORS.forEach { (label, argb) ->
                    val isSelected = prefs.textColorArgb == argb
                    Box(
                        modifier = Modifier
                            .size(SWATCH_SIZE_DP.dp)
                            .clip(CircleShape)
                            .background(Color(argb.toInt()))
                            .border(
                                width = if (isSelected) {
                                    SELECTED_RING_WIDTH_DP.dp
                                } else {
                                    ZyroTheme.dimens.borderHairline
                                },
                                color = if (isSelected) {
                                    ZyroTheme.colors.accent
                                } else {
                                    ZyroTheme.colors.border
                                },
                                shape = CircleShape,
                            )
                            .clickable { onUpdate { it.copy(textColorArgb = argb) } }
                            .semantics { contentDescription = "$label subtitle color" },
                    )
                }
            }
        }
    }
}

@Composable
private fun settingsSliderColors() = SliderDefaults.colors(
    thumbColor = ZyroTheme.colors.accent,
    activeTrackColor = ZyroTheme.colors.accent,
    inactiveTrackColor = ZyroTheme.colors.border,
)
