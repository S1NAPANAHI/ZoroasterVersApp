package com.example.zoroastervers.data.preferences

import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Singleton

object WallpaperKeys {
    val WALLPAPER_URI = stringPreferencesKey("wallpaper_uri")
    val PRESET_NAME = stringPreferencesKey("preset_name")
}

@Singleton
class WallpaperRepository(private val dataStore: DataStore<Preferences>) {

    val wallpaperUriFlow: Flow<Uri?> = dataStore.data.map { prefs ->
        prefs[WallpaperKeys.WALLPAPER_URI]?.let { Uri.parse(it) }
    }
    val presetNameFlow: Flow<String?> = dataStore.data.map { prefs -> prefs[WallpaperKeys.PRESET_NAME] }

    suspend fun setWallpaperUri(uri: Uri?) {
        dataStore.edit { prefs ->
            if (uri == null) prefs.remove(WallpaperKeys.WALLPAPER_URI)
            else prefs[WallpaperKeys.WALLPAPER_URI] = uri.toString()
            prefs.remove(WallpaperKeys.PRESET_NAME)
        }
    }

    suspend fun setPreset(name: String?) {
        dataStore.edit { prefs ->
            if (name == null) prefs.remove(WallpaperKeys.PRESET_NAME)
            else prefs[WallpaperKeys.PRESET_NAME] = name
            prefs.remove(WallpaperKeys.WALLPAPER_URI)
        }
    }
}
