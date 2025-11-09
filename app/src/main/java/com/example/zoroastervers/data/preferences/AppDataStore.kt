package com.example.zoroastervers.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

// This creates a singleton instance of DataStore for user preferences
val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

// This creates a singleton instance of DataStore for wallpaper preferences
val Context.wallpaperDataStore: DataStore<Preferences> by preferencesDataStore(name = "wallpaper_preferences")
