package com.zyro.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hidden_media")
data class HiddenMediaEntity(
    @PrimaryKey
    @ColumnInfo(name = "media_id")
    val mediaId: String,
    @ColumnInfo(name = "hidden_at_epoch_ms")
    val hiddenAtEpochMs: Long,
)
