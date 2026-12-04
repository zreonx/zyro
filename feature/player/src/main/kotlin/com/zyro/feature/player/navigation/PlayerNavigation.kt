package com.zyro.feature.player.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.zyro.core.navigation.ZyroRoute
import com.zyro.feature.player.presentation.PlayerRoute

fun NavGraphBuilder.playerScreen(
    onBack: () -> Unit,
    isInPipMode: Boolean = false,
    onEnterPip: () -> Unit = {},
) {
    composable<ZyroRoute.PlayerRoute> {
        PlayerRoute(
            onBack = onBack,
            isInPipMode = isInPipMode,
            onEnterPip = onEnterPip,
        )
    }
}
