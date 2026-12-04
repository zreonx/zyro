package com.zyro.playback.implementation.di

import com.zyro.core.common.playback.VideoSurfaceBinder
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.implementation.Media3PlaybackController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlaybackModule {

    @Binds
    @Singleton
    abstract fun bindPlaybackController(
        impl: Media3PlaybackController,
    ): PlaybackController

    @Binds
    @Singleton
    abstract fun bindVideoSurfaceBinder(
        impl: Media3PlaybackController,
    ): VideoSurfaceBinder
}
