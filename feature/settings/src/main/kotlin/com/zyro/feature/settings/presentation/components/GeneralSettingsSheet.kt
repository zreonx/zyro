package com.zyro.feature.settings.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.component.ZyroBadge
import com.zyro.core.designsystem.component.ZyroBrandMark
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroModalBottomSheet
import com.zyro.core.designsystem.component.ZyroSheetHeader
import com.zyro.core.designsystem.component.ZyroSwitch
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.AppLanguage
import com.zyro.core.model.GeneralPreferences

private const val ABOUT_BRAND_SIZE_DP = 40
private const val CHECK_ICON_SIZE_DP = 18
private const val CHEVRON_ICON_SIZE_DP = 18

private enum class GeneralSubPage {
    MAIN,
    LANGUAGE,
    FAQ,
    PRIVACY_POLICY,
    LEGAL,
}

private val FAQ_ENTRIES = listOf(
    "What video and audio formats are supported?" to
        "ZYRO bundles Media3 ExoPlayer with NextLib FFmpeg decoders, supporting MP4, MKV, AVI, " +
        "MOV, FLV, WMV, TS, M2TS, WebM, RMVB, H.264, HEVC, VP9, AV1, AC3, EAC3, DTS, TrueHD, and ASS/SSA.",
    "What is the difference between HW+, HW, and SW decoder modes?" to
        "HW+ (Auto) prefers hardware acceleration and falls back cleanly to software FFmpeg for " +
        "unsupported streams. Hardware uses only device MediaCodec. Software uses FFmpeg decoders.",
    "How does Private Vault protect hidden videos?" to
        "Videos moved to the Private Vault are excluded from Home, Folders, Playlists, and History " +
        "and require your 4-digit PBKDF2-HMAC-SHA256 PIN inside Settings.",
    "How do I cast or mirror my video without internet?" to
        "Tap the Cast icon in the player or Library & Vault settings to open system Wireless " +
        "Display / Smart View / Miracast, or connect over USB-C HDMI.",
)

/**
 * Unified General settings sheet consolidating Language, Show History, About, Version,
 * FAQ, Privacy Policy, and Legal notices.
 */
@Composable
fun GeneralSettingsSheet(
    prefs: GeneralPreferences,
    versionName: String,
    onUpdate: ((GeneralPreferences) -> GeneralPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    var subPage by remember { mutableStateOf(GeneralSubPage.MAIN) }

    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        when (subPage) {
            GeneralSubPage.MAIN -> GeneralMainContent(
                prefs = prefs,
                versionName = versionName,
                onToggleShowHistory = { enabled ->
                    onUpdate { it.copy(showHistory = enabled) }
                },
                onNavigate = { subPage = it },
            )
            GeneralSubPage.LANGUAGE -> GeneralLanguageContent(
                selected = prefs.language,
                onSelect = { lang ->
                    onUpdate { it.copy(language = lang) }
                    subPage = GeneralSubPage.MAIN
                },
                onBack = { subPage = GeneralSubPage.MAIN },
            )
            GeneralSubPage.FAQ -> GeneralInfoListPage(
                title = "Frequently Asked Questions",
                entries = FAQ_ENTRIES,
                onBack = { subPage = GeneralSubPage.MAIN },
            )
            GeneralSubPage.PRIVACY_POLICY -> GeneralTextPage(
                title = "Privacy Policy",
                paragraphs = listOf(
                    "ZYRO is strictly offline-first and declares zero INTERNET permission.",
                    "All media scanning, playlists, playback history, equalizer profiles, and " +
                        "Private Vault PIN hashes are stored locally on your device.",
                    "ZYRO never uploads telemetry, crash logs, analytics, ads, or media filenames " +
                        "to any external server.",
                ),
                onBack = { subPage = GeneralSubPage.MAIN },
            )
            GeneralSubPage.LEGAL -> GeneralTextPage(
                title = "Legal & Open Source",
                paragraphs = listOf(
                    "ZYRO v$versionName — Offline Android Video Player.",
                    "Built with Kotlin, Jetpack Compose, Material 3, AndroidX Media3, Room, " +
                        "DataStore, Hilt, and NextLib FFmpeg Media3 extensions.",
                    "FFmpeg libraries are dynamically linked under LGPL/GPL compliance terms " +
                        "matching NextLib build configurations.",
                ),
                onBack = { subPage = GeneralSubPage.MAIN },
            )
        }
    }
}

