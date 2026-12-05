package com.zyro.feature.settings.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.zyro.core.navigation.ZyroRoute
import com.zyro.feature.settings.presentation.SettingsRoute

fun NavGraphBuilder.settingsScreen(
    onOpenPlayer: () -> Unit = {},
) {
    composable<ZyroRoute.SettingsRoute> {
        SettingsRoute(onOpenPlayer = onOpenPlayer)
    }
}
