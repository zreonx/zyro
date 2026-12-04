package com.zyro.feature.settings.presentation

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.component.ZyroBadge
import com.zyro.core.designsystem.component.ZyroBrandMark
import com.zyro.core.designsystem.component.ZyroCard
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroIconBadge
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroSectionHeader
import com.zyro.core.designsystem.component.ZyroSegmentedSelector
import com.zyro.core.designsystem.component.ZyroSwitch
import com.zyro.core.designsystem.component.ZyroTopBar
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.ThemeMode
import com.zyro.feature.settings.presentation.components.GesturePreferencesSheet
import com.zyro.feature.settings.presentation.components.HiddenMediaSheet
import com.zyro.feature.settings.presentation.components.PlayerPreferencesSheet
import com.zyro.feature.settings.presentation.components.SubtitleStyleSheet

private const val SETTINGS_BADGE_SIZE_DP = 36
private const val SETTINGS_ICON_SIZE_DP = 18
private const val CHEVRON_ICON_SIZE_DP = 18
private const val ABOUT_BRAND_SIZE_DP = 42
private const val PERCENT_MULTIPLIER = 100

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDynamicColorSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZyroTheme.colors.background),
    ) {
        ZyroTopBar(
            title = "Settings",
            subtitle = "Appearance, playback, gestures, subtitles, and privacy",
        )

        if (uiState.isScanningLibrary) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = ZyroTheme.colors.accent,
                trackColor = ZyroTheme.colors.surfaceSubtle,
            )
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = ZyroTheme.dimens.maxContentWidth)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = ZyroTheme.spacing.lg,
                    vertical = ZyroTheme.spacing.lg,
                ),
                verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xxl),
            ) {
                uiState.statusMessage?.let { message ->
                    item(key = "status_banner") {
                        StatusBanner(
                            message = message,
                            onDismiss = { onEvent(SettingsUiEvent.OnDismissStatusMessage) },
                        )
                    }
                }

                item(key = "appearance_section") {
                    AppearanceSection(
                        uiState = uiState,
                        isDynamicColorSupported = isDynamicColorSupported,
                        onEvent = onEvent,
                    )
                }

                item(key = "playback_section") {
                    PlaybackAndMediaSection(
                        uiState = uiState,
                        onEvent = onEvent,
                    )
                }

                item(key = "privacy_storage_section") {
                    PrivacyAndStorageSection(
                        hiddenCount = uiState.hiddenMedia.size,
                        onEvent = onEvent,
                    )
                }

                item(key = "about_section") {
                    AboutSection()
                }
            }
        }
    }

    SettingsActiveSheet(uiState = uiState, onEvent = onEvent)
}

@Composable
private fun StatusBanner(
    message: String,
    onDismiss: () -> Unit,
) {
    ZyroCard(containerColor = ZyroTheme.colors.surfaceSubtle) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = message,
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Dismiss",
                    style = ZyroTheme.typography.label,
                    color = ZyroTheme.colors.accent,
                )
            }
        }
    }
}

@Composable
private fun AppearanceSection(
    uiState: SettingsUiState,
    isDynamicColorSupported: Boolean,
    onEvent: (SettingsUiEvent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        ZyroSectionHeader(
            title = "Appearance",
            subtitle = "Theme mode and optional Android dynamic accent",
        )
        ZyroCard(contentPadding = PaddingValues(0.dp)) {
            Column(
                modifier = Modifier.padding(ZyroTheme.spacing.lg),
                verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
            ) {
                Text(
                    text = "Theme",
                    style = ZyroTheme.typography.bodyLarge,
                    color = ZyroTheme.colors.textPrimary,
                )
                ZyroSegmentedSelector(
                    options = ThemeMode.entries,
                    selectedOption = uiState.themeMode,
                    optionLabel = { mode ->
                        when (mode) {
                            ThemeMode.SYSTEM -> "System"
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                        }
                    },
                    onOptionSelected = { mode ->
                        onEvent(SettingsUiEvent.OnThemeModeSelected(mode))
                    },
                )
            }
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            ZyroListRow(
                title = "Dynamic Color",
                subtitle = if (isDynamicColorSupported) {
                    "Adapt accent color to system wallpaper (Android 12+)"
                } else {
                    "Requires Android 12 or newer"
                },
                leadingContent = {
                    SettingsRowBadge(
                        icon = ZyroIcons.Palette,
                        iconTint = ZyroTheme.colors.accent,
                        containerColor = ZyroTheme.colors.accentContainer,
                    )
                },
                trailing = {
                    ZyroSwitch(
                        checked = uiState.dynamicColorEnabled && isDynamicColorSupported,
                        onCheckedChange = { enabled ->
                            onEvent(SettingsUiEvent.OnDynamicColorToggled(enabled))
                        },
                        enabled = isDynamicColorSupported,
                        modifier = Modifier.semantics {
                            contentDescription = "Toggle dynamic color"
                        },
                    )
                },
            )
        }
    }
}

