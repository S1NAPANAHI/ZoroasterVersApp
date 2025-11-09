package com.example.zoroastervers.di

import com.example.zoroastervers.data.repository.AudiobookRepository
import com.example.zoroastervers.data.repository.CharacterRepository
import com.example.zoroastervers.data.dao.AudiobookDao
import com.example.zoroastervers.data.dao.CharacterDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideCharacterRepository(characterDao: CharacterDao): CharacterRepository {
        return CharacterRepository(characterDao)
    }

    @Provides
    @Singleton
    fun provideAudiobookRepository(audiobookDao: AudiobookDao): AudiobookRepository {
        return AudiobookRepository(audiobookDao)
    }
}