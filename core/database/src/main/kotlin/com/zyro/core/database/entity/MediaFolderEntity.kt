package com.zyro.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "media_folders",
    indices = [
        Index(value = ["source_type"]),
        Index(value = ["name"]),
    ],
)
data class MediaFolderEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "tree_uri")
    val treeUri: String?,
    @ColumnInfo(name = "source_type")
    val sourceType: String,
    @ColumnInfo(name = "item_count")
    val itemCount: Int,
    @ColumnInfo(name = "total_duration_ms")
    val totalDurationMs: Long,
    @ColumnInfo(name = "last_updated_epoch_sec")
    val lastUpdatedEpochSec: Long,
)
