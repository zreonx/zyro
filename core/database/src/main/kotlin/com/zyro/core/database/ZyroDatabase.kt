package com.zyro.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.zyro.core.database.dao.FavoriteDao
import com.zyro.core.database.dao.HiddenMediaDao
import com.zyro.core.database.dao.HistoryDao
import com.zyro.core.database.dao.MediaDao
import com.zyro.core.database.dao.PlaybackProgressDao
import com.zyro.core.database.dao.PlaylistDao
import com.zyro.core.database.dao.SubtitlePreferenceDao
import com.zyro.core.database.entity.FavoriteEntity
import com.zyro.core.database.entity.HiddenMediaEntity
import com.zyro.core.database.entity.MediaFolderEntity
import com.zyro.core.database.entity.MediaItemEntity
import com.zyro.core.database.entity.PlaybackHistoryEntity
import com.zyro.core.database.entity.PlaybackProgressEntity
import com.zyro.core.database.entity.PlaylistEntity
import com.zyro.core.database.entity.PlaylistItemEntity
import com.zyro.core.database.entity.SubtitlePreferenceEntity

@Database(
    entities = [
        MediaItemEntity::class,
        MediaFolderEntity::class,
        PlaybackProgressEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class,
        FavoriteEntity::class,
        PlaybackHistoryEntity::class,
        SubtitlePreferenceEntity::class,
        HiddenMediaEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class ZyroDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao
    abstract fun playbackProgressDao(): PlaybackProgressDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun historyDao(): HistoryDao
    abstract fun subtitlePreferenceDao(): SubtitlePreferenceDao
    abstract fun hiddenMediaDao(): HiddenMediaDao
}
