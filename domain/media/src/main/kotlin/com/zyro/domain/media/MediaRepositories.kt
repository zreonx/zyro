package com.zyro.domain.media

import kotlinx.coroutines.flow.Flow

interface MediaLibraryRepository {
    fun observeLibraryVideos(): Flow<List<VideoMedia>>

    fun observeContinueWatching(): Flow<List<VideoMedia>>

    fun observeFolders(): Flow<List<VideoFolder>>

    fun observeRecentHistory(): Flow<List<VideoMedia>>

    suspend fun scanLibrary(): LibraryScanResult

    suspend fun addSafFolder(treeUri: String): LibraryScanResult

    suspend fun removeSafFolder(folderId: String)

    suspend fun toggleFavorite(mediaId: String): Boolean

    suspend fun clearHistory()
}

interface PlaybackProgressRepository {
    suspend fun getProgressPositionMs(mediaId: String): Long

    suspend fun saveProgress(
        mediaId: String,
        positionMs: Long,
        durationMs: Long,
        recordHistory: Boolean,
    )

    suspend fun getSubtitlePreference(mediaId: String): SubtitleMediaPreference?

    suspend fun saveSubtitlePreference(preference: SubtitleMediaPreference)
}

interface PlaylistRepository {
    fun observePlaylists(): Flow<List<PlaylistSummary>>

    fun observePlaylistDetail(playlistId: Long): Flow<PlaylistDetail?>

    suspend fun createPlaylist(name: String): Long

    suspend fun renamePlaylist(playlistId: Long, name: String)

    suspend fun deletePlaylist(playlistId: Long)

    suspend fun addMediaToPlaylist(playlistId: Long, mediaIds: List<String>)

    suspend fun removeMediaFromPlaylist(playlistId: Long, mediaId: String)

    suspend fun movePlaylistItem(playlistId: Long, fromIndex: Int, toIndex: Int)
}

interface HiddenMediaRepository {
    fun observeHiddenMedia(): Flow<List<VideoMedia>>

    suspend fun hideMedia(mediaIds: List<String>)

    suspend fun unhideMedia(mediaId: String)
}
