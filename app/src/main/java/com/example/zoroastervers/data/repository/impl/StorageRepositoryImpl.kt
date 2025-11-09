package com.example.zoroastervers.data.repository.impl

import android.content.Context
import android.net.Uri
import com.example.zoroastervers.data.repository.StorageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

 @Singleton
class StorageRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    @ApplicationContext private val context: Context
) : StorageRepository {

    private val bucket = supabaseClient.storage.from("author-content")

    override suspend fun uploadFile(
        path: String,
        uri: Uri,
        onProgress: (Float) -> Unit
    ): String = withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalArgumentException("Cannot open file")
            
            val fileBytes = inputStream.readBytes()
            inputStream.close()
            
            // For progress simulation - in real implementation you'd use streaming upload
            onProgress(0.3f)
            
            bucket.upload(path, fileBytes) { upsert = true }
            
            onProgress(0.8f)
            
            val publicUrl = bucket.publicUrl(path)
            
            onProgress(1.0f)
            
            publicUrl
        } catch (e: Exception) {
            throw Exception("Upload failed: ${e.message}", e)
        }
    }

    override suspend fun deleteFile(path: String): Boolean = withContext(Dispatchers.IO) {
        try {
            bucket.delete(path)
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun generateSignedUrl(path: String, expiresIn: Long): String {
        return bucket.createSignedUrl(path, expiresIn.seconds)
    }
}