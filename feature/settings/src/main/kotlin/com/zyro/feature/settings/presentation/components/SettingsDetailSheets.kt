package com.zyro.feature.settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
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
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroModalBottomSheet
import com.zyro.core.designsystem.component.ZyroSegmentedSelector
import com.zyro.core.designsystem.component.ZyroSheetHeader
import com.zyro.core.designsystem.component.ZyroSwitch
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.VideoAspectRatioMode
import com.zyro.domain.media.VideoMedia

private val SEEK_STEPS = listOf(5, 10, 15, 30)
private val SPEED_STEPS = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
private val BOOST_SPEED_STEPS = listOf(1.5f, 2.0f, 2.5f, 3.0f)
private const val MIN_SUBTITLE_FONT_SP = 12f
private const val MAX_SUBTITLE_FONT_SP = 32f
private const val MIN_BOTTOM_PADDING_DP = 8f
private const val MAX_BOTTOM_PADDING_DP = 96f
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
                    subtitle = "Default speed, skip interval, and aspect ratio",
                )
                ZyroDivider(color = ZyroTheme.colors.borderSubtle)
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
                colors = SliderDefaults.colors(
                    thumbColor = ZyroTheme.colors.accent,
                    activeTrackColor = ZyroTheme.colors.accent,
                    inactiveTrackColor = ZyroTheme.colors.border,
                ),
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
fun HiddenMediaSheet(
    items: List<VideoMedia>,
    onUnhide: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = "Hidden Media",
            subtitle = "Excluded from ordinary library views (not encrypted)",
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        if (items.isEmpty()) {
            Text(
                text = "No hidden videos.",
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textSecondary,
                modifier = Modifier.padding(ZyroTheme.spacing.xl),
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(vertical = ZyroTheme.spacing.xs)) {
                items(items = items, key = { it.id }) { item ->
                    ZyroListRow(
                        title = item.title,
                        subtitle = item.folderName,
                        trailing = {
                            TextButton(onClick = { onUnhide(item.id) }) {
                                Text(
                                    text = "Unhide",
                                    style = ZyroTheme.typography.label,
                                    color = ZyroTheme.colors.accent,
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}
