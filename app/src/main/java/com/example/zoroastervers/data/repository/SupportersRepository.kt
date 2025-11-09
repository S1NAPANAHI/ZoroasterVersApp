package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.models.Supporter
import kotlinx.coroutines.flow.Flow

interface SupportersRepository {
    fun getSupporters(): Flow<List<Supporter>>
    suspend fun addSupporter(supporter: Supporter)
}
