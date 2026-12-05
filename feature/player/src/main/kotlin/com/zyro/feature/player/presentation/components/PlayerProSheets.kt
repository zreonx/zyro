package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
                        colors = zyroSliderColors(),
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
                        colors = zyroSliderColors(),
                    )
                }
            }
        }
    }
}

/**
 * Visual picture enhancer, night mode, and horizontal flip sheet.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisualEnhancerSheet(
    prefs: VisualEnhancerPreferences,
    onUpdate: ((VisualEnhancerPreferences) -> VisualEnhancerPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = "Visual Enhancer",
            subtitle = "Picture clarity, cinema saturation, and night eye care",
            trailing = {
                TextButton(onClick = { onUpdate { VisualEnhancerPreferences() } }) {
                    Text("Reset", style = ZyroTheme.typography.label)
                }
            },
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        FlowRow(
            modifier = Modifier.padding(
                horizontal = ZyroTheme.spacing.lg,
                vertical = ZyroTheme.spacing.sm,
            ),
            horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
        ) {
            VisualEnhancerPreset.entries.filter { it != VisualEnhancerPreset.CUSTOM }.forEach { preset ->
                ZyroFilterPill(
                    label = preset.displayName,
                    selected = prefs.preset == preset,
                    onClick = {
                        onUpdate { VisualEnhancerPreferences.fromPreset(preset, it) }
                    },
                )
            }
        }
        ZyroListRow(
            title = "Night Vision Comfort",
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
            title = "Horizontal Mirror",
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
        Column(
            modifier = Modifier.padding(
                horizontal = ZyroTheme.spacing.xl,
                vertical = ZyroTheme.spacing.sm,
            ),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
        ) {
            SliderLabelRow("Contrast", String.format(Locale.US, "%.2fx", prefs.contrast))
            Slider(
                value = prefs.contrast.coerceIn(MIN_CONTRAST, MAX_CONTRAST),
                onValueChange = { c ->
                    onUpdate { it.copy(preset = VisualEnhancerPreset.CUSTOM, contrast = c) }
                },
                valueRange = MIN_CONTRAST..MAX_CONTRAST,
                colors = zyroSliderColors(),
            )
            SliderLabelRow("Saturation", String.format(Locale.US, "%.2fx", prefs.saturation))
            Slider(
                value = prefs.saturation.coerceIn(MIN_SATURATION, MAX_SATURATION),
                onValueChange = { s ->
                    onUpdate { it.copy(preset = VisualEnhancerPreset.CUSTOM, saturation = s) }
                },
                valueRange = MIN_SATURATION..MAX_SATURATION,
                colors = zyroSliderColors(),
            )
            SliderLabelRow("Color Warmth", String.format(Locale.US, "%+.2f", prefs.warmth))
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
