package com.zyro.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.zyro.core.database.entity.PlaylistEntity
import com.zyro.core.database.entity.PlaylistItemEntity
import com.zyro.core.database.model.PlaylistItemWithMediaRow
import com.zyro.core.database.model.PlaylistSummaryRow
import kotlinx.coroutines.flow.Flow

@Dao
@Suppress("TooManyFunctions")
interface PlaylistDao {

    @Query(
        """
        SELECT p.id, p.name, p.created_at_epoch_ms, p.updated_at_epoch_ms,
               COUNT(pi.id) AS item_count
        FROM playlists p
        LEFT JOIN playlist_items pi ON p.id = pi.playlist_id
        GROUP BY p.id
        ORDER BY p.updated_at_epoch_ms DESC
        """,
    )
    fun observePlaylists(): Flow<List<PlaylistSummaryRow>>

    @Query(
        """
        SELECT pi.id AS playlist_item_id,
               pi.playlist_id AS playlist_id,
               pi.position AS position,
               m.*,
               p.position_ms AS progress_position_ms,
               p.duration_ms AS progress_duration_ms,
               p.completed AS progress_completed,
               p.updated_at_epoch_ms AS progress_updated_at_epoch_ms,
               CASE WHEN f.media_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               h.last_played_at_epoch_ms AS last_played_at_epoch_ms,
               h.play_count AS play_count
        FROM playlist_items pi
        INNER JOIN media_items m ON m.id = pi.media_id
        LEFT JOIN playback_progress p ON m.id = p.media_id
        LEFT JOIN favorites f ON m.id = f.media_id
        LEFT JOIN playback_history h ON m.id = h.media_id
        WHERE pi.playlist_id = :playlistId AND m.is_accessible = 1
        ORDER BY pi.position ASC
        """,
    )
    fun observePlaylistItems(playlistId: Long): Flow<List<PlaylistItemWithMediaRow>>

    @Insert
    suspend fun insertPlaylist(entity: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name, updated_at_epoch_ms = :updatedAtEpochMs WHERE id = :playlistId")
    suspend fun renamePlaylist(playlistId: Long, name: String, updatedAtEpochMs: Long)

    @Query("UPDATE playlists SET updated_at_epoch_ms = :updatedAtEpochMs WHERE id = :playlistId")
    suspend fun touchPlaylist(playlistId: Long, updatedAtEpochMs: Long)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("SELECT COALESCE(MAX(position), -1) FROM playlist_items WHERE playlist_id = :playlistId")
    suspend fun getMaxPosition(playlistId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlaylistItems(items: List<PlaylistItemEntity>)

    @Query("DELETE FROM playlist_items WHERE playlist_id = :playlistId AND media_id = :mediaId")
    suspend fun removePlaylistItem(playlistId: Long, mediaId: String)

    @Query("SELECT * FROM playlist_items WHERE playlist_id = :playlistId ORDER BY position ASC")
    suspend fun getPlaylistItemsRaw(playlistId: Long): List<PlaylistItemEntity>

    @Query("UPDATE playlist_items SET position = :position WHERE id = :itemId")
    suspend fun updateItemPosition(itemId: Long, position: Int)

    @Transaction
    suspend fun addItemsToPlaylist(
        playlistId: Long,
        mediaIds: List<String>,
        nowEpochMs: Long,
    ) {
        var nextPosition = getMaxPosition(playlistId) + 1
        val entities = mediaIds.map { mediaId ->
            PlaylistItemEntity(
                playlistId = playlistId,
                mediaId = mediaId,
                position = nextPosition++,
                addedAtEpochMs = nowEpochMs,
            )
        }
        insertPlaylistItems(entities)
        touchPlaylist(playlistId, nowEpochMs)
    }

    @Transaction
    suspend fun moveItem(
        playlistId: Long,
        fromIndex: Int,
        toIndex: Int,
        nowEpochMs: Long,
    ) {
        val current = getPlaylistItemsRaw(playlistId).toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) {
            return
        }
        val moved = current.removeAt(fromIndex)
        current.add(toIndex, moved)
        current.forEachIndexed { index, item ->
            if (item.position != index) {
                updateItemPosition(item.id, index)
            }
        }
        touchPlaylist(playlistId, nowEpochMs)
    }
}
