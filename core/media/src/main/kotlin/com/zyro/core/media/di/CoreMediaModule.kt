package com.zyro.core.media.di

import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.media.VideoThumbnailManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreMediaModule {

    @Binds
    @Singleton
    abstract fun bindVideoThumbnailLoader(
        impl: VideoThumbnailManager,
    ): VideoThumbnailLoader
}
