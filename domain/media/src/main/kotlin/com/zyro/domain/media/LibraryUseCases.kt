package com.zyro.domain.media

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveLibraryVideosUseCase @Inject constructor(
    private val repository: MediaLibraryRepository,
) {
    operator fun invoke(): Flow<List<VideoMedia>> = repository.observeLibraryVideos()
}

class ObserveContinueWatchingUseCase @Inject constructor(
    private val repository: MediaLibraryRepository,
) {
    operator fun invoke(): Flow<List<VideoMedia>> = repository.observeContinueWatching()
}

class ObserveRecentHistoryUseCase @Inject constructor(
    private val repository: MediaLibraryRepository,
) {
    operator fun invoke(): Flow<List<VideoMedia>> = repository.observeRecentHistory()
}

class ObserveFoldersUseCase @Inject constructor(
    private val repository: MediaLibraryRepository,
) {
    operator fun invoke(): Flow<List<VideoFolder>> = repository.observeFolders()
}

class ScanMediaLibraryUseCase @Inject constructor(
    private val repository: MediaLibraryRepository,
) {
    suspend operator fun invoke(): LibraryScanResult = repository.scanLibrary()
}

class AddSafFolderUseCase @Inject constructor(
    private val repository: MediaLibraryRepository,
) {
    suspend operator fun invoke(treeUri: String): LibraryScanResult = repository.addSafFolder(treeUri)
}

class RemoveSafFolderUseCase @Inject constructor(
    private val repository: MediaLibraryRepository,
) {
    suspend operator fun invoke(folderId: String) = repository.removeSafFolder(folderId)
}

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: MediaLibraryRepository,
) {
    suspend operator fun invoke(mediaId: String): Boolean = repository.toggleFavorite(mediaId)
}

class ClearHistoryUseCase @Inject constructor(
    private val repository: MediaLibraryRepository,
) {
    suspend operator fun invoke() = repository.clearHistory()
}

class SavePlaybackProgressUseCase @Inject constructor(
    private val repository: PlaybackProgressRepository,
) {
    suspend operator fun invoke(
        mediaId: String,
        positionMs: Long,
        durationMs: Long,
        recordHistory: Boolean,
    ) {
        repository.saveProgress(
            mediaId = mediaId,
            positionMs = positionMs,
            durationMs = durationMs,
            recordHistory = recordHistory,
        )
    }
}

class GetPlaybackProgressUseCase @Inject constructor(
    private val repository: PlaybackProgressRepository,
) {
    suspend operator fun invoke(mediaId: String): Long = repository.getProgressPositionMs(mediaId)
}
