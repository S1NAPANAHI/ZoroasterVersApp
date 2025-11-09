package com.example.zoroastervers.di

import com.example.zoroastervers.data.local.SecureTokenManager
import com.example.zoroastervers.data.manager.TokenManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ManagerModule {

    @Binds
    @Singleton
    abstract fun bindTokenManager(impl: SecureTokenManager): TokenManager
}