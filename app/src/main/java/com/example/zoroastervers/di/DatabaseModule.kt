package com.example.zoroastervers.di

import android.content.Context
import androidx.room.Room
import com.example.zoroastervers.data.ZoroasterversDatabase
import com.example.zoroastervers.data.dao.BookmarkDao
import com.example.zoroastervers.data.dao.ChapterDao
import com.example.zoroastervers.data.dao.HighlightDao
import com.example.zoroastervers.data.dao.ReadingProgressDao
import com.example.zoroastervers.data.dao.ReadingSessionDao
import com.example.zoroastervers.data.dao.ListeningProgressDao
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): ZoroasterversDatabase {
        return Room.databaseBuilder(
            context,
            ZoroasterversDatabase::class.java,
            "zoroastervers_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideListeningProgressDao(zoroasterversDatabase: ZoroasterversDatabase): ListeningProgressDao {
        return zoroasterversDatabase.listeningProgressDao()
    }

    @Provides
    @Singleton
    fun provideBookmarkDao(zoroasterversDatabase: ZoroasterversDatabase): BookmarkDao {
        return zoroasterversDatabase.bookmarkDao()
    }

    @Provides
    @Singleton
    fun provideChapterDao(zoroasterversDatabase: ZoroasterversDatabase): ChapterDao {
        return zoroasterversDatabase.chapterDao()
    }

    @Provides
    @Singleton
    fun provideHighlightDao(zoroasterversDatabase: ZoroasterversDatabase): HighlightDao {
        return zoroasterversDatabase.highlightDao()
    }

    @Provides
    @Singleton
    fun provideReadingProgressDao(zoroasterversDatabase: ZoroasterversDatabase): ReadingProgressDao {
        return zoroasterversDatabase.readingProgressDao()
    }

    @Provides
    @Singleton
    fun provideReadingSessionDao(zoroasterversDatabase: ZoroasterversDatabase): ReadingSessionDao {
        return zoroasterversDatabase.readingSessionDao()
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }
}