package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.model.AppUpdate
import kotlinx.coroutines.flow.Flow

interface UpdateRepository {
    suspend fun publishUpdate(title: String, message: String): Boolean
    fun getAppUpdates(): Flow<List<AppUpdate>>
}