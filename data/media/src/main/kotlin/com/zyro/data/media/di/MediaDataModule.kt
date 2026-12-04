package com.zyro.data.media.di

import com.zyro.data.media.HiddenMediaRepositoryImpl
import com.zyro.data.media.MediaLibraryRepositoryImpl
import com.zyro.data.media.PlaybackProgressRepositoryImpl
import com.zyro.data.media.PlaylistRepositoryImpl
import com.zyro.domain.media.HiddenMediaRepository
import com.zyro.domain.media.MediaLibraryRepository
import com.zyro.domain.media.PlaybackProgressRepository
import com.zyro.domain.media.PlaylistRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MediaDataModule {

    @Binds
    @Singleton
    abstract fun bindMediaLibraryRepository(
        impl: MediaLibraryRepositoryImpl,
    ): MediaLibraryRepository

    @Binds
    @Singleton
    abstract fun bindPlaybackProgressRepository(
        impl: PlaybackProgressRepositoryImpl,
    ): PlaybackProgressRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(
        impl: PlaylistRepositoryImpl,
    ): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindHiddenMediaRepository(
        impl: HiddenMediaRepositoryImpl,
    ): HiddenMediaRepository
}
