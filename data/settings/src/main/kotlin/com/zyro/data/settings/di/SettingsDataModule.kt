package com.zyro.data.settings.di

import com.zyro.data.settings.AppearanceRepositoryImpl
import com.zyro.data.settings.SettingsRepositoryImpl
import com.zyro.domain.settings.AppearanceRepository
import com.zyro.domain.settings.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsDataModule {

    @Binds
    @Singleton
    abstract fun bindAppearanceRepository(
        impl: AppearanceRepositoryImpl,
    ): AppearanceRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl,
    ): SettingsRepository
}