@Composable
private fun PlaybackAndMediaSection(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
) {
    val playerPrefs = uiState.settings.player
    val gesturePrefs = uiState.settings.gestures
    val subtitlePrefs = uiState.settings.subtitles

    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        ZyroSectionHeader(
            title = "Player & Library",
            subtitle = "Playback defaults, gestures, subtitles, and local indexing",
        )
        ZyroCard(contentPadding = PaddingValues(0.dp)) {
            ZyroListRow(
                title = "Player & Playback",
                subtitle = "${playerPrefs.defaultSpeed}x • ${playerPrefs.defaultAspectRatio.name} • " +
                    "${playerPrefs.seekStepSeconds}s skip",
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Play) },
                trailing = { Chevron() },
                onClick = { onEvent(SettingsUiEvent.OnOpenSheet(SettingsCategorySheet.PLAYER)) },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            ZyroListRow(
                title = "Gestures",
                subtitle = if (gesturePrefs.gesturesEnabled) {
                    "Seek, brightness, volume, ${gesturePrefs.longPressBoostSpeed}x boost"
                } else {
                    "Gestures disabled"
                },
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Sliders) },
                trailing = { Chevron() },
                onClick = { onEvent(SettingsUiEvent.OnOpenSheet(SettingsCategorySheet.GESTURES)) },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            ZyroListRow(
                title = "Subtitles",
                subtitle = "${subtitlePrefs.fontSizeSp.toInt()} sp • " +
                    "${(subtitlePrefs.backgroundAlpha * PERCENT_MULTIPLIER).toInt()}% box opacity",
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Subtitles) },
                trailing = { Chevron() },
                onClick = { onEvent(SettingsUiEvent.OnOpenSheet(SettingsCategorySheet.SUBTITLES)) },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            ZyroListRow(
                title = "Rescan Media Library",
                subtitle = "Refresh MediaStore & SAF folders now",
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Refresh) },
                onClick = { onEvent(SettingsUiEvent.OnRescanLibrary) },
            )
        }
    }
}

@Composable
private fun PrivacyAndStorageSection(
    hiddenCount: Int,
    onEvent: (SettingsUiEvent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        ZyroSectionHeader(
            title = "Privacy & Storage",
            subtitle = "Offline-only architecture without telemetry",
        )
        ZyroCard(contentPadding = PaddingValues(0.dp)) {
            ZyroListRow(
                title = "Privacy",
                subtitle = "No accounts, ads, analytics, or INTERNET permission",
                leadingContent = {
                    SettingsRowBadge(
                        icon = ZyroIcons.Shield,
                        iconTint = ZyroTheme.colors.success,
                    )
                },
                trailing = {
                    ZyroBadge(
                        text = "Offline Only",
                        containerColor = ZyroTheme.colors.surfaceSubtle,
                        contentColor = ZyroTheme.colors.success,
                    )
                },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            ZyroListRow(
                title = "Hidden Media",
                subtitle = "$hiddenCount hidden video(s) • Excluded from library (not encrypted)",
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.EyeOff) },
                trailing = { Chevron() },
                onClick = {
                    onEvent(SettingsUiEvent.OnOpenSheet(SettingsCategorySheet.HIDDEN_MEDIA))
                },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            ZyroListRow(
                title = "Clear Thumbnail Cache",
                subtitle = "Evict cached video frame previews from memory and disk",
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Storage) },
                onClick = { onEvent(SettingsUiEvent.OnClearThumbnailCache) },
            )
        }
    }
}

@Composable
private fun AboutSection() {
    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        ZyroSectionHeader(title = "About")
        ZyroCard(contentPadding = PaddingValues(0.dp)) {
            ZyroListRow(
                title = "ZYRO",
                subtitle = "Play Without Limits. • Offline Video Player",
                leadingContent = {
                    ZyroBrandMark(size = ABOUT_BRAND_SIZE_DP.dp)
                },
                trailing = {
                    ZyroBadge(
                        text = "v1.1.1",
                        containerColor = ZyroTheme.colors.surfaceSubtle,
                        contentColor = ZyroTheme.colors.textSecondary,
                    )
                },
            )
        }
        Spacer(modifier = Modifier.height(ZyroTheme.spacing.xs))
    }
}

@Composable
private fun SettingsRowBadge(
    icon: ImageVector,
    iconTint: Color = ZyroTheme.colors.textSecondary,
    containerColor: Color = ZyroTheme.colors.surfaceSubtle,
) {
    ZyroIconBadge(
        icon = icon,
        size = SETTINGS_BADGE_SIZE_DP.dp,
        iconSize = SETTINGS_ICON_SIZE_DP.dp,
        containerColor = containerColor,
        iconTint = iconTint,
    )
}

@Composable
private fun Chevron() {
    Icon(
        imageVector = ZyroIcons.ChevronRight,
        contentDescription = null,
        tint = ZyroTheme.colors.textTertiary,
        modifier = Modifier.size(CHEVRON_ICON_SIZE_DP.dp),
    )
}

@Composable
private fun SettingsActiveSheet(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
) {
    when (uiState.activeSheet) {
        SettingsCategorySheet.PLAYER -> PlayerPreferencesSheet(
            prefs = uiState.settings.player,
            onUpdate = { onEvent(SettingsUiEvent.OnUpdatePlayerPreferences(it)) },
            onDismiss = { onEvent(SettingsUiEvent.OnDismissSheet) },
        )
        SettingsCategorySheet.GESTURES -> GesturePreferencesSheet(
            prefs = uiState.settings.gestures,
            onUpdate = { onEvent(SettingsUiEvent.OnUpdateGesturePreferences(it)) },
            onDismiss = { onEvent(SettingsUiEvent.OnDismissSheet) },
        )
        SettingsCategorySheet.SUBTITLES -> SubtitleStyleSheet(
            prefs = uiState.settings.subtitles,
            onUpdate = { onEvent(SettingsUiEvent.OnUpdateSubtitlePreferences(it)) },
            onDismiss = { onEvent(SettingsUiEvent.OnDismissSheet) },
        )
        SettingsCategorySheet.HIDDEN_MEDIA -> HiddenMediaSheet(
            items = uiState.hiddenMedia,
            onUnhide = { onEvent(SettingsUiEvent.OnUnhideMedia(it)) },
            onDismiss = { onEvent(SettingsUiEvent.OnDismissSheet) },
        )
        SettingsCategorySheet.NONE -> Unit
    }
}
