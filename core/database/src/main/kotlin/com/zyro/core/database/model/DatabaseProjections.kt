package com.zyro.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.zyro.core.database.entity.MediaItemEntity

/**
 * Joined projection combining a [MediaItemEntity] with progress, favorite, and history metadata.
 */
data class MediaWithMetadataRow(
    @Embedded
    val media: MediaItemEntity,
    @ColumnInfo(name = "progress_position_ms")
    val progressPositionMs: Long?,
    @ColumnInfo(name = "progress_duration_ms")
    val progressDurationMs: Long?,
    @ColumnInfo(name = "progress_completed")
    val progressCompleted: Boolean?,
    @ColumnInfo(name = "progress_updated_at_epoch_ms")
    val progressUpdatedAtEpochMs: Long?,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean,
    @ColumnInfo(name = "last_played_at_epoch_ms")
    val lastPlayedAtEpochMs: Long?,
    @ColumnInfo(name = "play_count")
    val playCount: Int?,
)

/**
 * Playlist header paired with item count.
 */
data class PlaylistSummaryRow(
    @ColumnInfo(name = "id")
    val id: Long,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "created_at_epoch_ms")
    val createdAtEpochMs: Long,
    @ColumnInfo(name = "updated_at_epoch_ms")
    val updatedAtEpochMs: Long,
    @ColumnInfo(name = "item_count")
    val itemCount: Int,
)

/**
 * Ordered playlist item joined with its underlying media and user metadata.
 */
data class PlaylistItemWithMediaRow(
    @ColumnInfo(name = "playlist_item_id")
    val playlistItemId: Long,
    @ColumnInfo(name = "playlist_id")
    val playlistId: Long,
    @ColumnInfo(name = "position")
    val position: Int,
    @Embedded
    val mediaWithMetadata: MediaWithMetadataRow,
)
