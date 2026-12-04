package com.zyro.feature.folders.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.zyro.core.navigation.ZyroRoute
import com.zyro.feature.folders.presentation.FoldersRoute

fun NavGraphBuilder.foldersScreen(
    onOpenPlayer: () -> Unit,
) {
    composable<ZyroRoute.FoldersRoute> {
        FoldersRoute(onOpenPlayer = onOpenPlayer)
    }
}
