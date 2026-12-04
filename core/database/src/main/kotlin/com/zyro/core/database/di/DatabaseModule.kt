package com.zyro.core.database.di

import android.content.Context
import androidx.room.Room
import com.zyro.core.database.ZyroDatabase
import com.zyro.core.database.dao.FavoriteDao
import com.zyro.core.database.dao.HiddenMediaDao
import com.zyro.core.database.dao.HistoryDao
import com.zyro.core.database.dao.MediaDao
import com.zyro.core.database.dao.PlaybackProgressDao
import com.zyro.core.database.dao.PlaylistDao
import com.zyro.core.database.dao.SubtitlePreferenceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private const val DATABASE_NAME = "zyro_media.db"

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providesZyroDatabase(
        @ApplicationContext context: Context,
    ): ZyroDatabase = Room.databaseBuilder(
        context,
        ZyroDatabase::class.java,
        DATABASE_NAME,
    ).build()

    @Provides
    fun providesMediaDao(database: ZyroDatabase): MediaDao = database.mediaDao()

    @Provides
    fun providesPlaybackProgressDao(database: ZyroDatabase): PlaybackProgressDao =
        database.playbackProgressDao()

    @Provides
    fun providesPlaylistDao(database: ZyroDatabase): PlaylistDao = database.playlistDao()

    @Provides
    fun providesFavoriteDao(database: ZyroDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun providesHistoryDao(database: ZyroDatabase): HistoryDao = database.historyDao()

    @Provides
    fun providesSubtitlePreferenceDao(database: ZyroDatabase): SubtitlePreferenceDao =
        database.subtitlePreferenceDao()

    @Provides
    fun providesHiddenMediaDao(database: ZyroDatabase): HiddenMediaDao = database.hiddenMediaDao()
}
