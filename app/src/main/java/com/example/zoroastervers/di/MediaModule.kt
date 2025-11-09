package com.example.zoroastervers.di

import android.content.Context
import com.example.zoroastervers.media.ISpeechToTextManager // Explicit import for the interface
import com.example.zoroastervers.media.SpeechToTextManager
import com.example.zoroastervers.media.VideoClipGenerator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MediaModule {

    @Provides
    @Singleton
    fun provideVideoClipGenerator(@ApplicationContext context: Context): VideoClipGenerator {
        return VideoClipGenerator(context)
    }

    @Provides
    @Singleton
    fun provideSpeechToTextManager(@ApplicationContext context: Context): ISpeechToTextManager {
        return SpeechToTextManager(context)
    }
}