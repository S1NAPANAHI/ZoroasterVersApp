package com.example.zoroastervers.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppTheme(val displayName: String, val icon: ImageVector) {
    LIGHT("Light", Icons.Default.LightMode),
    DARK("Dark", Icons.Default.DarkMode),
    SYSTEM("System Default", Icons.Default.SettingsBrightness)
}