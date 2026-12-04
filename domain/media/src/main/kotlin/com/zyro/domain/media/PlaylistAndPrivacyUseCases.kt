package com.zyro.domain.media

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePlaylistsUseCase @Inject constructor(
    private val repository: PlaylistRepository,
) {
    operator fun invoke(): Flow<List<PlaylistSummary>> = repository.observePlaylists()
}

class ObservePlaylistDetailUseCase @Inject constructor(
    private val repository: PlaylistRepository,
) {
    operator fun invoke(playlistId: Long): Flow<PlaylistDetail?> =
        repository.observePlaylistDetail(playlistId)
}

class CreatePlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository,
) {
    suspend operator fun invoke(name: String): Long = repository.createPlaylist(name)
}

class RenamePlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository,
) {
    suspend operator fun invoke(playlistId: Long, name: String) =
        repository.renamePlaylist(playlistId, name)
}

class DeletePlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository,
) {
    suspend operator fun invoke(playlistId: Long) = repository.deletePlaylist(playlistId)
}

class AddMediaToPlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository,
) {
    suspend operator fun invoke(playlistId: Long, mediaIds: List<String>) =
        repository.addMediaToPlaylist(playlistId, mediaIds)
}

class RemoveMediaFromPlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository,
) {
    suspend operator fun invoke(playlistId: Long, mediaId: String) =
        repository.removeMediaFromPlaylist(playlistId, mediaId)
}

class MovePlaylistItemUseCase @Inject constructor(
    private val repository: PlaylistRepository,
) {
    suspend operator fun invoke(playlistId: Long, fromIndex: Int, toIndex: Int) =
        repository.movePlaylistItem(playlistId, fromIndex, toIndex)
}

class ObserveHiddenMediaUseCase @Inject constructor(
    private val repository: HiddenMediaRepository,
) {
    operator fun invoke(): Flow<List<VideoMedia>> = repository.observeHiddenMedia()
}

class HideMediaUseCase @Inject constructor(
    private val repository: HiddenMediaRepository,
) {
    suspend operator fun invoke(mediaIds: List<String>) = repository.hideMedia(mediaIds)
}

class UnhideMediaUseCase @Inject constructor(
    private val repository: HiddenMediaRepository,
) {
    suspend operator fun invoke(mediaId: String) = repository.unhideMedia(mediaId)
}
