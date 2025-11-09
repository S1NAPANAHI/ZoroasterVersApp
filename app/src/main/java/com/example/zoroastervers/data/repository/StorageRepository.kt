package com.example.zoroastervers.data.repository

import android.net.Uri
import kotlinx.coroutines.flow.Flow

interface StorageRepository {
    suspend fun uploadFile(
        path: String, 
        uri: Uri, 
        onProgress: (Float) -> Unit = {}
    ): String // returns public URL
    
    suspend fun deleteFile(path: String): Boolean
    
    suspend fun generateSignedUrl(path: String, expiresIn: Long = 3600): String
}