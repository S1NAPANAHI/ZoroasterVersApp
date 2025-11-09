package com.example.zoroastervers.di

import android.content.Context
import androidx.room.Room
import com.example.zoroastervers.data.EqDatabase
import com.example.zoroastervers.data.dao.EqPresetDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EqModule {

    @Singleton
    @Provides
    fun provideEqDatabase(@ApplicationContext context: Context): EqDatabase {
        return Room.databaseBuilder(
            context,
            EqDatabase::class.java,
            "eq_database"
        ).build()
    }

    @Singleton
    @Provides
    fun provideEqPresetDao(database: EqDatabase): EqPresetDao {
        return database.eqPresetDao()
    }
}