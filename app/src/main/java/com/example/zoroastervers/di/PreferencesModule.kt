
package com.example.zoroastervers.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.zoroastervers.data.preferences.UserPreferences
import com.example.zoroastervers.data.preferences.WallpaperRepository
import com.example.zoroastervers.data.preferences.userDataStore
import com.example.zoroastervers.data.preferences.wallpaperDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {

    @Provides
    @Singleton
    @UserDataStore
    fun provideUserDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.userDataStore
    }

    @Provides
    @Singleton
    @WallpaperDataStore
    fun provideWallpaperDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.wallpaperDataStore
    }

    @Provides
    @Singleton
    fun provideUserPreferences(@UserDataStore dataStore: DataStore<Preferences>): UserPreferences {
        return UserPreferences(dataStore)
    }

    @Provides
    @Singleton
    fun provideWallpaperRepository(@WallpaperDataStore dataStore: DataStore<Preferences>): WallpaperRepository {
        return WallpaperRepository(dataStore)
    }
}
