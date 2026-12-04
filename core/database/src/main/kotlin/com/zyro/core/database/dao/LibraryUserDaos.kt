package com.zyro.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.zyro.core.database.entity.FavoriteEntity
import com.zyro.core.database.entity.HiddenMediaEntity
import com.zyro.core.database.entity.PlaybackHistoryEntity
import com.zyro.core.database.entity.SubtitlePreferenceEntity
import com.zyro.core.database.model.MediaWithMetadataRow
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE media_id = :mediaId)")
    suspend fun isFavorite(mediaId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(entity: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE media_id = :mediaId")
    suspend fun deleteFavorite(mediaId: String)

    @Transaction
    suspend fun toggleFavorite(mediaId: String, nowEpochMs: Long): Boolean {
        return if (isFavorite(mediaId)) {
            deleteFavorite(mediaId)
            false
        } else {
            insertFavorite(FavoriteEntity(mediaId = mediaId, addedAtEpochMs = nowEpochMs))
            true
        }
    }
}

@Dao
interface HistoryDao {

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
        FROM playback_history h
        INNER JOIN media_items m ON m.id = h.media_id
        LEFT JOIN playback_progress p ON m.id = p.media_id
        LEFT JOIN favorites f ON m.id = f.media_id
        LEFT JOIN hidden_media hm ON m.id = hm.media_id
        WHERE m.is_accessible = 1 AND hm.media_id IS NULL
        ORDER BY h.last_played_at_epoch_ms DESC
        LIMIT :limit
        """,
    )
    fun observeRecentHistory(limit: Int = 50): Flow<List<MediaWithMetadataRow>>

    @Query("SELECT * FROM playback_history WHERE media_id = :mediaId")
    suspend fun getHistoryEntry(mediaId: String): PlaybackHistoryEntity?

    @Upsert
    suspend fun upsertHistory(entity: PlaybackHistoryEntity)

    @Query("DELETE FROM playback_history WHERE media_id = :mediaId")
    suspend fun deleteHistoryEntry(mediaId: String)

    @Query("DELETE FROM playback_history")
    suspend fun clearAllHistory()

    @Transaction
    suspend fun recordPlay(mediaId: String, playedAtEpochMs: Long) {
        val existing = getHistoryEntry(mediaId)
        upsertHistory(
            PlaybackHistoryEntity(
                mediaId = mediaId,
                lastPlayedAtEpochMs = playedAtEpochMs,
                playCount = (existing?.playCount ?: 0) + 1,
            ),
        )
    }
}

@Dao
interface SubtitlePreferenceDao {

    @Query("SELECT * FROM subtitle_preferences WHERE media_id = :mediaId")
    suspend fun getPreference(mediaId: String): SubtitlePreferenceEntity?

    @Upsert
    suspend fun upsertPreference(entity: SubtitlePreferenceEntity)
}

@Dao
interface HiddenMediaDao {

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
        FROM hidden_media hm
        INNER JOIN media_items m ON m.id = hm.media_id
        LEFT JOIN playback_progress p ON m.id = p.media_id
        LEFT JOIN favorites f ON m.id = f.media_id
        LEFT JOIN playback_history h ON m.id = h.media_id
        WHERE m.is_accessible = 1
        ORDER BY hm.hidden_at_epoch_ms DESC
        """,
    )
    fun observeHiddenMedia(): Flow<List<MediaWithMetadataRow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun hide(entity: HiddenMediaEntity)

    @Query("DELETE FROM hidden_media WHERE media_id = :mediaId")
    suspend fun unhide(mediaId: String)
}
