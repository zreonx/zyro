package com.zyro.data.media

import com.zyro.core.common.coroutines.Dispatcher
import com.zyro.core.common.coroutines.ZyroDispatchers
import com.zyro.core.database.dao.FavoriteDao
import com.zyro.core.database.dao.HistoryDao
import com.zyro.core.database.dao.MediaDao
import com.zyro.core.media.MediaStoreVideoScanner
import com.zyro.core.media.SafFolderScanner
import com.zyro.core.media.ScannedSourceType
import com.zyro.domain.media.LibraryScanResult
import com.zyro.domain.media.MediaLibraryRepository
import com.zyro.domain.media.VideoFolder
import com.zyro.domain.media.VideoMedia
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MediaLibraryRepositoryImpl @Inject constructor(
    private val mediaDao: MediaDao,
    private val favoriteDao: FavoriteDao,
    private val historyDao: HistoryDao,
    private val mediaStoreScanner: MediaStoreVideoScanner,
    private val safScanner: SafFolderScanner,
    @Dispatcher(ZyroDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : MediaLibraryRepository {

    override fun observeLibraryVideos(): Flow<List<VideoMedia>> =
        mediaDao.observeVisibleLibraryMedia().map { rows -> rows.map { it.toDomain() } }

    override fun observeContinueWatching(): Flow<List<VideoMedia>> =
        mediaDao.observeContinueWatching().map { rows -> rows.map { it.toDomain() } }

    override fun observeFolders(): Flow<List<VideoFolder>> =
        mediaDao.observeFolders().map { rows -> rows.map { it.toDomain() } }

    override fun observeRecentHistory(): Flow<List<VideoMedia>> =
        historyDao.observeRecentHistory().map { rows -> rows.map { it.toDomain() } }

    override suspend fun scanLibrary(): LibraryScanResult = withContext(ioDispatcher) {
        val msSnapshot = mediaStoreScanner.scan()
        mediaDao.replaceSourceSnapshot(
            sourceType = ScannedSourceType.MEDIASTORE.name,
            items = msSnapshot.items.map { it.toEntity() },
            folders = msSnapshot.folders.map { it.toEntity() },
            replaceFolders = true,
        )

        val safFolders = mediaDao.getFoldersBySource(ScannedSourceType.SAF.name)
        val safTreeUris = safFolders.mapNotNull { it.treeUri }
        val safSnapshot = if (safTreeUris.isNotEmpty()) {
            safScanner.scanFolders(safTreeUris)
        } else {
            null
        }

        if (safSnapshot != null) {
            mediaDao.replaceSourceSnapshot(
                sourceType = ScannedSourceType.SAF.name,
                items = safSnapshot.items.map { it.toEntity() },
                folders = safSnapshot.folders.map { it.toEntity() },
                replaceFolders = false,
            )
        }

        LibraryScanResult(
            mediaStorePermissionGranted = msSnapshot.permissionGranted,
            totalVideosScanned = msSnapshot.items.size + (safSnapshot?.items?.size ?: 0),
            totalFoldersScanned = msSnapshot.folders.size + (safSnapshot?.folders?.size ?: 0),
        )
    }

    override suspend fun addSafFolder(treeUri: String): LibraryScanResult = withContext(ioDispatcher) {
        val safSnapshot = safScanner.scanFolders(listOf(treeUri))
        if (safSnapshot.items.isNotEmpty()) {
            mediaDao.upsertMediaItems(safSnapshot.items.map { it.toEntity() })
        }
        if (safSnapshot.folders.isNotEmpty()) {
            mediaDao.upsertFolders(safSnapshot.folders.map { it.toEntity() })
        }
        LibraryScanResult(
            mediaStorePermissionGranted = true,
            totalVideosScanned = safSnapshot.items.size,
            totalFoldersScanned = safSnapshot.folders.size,
        )
    }

    override suspend fun removeSafFolder(folderId: String) = withContext(ioDispatcher) {
        mediaDao.removeSafFolder(folderId)
    }

    override suspend fun toggleFavorite(mediaId: String): Boolean = withContext(ioDispatcher) {
        favoriteDao.toggleFavorite(mediaId = mediaId, nowEpochMs = System.currentTimeMillis())
    }

    override suspend fun clearHistory() = withContext(ioDispatcher) {
        historyDao.clearAllHistory()
    }
}
