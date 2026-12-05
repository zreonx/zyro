package com.zyro.playback.session.di

import com.zyro.playback.api.AudioEffectsController
import com.zyro.playback.session.ZyroAudioEffectsEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlaybackSessionModule {

    @Binds
    @Singleton
    abstract fun bindAudioEffectsController(
        impl: ZyroAudioEffectsEngine,
    ): AudioEffectsController
}
