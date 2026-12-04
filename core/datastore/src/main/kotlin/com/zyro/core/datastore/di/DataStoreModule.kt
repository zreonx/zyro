package com.zyro.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.zyro.core.common.coroutines.ApplicationScope
import com.zyro.core.common.coroutines.Dispatcher
import com.zyro.core.common.coroutines.ZyroDispatchers
import com.zyro.core.datastore.AppearancePreferencesDataSource
import com.zyro.core.datastore.DataStoreAppearancePreferencesDataSource
import com.zyro.core.datastore.DataStoreSettingsPreferencesDataSource
import com.zyro.core.datastore.SettingsPreferencesDataSource
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.plus
import javax.inject.Singleton

private const val ZYRO_PREFERENCES_FILE = "zyro_preferences"

@Module
@InstallIn(SingletonComponent::class)
abstract class DataStoreModule {

    @Binds
    @Singleton
    abstract fun bindAppearancePreferencesDataSource(
        impl: DataStoreAppearancePreferencesDataSource,
    ): AppearancePreferencesDataSource

    @Binds
    @Singleton
    abstract fun bindSettingsPreferencesDataSource(
        impl: DataStoreSettingsPreferencesDataSource,
    ): SettingsPreferencesDataSource

    companion object {
        @Provides
        @Singleton
        fun providesPreferencesDataStore(
            @ApplicationContext context: Context,
            @Dispatcher(ZyroDispatchers.IO) ioDispatcher: CoroutineDispatcher,
            @ApplicationScope applicationScope: CoroutineScope,
        ): DataStore<Preferences> = PreferenceDataStoreFactory.create(
            scope = applicationScope + ioDispatcher,
            produceFile = { context.preferencesDataStoreFile(ZYRO_PREFERENCES_FILE) },
        )
    }
}
