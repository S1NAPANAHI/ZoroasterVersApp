package com.example.zoroastervers.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userFilesDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_files")

@Singleton
class UserFilesDataStore @Inject constructor(@ApplicationContext private val context: Context) {

    private val folderUrisKey = stringSetPreferencesKey("folder_uris")

    val folderUris: Flow<Set<String>> = context.userFilesDataStore.data
        .map { preferences ->
            preferences[folderUrisKey] ?: emptySet()
        }

    suspend fun addFolderUri(uri: String) {
        context.userFilesDataStore.edit { preferences ->
            val currentUris = preferences[folderUrisKey] ?: emptySet()
            preferences[folderUrisKey] = currentUris + uri
        }
    }
}
