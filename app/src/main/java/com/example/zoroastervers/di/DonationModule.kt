package com.example.zoroastervers.di

import com.example.zoroastervers.data.repository.EnhancedDonationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DonationModule {

    @Provides
    @Singleton
    fun provideEnhancedDonationRepository(supabaseClient: SupabaseClient): EnhancedDonationRepository {
        return EnhancedDonationRepository(supabaseClient)
    }
}