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
import com.zyro.feature.settings.presentation.components.GeneralSettingsSheet
import com.zyro.feature.settings.presentation.components.GesturePreferencesSheet
import com.zyro.feature.settings.presentation.components.PlayerPreferencesSheet
import com.zyro.feature.settings.presentation.components.SettingsEqualizerSheet
import com.zyro.feature.settings.presentation.components.SettingsVisualEnhancerSheet
import com.zyro.feature.settings.presentation.components.SubtitleStyleSheet
import com.zyro.feature.settings.presentation.components.VaultPinSheet

private const val SETTINGS_BADGE_SIZE_DP = 36
private const val SETTINGS_ICON_SIZE_DP = 18
private const val CHEVRON_ICON_SIZE_DP = 18
private const val PERCENT_MULTIPLIER = 100
private const val BASE_VOLUME_PERCENT = 100
private const val APP_VERSION_NAME = "2.0.1"

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
    modifier: Modifier = Modifier,
    onOpenSystemCast: () -> Unit = {},
    onOpenPlayer: () -> Unit = {},
) {
    val isDynamicColorSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZyroTheme.colors.background),
    ) {
        ZyroTopBar(
            title = "Settings",
            subtitle = "Appearance, playback pro tools, vault, and general",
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
                    PlaybackAndProSection(
                        uiState = uiState,
                        onEvent = onEvent,
                    )
                }

                item(key = "library_vault_section") {
                    LibraryAndVaultSection(
                        uiState = uiState,
                        onEvent = onEvent,
                        onOpenSystemCast = onOpenSystemCast,
                    )
                }

                item(key = "general_section") {
                    GeneralSection(
                        uiState = uiState,
                        onOpenGeneral = {
                            onEvent(SettingsUiEvent.OnOpenSheet(SettingsCategorySheet.GENERAL))
                        },
                    )
                }
            }
        }
    }

    SettingsActiveSheet(
        uiState = uiState,
        onEvent = onEvent,
        onOpenPlayer = onOpenPlayer,
    )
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
private fun PlaybackAndProSection(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
) {
    val playerPrefs = uiState.settings.player
    val eqPrefs = uiState.settings.equalizer
    val visualPrefs = uiState.settings.visualEnhancer
    val gesturePrefs = uiState.settings.gestures
    val subtitlePrefs = uiState.settings.subtitles

    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        ZyroSectionHeader(
            title = "Player & Pro Features",
            subtitle = "All-format decoder, audio DSP, picture enhancer, gestures, and subtitles",
        )
        ZyroCard(contentPadding = PaddingValues(0.dp)) {
            ZyroListRow(
                title = "Player & Playback",
                subtitle = "${playerPrefs.decoderMode.displayName} • ${playerPrefs.defaultSpeed}x • " +
                    "${playerPrefs.seekStepSeconds}s skip",
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Play) },
                trailing = { Chevron() },
                onClick = { onEvent(SettingsUiEvent.OnOpenSheet(SettingsCategorySheet.PLAYER)) },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            ZyroListRow(
                title = "Audio Equalizer & Boost",
                subtitle = if (eqPrefs.enabled) {
                    "${eqPrefs.preset.displayName} • ${BASE_VOLUME_PERCENT + eqPrefs.volumeBoostPercent}% volume"
                } else {
                    "Off • 5-band EQ & loudness boost"
                },
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Equalizer) },
                trailing = { Chevron() },
                onClick = { onEvent(SettingsUiEvent.OnOpenSheet(SettingsCategorySheet.EQUALIZER)) },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            ZyroListRow(
                title = "Visual Enhancer",
                subtitle = "${visualPrefs.preset.displayName}" +
                    if (visualPrefs.nightModeEnabled) " • Night Vision" else "",
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Sparkles) },
                trailing = { Chevron() },
                onClick = {
                    onEvent(SettingsUiEvent.OnOpenSheet(SettingsCategorySheet.VISUAL_ENHANCER))
                },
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
        }
    }
}

