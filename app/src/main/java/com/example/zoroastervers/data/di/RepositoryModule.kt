package com.example.zoroastervers.data.di

import com.example.zoroastervers.data.repository.ContentRepository
import com.example.zoroastervers.data.repository.StorageRepository
import com.example.zoroastervers.data.repository.UserRepository
import com.example.zoroastervers.data.repository.impl.ContentRepositoryImpl
import com.example.zoroastervers.data.repository.impl.StorageRepositoryImpl
import com.example.zoroastervers.data.repository.impl.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.example.zoroastervers.data.repository.LocalBookRepository
import com.example.zoroastervers.data.repository.impl.LocalBookRepositoryImpl
import com.example.zoroastervers.data.repository.UpdateRepository
import com.example.zoroastervers.data.repository.impl.UpdateRepositoryImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindStorageRepository(
        storageRepositoryImpl: StorageRepositoryImpl
    ): StorageRepository

    @Binds
    @Singleton
    abstract fun bindContentRepository(
        contentRepositoryImpl: ContentRepositoryImpl
    ): ContentRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindLocalBookRepository(
        localBookRepositoryImpl: LocalBookRepositoryImpl
    ): LocalBookRepository

    @Binds
    @Singleton
    abstract fun bindUpdateRepository(
        updateRepositoryImpl: UpdateRepositoryImpl
    ): UpdateRepository
}