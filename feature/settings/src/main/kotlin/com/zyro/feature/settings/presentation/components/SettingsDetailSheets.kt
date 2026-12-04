package com.zyro.feature.settings.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroSegmentedSelector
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
private val SUBTITLE_COLORS = listOf(
    "White" to 0xFFFFFFFFL,
    "Yellow" to 0xFFFFEB3BL,
    "Cyan" to 0xFF80DEEAAL.coerceAtMost(0xFFFFFFFFL),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerPreferencesSheet(
    prefs: PlayerPreferences,
    onUpdate: ((PlayerPreferences) -> PlayerPreferences) -> Unit,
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
                    text = "Player & Playback",
                    style = ZyroTheme.typography.title,
                    modifier = Modifier.padding(ZyroTheme.spacing.lg),
                )
            }
            item(key = "resume") {
                ZyroListRow(
                    title = "Resume Playback",
                    subtitle = "Continue videos from saved timeline position",
                    trailing = {
                        Switch(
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
                        Switch(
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GesturePreferencesSheet(
    prefs: GesturePreferences,
    onUpdate: ((GesturePreferences) -> GesturePreferences) -> Unit,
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
                    text = "Player Gestures",
                    style = ZyroTheme.typography.title,
                    modifier = Modifier.padding(ZyroTheme.spacing.lg),
                )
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
                    modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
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
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtitleStyleSheet(
    prefs: SubtitleStylePreferences,
    onUpdate: ((SubtitleStylePreferences) -> SubtitleStylePreferences) -> Unit,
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
            Text(
                text = "Subtitle Styling",
                style = ZyroTheme.typography.title,
                modifier = Modifier.padding(ZyroTheme.spacing.lg),
            )
            Column(modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg)) {
                Text("Font Size: ${prefs.fontSizeSp.toInt()} sp", style = ZyroTheme.typography.body)
                Slider(
                    value = prefs.fontSizeSp.coerceIn(MIN_SUBTITLE_FONT_SP, MAX_SUBTITLE_FONT_SP),
                    onValueChange = { size -> onUpdate { it.copy(fontSizeSp = size) } },
                    valueRange = MIN_SUBTITLE_FONT_SP..MAX_SUBTITLE_FONT_SP,
                )
                Text(
                    "Background Opacity: ${(prefs.backgroundAlpha * 100).toInt()}%",
                    style = ZyroTheme.typography.body,
                )
                Slider(
                    value = prefs.backgroundAlpha.coerceIn(0f, 1f),
                    onValueChange = { alpha -> onUpdate { it.copy(backgroundAlpha = alpha) } },
                    valueRange = 0f..1f,
                )
                Text("Bottom Offset: ${prefs.bottomPaddingDp} dp", style = ZyroTheme.typography.body)
                Slider(
                    value = prefs.bottomPaddingDp.toFloat().coerceIn(
                        MIN_BOTTOM_PADDING_DP,
                        MAX_BOTTOM_PADDING_DP,
                    ),
                    onValueChange = { pad -> onUpdate { it.copy(bottomPaddingDp = pad.toInt()) } },
                    valueRange = MIN_BOTTOM_PADDING_DP..MAX_BOTTOM_PADDING_DP,
                )
            }
            ZyroListRow(
                title = "Text Outline Shadow",
                trailing = {
                    Switch(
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
                    .padding(horizontal = ZyroTheme.spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
            ) {
                SUBTITLE_COLORS.forEach { (label, argb) ->
                    TextButton(onClick = { onUpdate { it.copy(textColorArgb = argb) } }) {
                        Text(label)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenMediaSheet(
    items: List<VideoMedia>,
    onUnhide: (String) -> Unit,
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
            Text(
                text = "Hidden Media",
                style = ZyroTheme.typography.title,
                modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
            )
            Text(
                text = "Hidden items are excluded from ordinary library views and are NOT encrypted.",
                style = ZyroTheme.typography.caption,
                color = ZyroTheme.colors.textSecondary,
                modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
            )
            ZyroDivider()
            if (items.isEmpty()) {
                Text(
                    text = "No hidden videos.",
                    style = ZyroTheme.typography.body,
                    color = ZyroTheme.colors.textSecondary,
                    modifier = Modifier.padding(ZyroTheme.spacing.lg),
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = ZyroTheme.spacing.md)) {
                    items(items = items, key = { it.id }) { item ->
                        ZyroListRow(
                            title = item.title,
                            subtitle = item.folderName,
                            trailing = {
                                TextButton(onClick = { onUnhide(item.id) }) {
                                    Text("Unhide")
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
