package com.example.zoroastervers.data.repository.impl

import com.example.zoroastervers.data.model.AppUpdate
import com.example.zoroastervers.data.repository.UpdateRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpdateRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : UpdateRepository {

    private val updatesTable = supabaseClient.from("app_updates")

    override suspend fun publishUpdate(title: String, message: String): Boolean {
        return try {
            updatesTable.insert(
                mapOf(
                    "title" to title,
                    "message" to message
                )
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun getAppUpdates(): Flow<List<AppUpdate>> {
        // TODO: Implement real-time updates or periodic fetching
        // For now, a simple fetch
        return kotlinx.coroutines.flow.flow {
            try {
                val updates = updatesTable.select().decodeList<AppUpdate>()
                emit(updates)
            } catch (e: Exception) {
                emit(emptyList())
            }
        }
    }
}