package com.zyro.core.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe top-level and feature navigation routes for ZYRO.
 */
sealed interface ZyroRoute {
    @Serializable
    data object HomeRoute : ZyroRoute

    @Serializable
    data object FoldersRoute : ZyroRoute

    @Serializable
    data object PlaylistsRoute : ZyroRoute

    @Serializable
    data object SettingsRoute : ZyroRoute

    @Serializable
    data object PlayerRoute : ZyroRoute
}
