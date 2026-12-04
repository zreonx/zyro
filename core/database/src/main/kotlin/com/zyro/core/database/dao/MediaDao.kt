package com.zyro.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.zyro.core.database.entity.MediaFolderEntity
import com.zyro.core.database.entity.MediaItemEntity
import com.zyro.core.database.model.MediaWithMetadataRow
import kotlinx.coroutines.flow.Flow

@Dao
@Suppress("TooManyFunctions")
interface MediaDao {

    @Query(
        """
        SELECT m.*,
               p.position_ms AS progress_position_ms,
               p.duration_ms AS progress_duration_ms,
               p.completed AS progress_completed,
               p.updated_at_epoch_ms AS progress_updated_at_epoch_ms,
               CASE WHEN f.media_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               h.last_played_at_epoch_ms AS last_played_at_epoch_ms,
               h.play_count AS play_count
        FROM media_items m
        LEFT JOIN playback_progress p ON m.id = p.media_id
        LEFT JOIN favorites f ON m.id = f.media_id
        LEFT JOIN playback_history h ON m.id = h.media_id
        LEFT JOIN hidden_media hm ON m.id = hm.media_id
        WHERE m.is_accessible = 1 AND hm.media_id IS NULL
        ORDER BY m.date_added_epoch_sec DESC
        """,
    )
    fun observeVisibleLibraryMedia(): Flow<List<MediaWithMetadataRow>>

    @Query(
        """
        SELECT m.*,
               p.position_ms AS progress_position_ms,
               p.duration_ms AS progress_duration_ms,
               p.completed AS progress_completed,
               p.updated_at_epoch_ms AS progress_updated_at_epoch_ms,
               CASE WHEN f.media_id IS NOT NULL THEN 1 ELSE 0 END AS is_favorite,
               h.last_played_at_epoch_ms AS last_played_at_epoch_ms,
               h.play_count AS play_count
        FROM media_items m
        INNER JOIN playback_progress p ON m.id = p.media_id
        LEFT JOIN favorites f ON m.id = f.media_id
        LEFT JOIN playback_history h ON m.id = h.media_id
        LEFT JOIN hidden_media hm ON m.id = hm.media_id
        WHERE m.is_accessible = 1
          AND hm.media_id IS NULL
          AND p.completed = 0
          AND p.position_ms > 0
        ORDER BY p.updated_at_epoch_ms DESC
        LIMIT :limit
        """,
    )
    fun observeContinueWatching(limit: Int = 15): Flow<List<MediaWithMetadataRow>>

    @Query("SELECT * FROM media_folders ORDER BY name COLLATE NOCASE ASC")
    fun observeFolders(): Flow<List<MediaFolderEntity>>

    @Query("SELECT * FROM media_folders WHERE source_type = :sourceType")
    suspend fun getFoldersBySource(sourceType: String): List<MediaFolderEntity>

    @Upsert
    suspend fun upsertMediaItems(items: List<MediaItemEntity>)

    @Upsert
    suspend fun upsertFolders(folders: List<MediaFolderEntity>)

    @Query("UPDATE media_items SET is_accessible = 0 WHERE source_type = :sourceType")
    suspend fun markSourceItemsInaccessible(sourceType: String)

    @Query("UPDATE media_items SET is_accessible = 0 WHERE folder_id = :folderId")
    suspend fun markFolderItemsInaccessible(folderId: String)

    @Query("DELETE FROM media_folders WHERE source_type = :sourceType")
    suspend fun deleteFoldersBySource(sourceType: String)

    @Query("DELETE FROM media_folders WHERE id = :folderId")
    suspend fun deleteFolderById(folderId: String)

    @Transaction
    suspend fun replaceSourceSnapshot(
        sourceType: String,
        items: List<MediaItemEntity>,
        folders: List<MediaFolderEntity>,
        replaceFolders: Boolean,
    ) {
        markSourceItemsInaccessible(sourceType)
        if (items.isNotEmpty()) {
            upsertMediaItems(items)
        }
        if (replaceFolders) {
            deleteFoldersBySource(sourceType)
        }
        if (folders.isNotEmpty()) {
            upsertFolders(folders)
        }
    }

    @Transaction
    suspend fun removeSafFolder(folderId: String) {
        markFolderItemsInaccessible(folderId)
        deleteFolderById(folderId)
    }
}
