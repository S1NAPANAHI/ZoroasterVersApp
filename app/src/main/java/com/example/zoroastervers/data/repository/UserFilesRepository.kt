package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.preferences.UserFilesDataStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserFilesRepository @Inject constructor(
    private val userFilesDataStore: UserFilesDataStore
) {
    fun getFolderUris(): Flow<Set<String>> {
        return userFilesDataStore.folderUris
    }

    suspend fun addFolderUri(uri: String) {
        userFilesDataStore.addFolderUri(uri)
    }
}
