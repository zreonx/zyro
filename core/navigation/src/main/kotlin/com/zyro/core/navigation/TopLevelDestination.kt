package com.zyro.core.navigation

/**
 * Primary bottom-navigation destinations in ZYRO.
 */
enum class TopLevelDestination(
    val route: ZyroRoute,
    val label: String,
) {
    HOME(
        route = ZyroRoute.HomeRoute,
        label = "Home",
    ),
    FOLDERS(
        route = ZyroRoute.FoldersRoute,
        label = "Folders",
    ),
    PLAYLISTS(
        route = ZyroRoute.PlaylistsRoute,
        label = "Playlists",
    ),
    SETTINGS(
        route = ZyroRoute.SettingsRoute,
        label = "Settings",
    ),
}
