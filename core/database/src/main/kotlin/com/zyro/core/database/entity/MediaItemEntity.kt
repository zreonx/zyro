package com.zyro.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "media_items",
    indices = [
        Index(value = ["folder_id"]),
        Index(value = ["date_added_epoch_sec"]),
        Index(value = ["title"]),
        Index(value = ["source_type", "is_accessible"]),
    ],
)
data class MediaItemEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "uri")
    val uri: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "display_name")
    val displayName: String,
    @ColumnInfo(name = "folder_id")
    val folderId: String,
    @ColumnInfo(name = "folder_name")
    val folderName: String,
    @ColumnInfo(name = "duration_ms")
    val durationMs: Long,
    @ColumnInfo(name = "size_bytes")
    val sizeBytes: Long,
    @ColumnInfo(name = "width")
    val width: Int,
    @ColumnInfo(name = "height")
    val height: Int,
    @ColumnInfo(name = "mime_type")
    val mimeType: String?,
    @ColumnInfo(name = "date_added_epoch_sec")
    val dateAddedEpochSec: Long,
    @ColumnInfo(name = "date_modified_epoch_sec")
    val dateModifiedEpochSec: Long,
    @ColumnInfo(name = "source_type")
    val sourceType: String,
    @ColumnInfo(name = "is_accessible")
    val isAccessible: Boolean,
)