@Composable
private fun GeneralMainContent(
    prefs: GeneralPreferences,
    versionName: String,
    onToggleShowHistory: (Boolean) -> Unit,
    onNavigate: (GeneralSubPage) -> Unit,
) {
    ZyroSheetHeader(
        title = "General",
        subtitle = "Language, history, about, FAQ, privacy policy & legal",
    )
    ZyroDivider(color = ZyroTheme.colors.borderSubtle)
    LazyColumn(contentPadding = PaddingValues(vertical = ZyroTheme.spacing.xs)) {
        item(key = "language") {
            ZyroListRow(
                title = "Language",
                subtitle = prefs.language.displayName,
                leadingIcon = ZyroIcons.Globe,
                trailing = { GeneralChevron() },
                onClick = { onNavigate(GeneralSubPage.LANGUAGE) },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        }
        item(key = "show_history") {
            ZyroListRow(
                title = "Show History",
                subtitle = "Display Continue Watching & Recently Played on Home",
                leadingIcon = ZyroIcons.History,
                trailing = {
                    ZyroSwitch(
                        checked = prefs.showHistory,
                        onCheckedChange = onToggleShowHistory,
                    )
                },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        }
        item(key = "about_version") {
            ZyroListRow(
                title = "About ZYRO",
                subtitle = "Play Without Limits. • Offline All-Format Player",
                leadingContent = {
                    ZyroBrandMark(size = ABOUT_BRAND_SIZE_DP.dp)
                },
                trailing = {
                    ZyroBadge(
                        text = "v$versionName",
                        containerColor = ZyroTheme.colors.surfaceSubtle,
                        contentColor = ZyroTheme.colors.textSecondary,
                    )
                },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        }
        item(key = "faq") {
            ZyroListRow(
                title = "FAQ",
                subtitle = "Formats, decoders, Private Vault, and casting help",
                leadingIcon = ZyroIcons.HelpCircle,
                trailing = { GeneralChevron() },
                onClick = { onNavigate(GeneralSubPage.FAQ) },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        }
        item(key = "privacy_policy") {
            ZyroListRow(
                title = "Privacy Policy",
                subtitle = "Zero INTERNET permission & local-only storage",
                leadingIcon = ZyroIcons.Shield,
                trailing = { GeneralChevron() },
                onClick = { onNavigate(GeneralSubPage.PRIVACY_POLICY) },
            )
            ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        }
        item(key = "legal") {
            ZyroListRow(
                title = "Legal & Open Source",
                subtitle = "Licenses and third-party notices",
                leadingIcon = ZyroIcons.FileText,
                trailing = { GeneralChevron() },
                onClick = { onNavigate(GeneralSubPage.LEGAL) },
            )
        }
    }
}

@Composable
private fun GeneralLanguageContent(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onBack: () -> Unit,
) {
    SubPageHeader(title = "Language", onBack = onBack)
    ZyroDivider(color = ZyroTheme.colors.borderSubtle)
    LazyColumn(contentPadding = PaddingValues(vertical = ZyroTheme.spacing.xs)) {
        items(items = AppLanguage.entries, key = { it.name }) { lang ->
            ZyroListRow(
                title = lang.displayName,
                subtitle = lang.code,
                trailing = if (lang == selected) {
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
                onClick = { onSelect(lang) },
            )
        }
    }
}

@Composable
private fun GeneralInfoListPage(
    title: String,
    entries: List<Pair<String, String>>,
    onBack: () -> Unit,
) {
    SubPageHeader(title = title, onBack = onBack)
    ZyroDivider(color = ZyroTheme.colors.borderSubtle)
    LazyColumn(
        contentPadding = PaddingValues(ZyroTheme.spacing.xl),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.lg),
    ) {
        items(entries) { (question, answer) ->
            Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs)) {
                Text(
                    text = question,
                    style = ZyroTheme.typography.bodyLarge,
                    color = ZyroTheme.colors.textPrimary,
                )
                Text(
                    text = answer,
                    style = ZyroTheme.typography.body,
                    color = ZyroTheme.colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun GeneralTextPage(
    title: String,
    paragraphs: List<String>,
    onBack: () -> Unit,
) {
    SubPageHeader(title = title, onBack = onBack)
    ZyroDivider(color = ZyroTheme.colors.borderSubtle)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(ZyroTheme.spacing.xl),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
    ) {
        paragraphs.forEach { text ->
            Text(
                text = text,
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textSecondary,
            )
        }
    }
}

@Composable
private fun SubPageHeader(title: String, onBack: () -> Unit) {
    ZyroSheetHeader(
        title = title,
        trailing = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = ZyroIcons.ArrowBack,
                    contentDescription = "Back",
                    tint = ZyroTheme.colors.textPrimary,
                    modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                )
            }
        },
    )
}

@Composable
private fun GeneralChevron() {
    Icon(
        imageVector = ZyroIcons.ChevronRight,
        contentDescription = null,
        tint = ZyroTheme.colors.textTertiary,
        modifier = Modifier.size(CHEVRON_ICON_SIZE_DP.dp),
    )
}
