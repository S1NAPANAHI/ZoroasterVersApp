package com.example.zoroastervers.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.zoroastervers.ui.reader.ReaderSettingsViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PersonalizationSettingsScreen(
    onNavigateBack: () -> Unit,
    readerSettingsViewModel: ReaderSettingsViewModel = hiltViewModel()
) {
    val readerSettings by readerSettingsViewModel.settings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Personalization") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Done")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Icon Setting
            item {
                ThemeSettingsSectionTitle("App Icon")
            }

            item {
                AppIconSelector(
                    currentIcon = readerSettings.appIcon,
                    onIconSelected = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(appIcon = it)) },
                    readerSettingsViewModel = readerSettingsViewModel
                )
            }

            // Accent Color Setting
            item {
                ThemeSettingsSectionTitle("Accent Color")
            }

            item {
                AccentColorSelector(
                    currentAccentColor = Color(readerSettings.accentColor.toColorInt()),
                    onAccentColorSelected = {
                        val hexColor = String.format("#%06X", (0xFFFFFF and it.toArgb()))
                        readerSettingsViewModel.onSettingsChanged(readerSettings.copy(accentColor = hexColor))
                    }
                )
            }

            // Wallpaper Setting
            item {
                ThemeSettingsSectionTitle("Wallpaper")
            }

            item {
                WallpaperSelector(
                    currentPreset = readerSettings.wallpaperPreset,
                    currentUri = readerSettings.wallpaperUri?.let { Uri.parse(it) },
                    onWallpaperSelected = { uri ->
                        readerSettingsViewModel.updateWallpaperUri(uri)
                    },
                    onPresetSelected = { presetName ->
                        readerSettingsViewModel.updateWallpaperPreset(presetName)
                    }
                )
            }
        }
    }
}
