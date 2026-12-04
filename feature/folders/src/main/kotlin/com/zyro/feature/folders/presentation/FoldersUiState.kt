package com.zyro.feature.folders.presentation

import androidx.compose.runtime.Immutable
import com.zyro.domain.media.VideoFolder
import com.zyro.domain.media.VideoMedia

@Immutable
data class FoldersUiState(
    val folders: List<VideoFolder> = emptyList(),
    val selectedFolder: VideoFolder? = null,
    val folderVideos: List<VideoMedia> = emptyList(),
    val isScanning: Boolean = false,
)
