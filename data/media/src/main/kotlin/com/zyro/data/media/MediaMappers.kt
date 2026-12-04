package com.zyro.data.media

import com.zyro.core.database.entity.MediaFolderEntity
import com.zyro.core.database.entity.MediaItemEntity
import com.zyro.core.database.entity.SubtitlePreferenceEntity
import com.zyro.core.database.model.MediaWithMetadataRow
import com.zyro.core.database.model.PlaylistSummaryRow
import com.zyro.core.media.ScannedMediaFolder
import com.zyro.core.media.ScannedMediaItem
import com.zyro.core.media.ScannedSourceType
import com.zyro.domain.media.MediaSourceType
import com.zyro.domain.media.PlaylistSummary
import com.zyro.domain.media.SubtitleMediaPreference
import com.zyro.domain.media.VideoFolder
import com.zyro.domain.media.VideoMedia

internal fun MediaWithMetadataRow.toDomain(): VideoMedia = VideoMedia(
    id = media.id,
    uri = media.uri,
    title = media.title,
    displayName = media.displayName,
    folderId = media.folderId,
    folderName = media.folderName,
    durationMs = media.durationMs,
    sizeBytes = media.sizeBytes,
    width = media.width,
    height = media.height,
    mimeType = media.mimeType,
    dateAddedEpochSec = media.dateAddedEpochSec,
    dateModifiedEpochSec = media.dateModifiedEpochSec,
    sourceType = media.sourceType.toDomainSourceType(),
    progressPositionMs = progressPositionMs ?: 0L,
    completed = progressCompleted ?: false,
    isFavorite = isFavorite,
    lastPlayedAtEpochMs = lastPlayedAtEpochMs,
    playCount = playCount ?: 0,
)

internal fun MediaFolderEntity.toDomain(): VideoFolder = VideoFolder(
    id = id,
    name = name,
    treeUri = treeUri,
    sourceType = sourceType.toDomainSourceType(),
    itemCount = itemCount,
    totalDurationMs = totalDurationMs,
    lastUpdatedEpochSec = lastUpdatedEpochSec,
)

internal fun PlaylistSummaryRow.toDomain(): PlaylistSummary = PlaylistSummary(
    id = id,
    name = name,
    itemCount = itemCount,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)

internal fun SubtitlePreferenceEntity.toDomain(): SubtitleMediaPreference = SubtitleMediaPreference(
    mediaId = mediaId,
    externalSubtitleUri = externalSubtitleUri,
    trackLanguage = trackLanguage,
    syncOffsetMs = syncOffsetMs,
    enabled = enabled,
)

internal fun SubtitleMediaPreference.toEntity(): SubtitlePreferenceEntity = SubtitlePreferenceEntity(
    mediaId = mediaId,
    externalSubtitleUri = externalSubtitleUri,
    trackLanguage = trackLanguage,
    syncOffsetMs = syncOffsetMs,
    enabled = enabled,
)

internal fun ScannedMediaItem.toEntity(): MediaItemEntity = MediaItemEntity(
    id = id,
    uri = uri,
    title = title,
    displayName = displayName,
    folderId = folderId,
    folderName = folderName,
    durationMs = durationMs,
    sizeBytes = sizeBytes,
    width = width,
    height = height,
    mimeType = mimeType,
    dateAddedEpochSec = dateAddedEpochSec,
    dateModifiedEpochSec = dateModifiedEpochSec,
    sourceType = sourceType.name,
    isAccessible = true,
)

internal fun ScannedMediaFolder.toEntity(): MediaFolderEntity = MediaFolderEntity(
    id = id,
    name = name,
    treeUri = treeUri,
    sourceType = sourceType.name,
    itemCount = itemCount,
    totalDurationMs = totalDurationMs,
    lastUpdatedEpochSec = lastUpdatedEpochSec,
)

private fun String.toDomainSourceType(): MediaSourceType =
    if (this == ScannedSourceType.SAF.name) MediaSourceType.SAF else MediaSourceType.MEDIASTORE
