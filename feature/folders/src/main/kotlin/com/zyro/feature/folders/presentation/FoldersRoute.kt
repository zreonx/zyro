package com.zyro.feature.folders.presentation

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun FoldersRoute(
    onOpenPlayer: () -> Unit,
    viewModel: FoldersViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val treePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.onEvent(FoldersUiEvent.OnSafTreeGranted(uri.toString()))
        }
    }

    FoldersScreen(
        uiState = uiState,
        thumbnailLoader = viewModel.thumbnailLoader,
        onEvent = viewModel::onEvent,
        onAddSafFolder = { treePickerLauncher.launch(null) },
        onPlayVideoAndOpen = { video ->
            viewModel.onEvent(FoldersUiEvent.OnPlayVideo(video))
            onOpenPlayer()
        },
    )
}
