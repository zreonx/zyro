package com.zyro.data.media

import com.zyro.core.common.coroutines.Dispatcher
import com.zyro.core.common.coroutines.ZyroDispatchers
import com.zyro.core.database.dao.PlaylistDao
import com.zyro.core.database.entity.PlaylistEntity
import com.zyro.domain.media.PlaylistDetail
import com.zyro.domain.media.PlaylistRepository
import com.zyro.domain.media.PlaylistSummary
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao,
    @Dispatcher(ZyroDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : PlaylistRepository {

    override fun observePlaylists(): Flow<List<PlaylistSummary>> =
        playlistDao.observePlaylists().map { rows -> rows.map { it.toDomain() } }

    override fun observePlaylistDetail(playlistId: Long): Flow<PlaylistDetail?> = combine(
        playlistDao.observePlaylists(),
        playlistDao.observePlaylistItems(playlistId),
    ) { playlists, items ->
        val header = playlists.firstOrNull { it.id == playlistId } ?: return@combine null
        PlaylistDetail(
            id = header.id,
            name = header.name,
            items = items.map { it.mediaWithMetadata.toDomain() },
        )
    }

    override suspend fun createPlaylist(name: String): Long = withContext(ioDispatcher) {
        val now = System.currentTimeMillis()
        playlistDao.insertPlaylist(
            PlaylistEntity(
                name = name.trim().ifEmpty { "Untitled Playlist" },
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            ),
        )
    }

    override suspend fun renamePlaylist(playlistId: Long, name: String) = withContext(ioDispatcher) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            playlistDao.renamePlaylist(
                playlistId = playlistId,
                name = trimmed,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        }
    }

    override suspend fun deletePlaylist(playlistId: Long) = withContext(ioDispatcher) {
        playlistDao.deletePlaylist(playlistId)
    }

    override suspend fun addMediaToPlaylist(playlistId: Long, mediaIds: List<String>) =
        withContext(ioDispatcher) {
            if (mediaIds.isNotEmpty()) {
                playlistDao.addItemsToPlaylist(
                    playlistId = playlistId,
                    mediaIds = mediaIds.distinct(),
                    nowEpochMs = System.currentTimeMillis(),
                )
            }
        }

    override suspend fun removeMediaFromPlaylist(playlistId: Long, mediaId: String) =
        withContext(ioDispatcher) {
            playlistDao.removePlaylistItem(playlistId, mediaId)
            playlistDao.touchPlaylist(playlistId, System.currentTimeMillis())
        }

    override suspend fun movePlaylistItem(playlistId: Long, fromIndex: Int, toIndex: Int) =
        withContext(ioDispatcher) {
            playlistDao.moveItem(
                playlistId = playlistId,
                fromIndex = fromIndex,
                toIndex = toIndex,
                nowEpochMs = System.currentTimeMillis(),
            )
        }
}
