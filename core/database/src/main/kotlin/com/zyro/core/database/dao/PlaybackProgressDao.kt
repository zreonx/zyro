package com.zyro.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.zyro.core.database.entity.PlaybackProgressEntity

@Dao
interface PlaybackProgressDao {

    @Query("SELECT * FROM playback_progress WHERE media_id = :mediaId")
    suspend fun getProgress(mediaId: String): PlaybackProgressEntity?

    @Upsert
    suspend fun upsertProgress(entity: PlaybackProgressEntity)

    @Query("DELETE FROM playback_progress WHERE media_id = :mediaId")
    suspend fun deleteProgress(mediaId: String)
}
