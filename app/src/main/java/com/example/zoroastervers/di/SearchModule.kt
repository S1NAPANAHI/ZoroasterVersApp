package com.example.zoroastervers.di

import com.example.zoroastervers.search.AISearchService
import com.example.zoroastervers.search.AISearchServiceImpl
import com.example.zoroastervers.search.SearchHistoryDao
import com.example.zoroastervers.search.SearchHistoryDaoImpl
import com.example.zoroastervers.search.SearchRepository
import com.example.zoroastervers.search.SearchRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for search-related dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class SearchModule {
    
    /**
     * Binds SearchRepository interface to SearchRepositoryImpl implementation
     */
    @Binds
    @Singleton
    abstract fun bindSearchRepository(searchRepositoryImpl: SearchRepositoryImpl): SearchRepository
    
    /**
     * Binds AISearchService interface to AISearchServiceImpl implementation
     */
    @Binds
    @Singleton
    abstract fun bindAISearchService(aiSearchServiceImpl: AISearchServiceImpl): AISearchService
    
    /**
     * Binds SearchHistoryDao interface to SearchHistoryDaoImpl implementation
     * Note: This will be replaced with Room DAO binding when database is set up
     */
    @Binds
    @Singleton
    abstract fun bindSearchHistoryDao(searchHistoryDaoImpl: SearchHistoryDaoImpl): SearchHistoryDao
}