@Composable
private fun LibraryAndVaultSection(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
    onOpenSystemCast: () -> Unit,
) {
    val hiddenCount = uiState.hiddenMedia.size
    val pinConfigured = uiState.settings.vault.isPinEnabled

    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        ZyroSectionHeader(
            title = "Library & Vault",
            subtitle = "Private vault, wireless casting, media scanning, and cache",
        )
        ZyroCard(contentPadding = PaddingValues(0.dp)) {
            ZyroListRow(
                title = "Private Vault",
                subtitle = "$hiddenCount hidden video(s) • " +
                    if (pinConfigured) "PIN locked" else "Set a 4-digit PIN",
                leadingContent = {
                    SettingsRowBadge(
                        icon = ZyroIcons.Vault,
                        iconTint = ZyroTheme.colors.accent,
                        containerColor = ZyroTheme.colors.accentContainer,
                    )
                },
                trailing = { Chevron() },
                onClick = { onEvent(SettingsUiEvent.OnOpenSheet(SettingsCategorySheet.VAULT)) },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            ZyroListRow(
                title = "Cast & Wireless Display",
                subtitle = "Smart View, Miracast & external display settings",
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Cast) },
                trailing = { Chevron() },
                onClick = onOpenSystemCast,
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
            ZyroListRow(
                title = "Rescan Media Library",
                subtitle = "Refresh MediaStore & SAF folders now",
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Refresh) },
                onClick = { onEvent(SettingsUiEvent.OnRescanLibrary) },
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
private fun GeneralSection(
    uiState: SettingsUiState,
    onOpenGeneral: () -> Unit,
) {
    val general = uiState.settings.general
    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        ZyroSectionHeader(title = "General")
        ZyroCard(contentPadding = PaddingValues(0.dp)) {
            ZyroListRow(
                title = "General",
                subtitle = "${general.language.displayName} • About, Version, FAQ, Privacy Policy & Legal",
                leadingContent = { SettingsRowBadge(icon = ZyroIcons.Info) },
                trailing = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                    ) {
                        ZyroBadge(
                            text = "v$APP_VERSION_NAME",
                            containerColor = ZyroTheme.colors.surfaceSubtle,
                            contentColor = ZyroTheme.colors.textSecondary,
                        )
                        Chevron()
                    }
                },
                onClick = onOpenGeneral,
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
    onOpenPlayer: () -> Unit,
) {
    when (uiState.activeSheet) {
        SettingsCategorySheet.PLAYER -> PlayerPreferencesSheet(
            prefs = uiState.settings.player,
            onUpdate = { onEvent(SettingsUiEvent.OnUpdatePlayerPreferences(it)) },
            onDismiss = { onEvent(SettingsUiEvent.OnDismissSheet) },
        )
        SettingsCategorySheet.EQUALIZER -> SettingsEqualizerSheet(
            prefs = uiState.settings.equalizer,
            onUpdate = { onEvent(SettingsUiEvent.OnUpdateEqualizerPreferences(it)) },
            onDismiss = { onEvent(SettingsUiEvent.OnDismissSheet) },
        )
        SettingsCategorySheet.VISUAL_ENHANCER -> SettingsVisualEnhancerSheet(
            prefs = uiState.settings.visualEnhancer,
            onUpdate = { onEvent(SettingsUiEvent.OnUpdateVisualEnhancerPreferences(it)) },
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
        SettingsCategorySheet.VAULT -> VaultPinSheet(
            vaultPrefs = uiState.settings.vault,
            hiddenItems = uiState.hiddenMedia,
            isUnlocked = uiState.isVaultUnlocked,
            vaultError = uiState.vaultError,
            onUnlockWithPin = { pin -> onEvent(SettingsUiEvent.OnUnlockVault(pin)) },
            onSetupPin = { pin -> onEvent(SettingsUiEvent.OnSetupVaultPin(pin)) },
            onClearPin = { onEvent(SettingsUiEvent.OnClearVaultPin) },
            onClearError = { onEvent(SettingsUiEvent.OnClearVaultError) },
            onPlayVaultVideo = { video ->
                onEvent(SettingsUiEvent.OnPlayVaultVideo(video))
                onOpenPlayer()
            },
            onRestoreVideo = { id -> onEvent(SettingsUiEvent.OnUnhideMedia(id)) },
            onDismiss = { onEvent(SettingsUiEvent.OnDismissSheet) },
        )
        SettingsCategorySheet.GENERAL -> GeneralSettingsSheet(
            prefs = uiState.settings.general,
            versionName = APP_VERSION_NAME,
            onUpdate = { onEvent(SettingsUiEvent.OnUpdateGeneralPreferences(it)) },
            onDismiss = { onEvent(SettingsUiEvent.OnDismissSheet) },
        )
        SettingsCategorySheet.NONE -> Unit
    }
}
