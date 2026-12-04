package com.zyro.feature.folders.presentation

import com.zyro.domain.media.VideoFolder
import com.zyro.domain.media.VideoMedia

sealed interface FoldersUiEvent {
    data class OnSelectFolder(val folder: VideoFolder) : FoldersUiEvent
    data object OnBackToFolders : FoldersUiEvent
    data class OnSafTreeGranted(val treeUri: String) : FoldersUiEvent
    data class OnRemoveSafFolder(val folderId: String) : FoldersUiEvent
    data object OnRescan : FoldersUiEvent
    data class OnPlayVideo(val video: VideoMedia) : FoldersUiEvent
}
