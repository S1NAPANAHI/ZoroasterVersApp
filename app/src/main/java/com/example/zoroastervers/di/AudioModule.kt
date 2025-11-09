package com.example.zoroastervers.di

import com.example.zoroastervers.data.dao.BookmarkDao
import com.example.zoroastervers.data.dao.ListeningProgressDao
import com.example.zoroastervers.data.remote.AudioNetworkDataSource
import com.example.zoroastervers.data.repo.AudioRepository
import com.example.zoroastervers.data.repo.AudioRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AudioModule {

    @Provides
    @Singleton
    fun provideAudioRepository(
        listeningProgressDao: ListeningProgressDao, 
        bookmarkDao: BookmarkDao,
        audioNetworkDataSource: AudioNetworkDataSource
    ): AudioRepository {
        return AudioRepositoryImpl(listeningProgressDao, bookmarkDao, audioNetworkDataSource)
    }
}