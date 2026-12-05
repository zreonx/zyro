package com.zyro.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

@Immutable
@Suppress("LongParameterList")
data class ZyroStrings(
    // Navigation
    val navHome: String = "Home",
    val navFolders: String = "Folders",
    val navPlaylists: String = "Playlists",
    val navSettings: String = "Settings",

    // Home
    val allVideos: String = "All Videos",
    val localVideosSuffix: String = "local videos",
    val continueWatching: String = "Continue Watching",
    val resumeWhereYouLeftOff: String = "Resume where you left off",
    val resume: String = "Resume",
    val filterAll: String = "All",
    val filterFavorites: String = "Favorites",
    val filterUnwatched: String = "Unwatched",
    val filterInProgress: String = "In Progress",
    val searchPlaceholder: String = "Search videos or folders",
    val noMatchingVideos: String = "No matching videos",
    val openOrScanVideos: String = "Open or scan local videos",
    val openOrScanVideosDesc: String =
        "Pick files directly, add folders via Storage Access Framework, " +
            "or grant media access to index your offline library.",
    val openLocalVideos: String = "Open Local Videos",
    val discoverDeviceVideos: String = "Discover device videos",
    val discoverDeviceVideosSub: String = "Offline media indexing without internet access",
    val discoverDeviceVideosDesc: String =
        "Grant read-video access for automatic library discovery, or browse " +
            "explicitly selected folders via SAF.",
    val grantAccess: String = "Grant Access",
    val pickFile: String = "Pick File",
    val sortVideos: String = "Sort Videos",
    val sortVideosSub: String = "Choose ordering and field",
    val ascending: String = "Ascending",
    val descending: String = "Descending",
    val sortTitle: String = "Title",
    val sortDateAdded: String = "Date Added",
    val sortDuration: String = "Duration",
    val sortSize: String = "File Size",
    val recentlyPlayed: String = "Recently Played",
    val noHistory: String = "No history",
    val noHistoryRecorded: String = "No playback history recorded yet.",
    val clear: String = "Clear",
    val playNow: String = "Play Now",
    val addToFavorites: String = "Add to Favorites",
    val removeFromFavorites: String = "Remove from Favorites",
    val addToPlaylist: String = "Add to Playlist",
    val moveToPrivateVault: String = "Move to Private Vault",
    val moveToPrivateVaultSub: String = "Hides from library inside PIN-protected vault",

    // Folders
    val foldersTitle: String = "Folders",
    val foldersSubtitle: String = "Local & SAF directories",
    val noFoldersTitle: String = "No video folders indexed",
    val noFoldersDesc: String =
        "Add a directory via Storage Access Framework or grant video " +
            "storage access from Home to browse folders.",
    val addFolderSaf: String = "Add Folder (SAF)",
    val noVisibleFolderVideos: String = "No visible videos in folder",
    val noVisibleFolderVideosDesc: String =
        "This folder currently has no accessible or unhidden videos.",
    val videosLabel: String = "videos",

    // Playlists
    val playlistsTitle: String = "Playlists",
    val playlistsSubtitle: String = "Offline collections",
    val noPlaylistsTitle: String = "No playlists yet",
    val noPlaylistsDesc: String = "Create an offline playlist to organize and queue local videos.",
    val createPlaylist: String = "Create Playlist",
    val newPlaylist: String = "New Playlist",
    val renamePlaylist: String = "Rename Playlist",
    val playlistEmpty: String = "Playlist is empty",
    val playlistEmptyDesc: String = "Add videos from Home using media details or multi-selection.",
    val playAll: String = "Play All",
    val cancel: String = "Cancel",
    val save: String = "Save",
    val create: String = "Create",

    // Settings
    val settingsTitle: String = "Settings",
    val settingsSubtitle: String = "Appearance, playback pro tools, vault, and general",
    val appearance: String = "Appearance",
    val appearanceSubtitle: String = "Theme mode",
    val theme: String = "Theme",
    val themeSystem: String = "System",
    val themeLight: String = "Light",
    val themeDark: String = "Dark",
    val playerAndProFeatures: String = "Player & Pro Features",
    val playerAndProFeaturesSub: String =
        "All-format decoder, audio DSP, picture enhancer, gestures, and subtitles",
    val playerAndPlayback: String = "Player & Playback",
    val audioEqualizerAndBoost: String = "Audio Equalizer & Boost",
    val visualEnhancer: String = "Visual Enhancer",
    val gestures: String = "Gestures",
    val subtitles: String = "Subtitles",
    val libraryAndVault: String = "Library & Vault",
    val libraryAndVaultSub: String = "Private vault, wireless casting, media scanning, and cache",
    val privateVault: String = "Private Vault",
    val castAndWirelessDisplay: String = "Cast & Wireless Display",
    val castAndWirelessDisplaySub: String = "Smart View, Miracast & external display settings",
    val rescanMediaLibrary: String = "Rescan Media Library",
    val rescanMediaLibrarySub: String = "Refresh MediaStore & SAF folders now",
    val clearThumbnailCache: String = "Clear Thumbnail Cache",
    val clearThumbnailCacheSub: String = "Evict cached video frame previews from memory and disk",
    val general: String = "General",
    val settingsProperties: String = "Settings Properties",
    val settingsPropertiesSub: String = "View all active engine, playback, enhancer & vault properties",
    val language: String = "Language",
    val showHistory: String = "Show History",
    val showHistorySub: String = "Display Continue Watching & Recently Played on Home",
    val aboutZyro: String = "About ZYRO",
    val faq: String = "FAQ",
    val privacyPolicy: String = "Privacy Policy",
    val legalAndOpenSource: String = "Legal & Open Source",

    // Player
    val noVideoSelected: String = "No video selected",
    val lockedTapToUnlock: String = "Locked • Tap to unlock",
    val decoder: String = "Decoder",
    val queue: String = "Queue",
    val eq: String = "EQ",
    val enhance: String = "Enhance",
    val night: String = "Night",
    val mirror: String = "Mirror",
    val mute: String = "Mute",
    val muted: String = "Muted",
    val pip: String = "PiP",
    val capture: String = "Capture",
    val properties: String = "Properties",
    val bgOn: String = "BG On",
    val bgOff: String = "BG Off",
    val playbackSpeed: String = "Playback Speed",
    val playbackQueue: String = "Playback Queue",
    val audioTracks: String = "Audio Tracks",
    val moreOptions: String = "Playback Options",
    val mediaAndPlaybackProperties: String = "Media & Playback Properties",
    val reset: String = "Reset",
    val original: String = "Original",
    val enableEqualizer: String = "Enable Equalizer",
    val bassBoost: String = "Bass Boost",
    val volumeBoost: String = "Volume Boost",
    val nightVisionComfort: String = "Night Vision Comfort",
    val horizontalMirror: String = "Horizontal Mirror",
    val contrast: String = "Contrast",
    val saturation: String = "Saturation",
    val colorWarmth: String = "Color Warmth",
    val audioOnlyMode: String = "Audio-Only Mode",
    val decoderEngine: String = "Decoder Engine",
    val rotate: String = "Rotate",
    val sleepTimer: String = "Sleep Timer",
    val off: String = "Off",
    val aspectRatio: String = "ASPECT RATIO",
    val playbackError: String = "Playback Error",
    val retry: String = "Retry",
    val goBack: String = "Go Back",
    val noVideoLoaded: String = "No video loaded",
    val noVideoLoadedDesc: String = "Select a local video from Home or open a file to begin playback.",
)

val EnglishZyroStrings = ZyroStrings()

val LocalZyroStrings = staticCompositionLocalOf { EnglishZyroStrings }

fun resolveZyroStrings(languageCode: String): ZyroStrings {
    val effectiveCode = if (languageCode == "system") {
        Locale.getDefault().language.lowercase(Locale.US)
    } else {
        languageCode.lowercase(Locale.US)
    }
    return when {
        effectiveCode.startsWith("es") -> SpanishZyroStrings
        effectiveCode.startsWith("fr") -> FrenchZyroStrings
        effectiveCode.startsWith("de") -> GermanZyroStrings
        effectiveCode.startsWith("ja") -> JapaneseZyroStrings
        effectiveCode.startsWith("ko") -> KoreanZyroStrings
        effectiveCode.startsWith("zh") -> ChineseZyroStrings
        else -> EnglishZyroStrings
    }
}
