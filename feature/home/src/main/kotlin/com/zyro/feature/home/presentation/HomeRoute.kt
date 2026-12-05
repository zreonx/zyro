package com.zyro.feature.home.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zyro.core.common.media.MediaPermissions

@Composable
fun HomeRoute(
    onOpenPlayer: () -> Unit,
    onOpenFolders: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onEvent(HomeUiEvent.OnPermissionResult(granted))
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            val items = LocalMediaPickerHelper.resolveItems(context, uris)
            viewModel.onEvent(HomeUiEvent.OnVideosPicked(items))
            onOpenPlayer()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onEvent(
            HomeUiEvent.OnPermissionResult(MediaPermissions.hasVideoStoragePermission(context)),
        )
    }

    LaunchedEffect(uiState.isSettingsLoaded) {
        if (uiState.isSettingsLoaded && !uiState.hasPromptedInitialPermission) {
            val granted = MediaPermissions.hasVideoStoragePermission(context)
            if (!granted) {
                viewModel.onEvent(HomeUiEvent.OnMarkInitialPermissionPrompted)
                permissionLauncher.launch(MediaPermissions.requiredVideoPermission())
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val granted = MediaPermissions.hasVideoStoragePermission(context)
        if (granted != uiState.hasStoragePermission) {
            viewModel.onEvent(HomeUiEvent.OnPermissionResult(granted))
        }
    }

    HomeScreen(
        uiState = uiState,
        thumbnailLoader = viewModel.thumbnailLoader,
        onEvent = viewModel::onEvent,
        onRequestStoragePermission = {
            permissionLauncher.launch(MediaPermissions.requiredVideoPermission())
        },
        onPickVideosClick = { videoPickerLauncher.launch(arrayOf("video/*")) },
        onPlayVideoAndOpen = { video, queueSource ->
            viewModel.onEvent(HomeUiEvent.OnPlayVideo(video, queueSource))
            onOpenPlayer()
        },
        onPlaySelectedAndOpen = {
            viewModel.onEvent(HomeUiEvent.OnPlaySelectedQueue)
            onOpenPlayer()
        },
        onOpenFolders = onOpenFolders,
    )
}
