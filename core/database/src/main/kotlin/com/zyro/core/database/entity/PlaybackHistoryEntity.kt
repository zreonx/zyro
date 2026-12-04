package com.zyro.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "playback_history",
    indices = [Index(value = ["last_played_at_epoch_ms"])],
)
data class PlaybackHistoryEntity(
    @PrimaryKey
    @ColumnInfo(name = "media_id")
    val mediaId: String,
    @ColumnInfo(name = "last_played_at_epoch_ms")
    val lastPlayedAtEpochMs: Long,
    @ColumnInfo(name = "play_count")
    val playCount: Int,
)
