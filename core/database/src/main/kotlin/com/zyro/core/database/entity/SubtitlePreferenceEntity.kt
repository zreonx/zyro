package com.zyro.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subtitle_preferences")
data class SubtitlePreferenceEntity(
    @PrimaryKey
    @ColumnInfo(name = "media_id")
    val mediaId: String,
    @ColumnInfo(name = "external_subtitle_uri")
    val externalSubtitleUri: String?,
    @ColumnInfo(name = "track_language")
    val trackLanguage: String?,
    @ColumnInfo(name = "sync_offset_ms")
    val syncOffsetMs: Long,
    @ColumnInfo(name = "enabled")
    val enabled: Boolean,
)
