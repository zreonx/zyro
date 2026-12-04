package com.zyro.di

import com.zyro.playback.AppSessionActivityPendingIntentProvider
import com.zyro.playback.session.SessionActivityPendingIntentProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppPlaybackModule {

    @Binds
    @Singleton
    abstract fun bindSessionActivityPendingIntentProvider(
        impl: AppSessionActivityPendingIntentProvider,
    ): SessionActivityPendingIntentProvider
}
