package com.example.zoroastervers.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector? = null) {
    object Home : Screen("home", "Home", icon = Icons.Default.Home)
    object Library : Screen("library", "Library", icon = Icons.Default.AutoStories)
    object Characters : Screen("characters", "Characters", icon = Icons.Default.Person)
    object Timeline : Screen("timeline", "Timeline", icon = Icons.AutoMirrored.Filled.List)
    object AudioHome : Screen("audio_home", "Audio", icon = Icons.Default.Audiotrack)
    object Reader : Screen("reader", "Reader", icon = Icons.Default.AutoStories)
    object ModernReader : Screen("modern_reader", "ModernReader", icon = Icons.Default.AutoStories)
    object Search : Screen("search", "Search", icon = Icons.Default.Search)
    object Profile : Screen("profile", "Profile", icon = Icons.Default.Person)
    object MainSettings : Screen("settings", "Settings", icon = Icons.Default.Settings)
    object AuthorDashboard : Screen("author", "Author Dashboard")
    object Donation : Screen("donation", "Donation", icon = Icons.Default.Star)
    object About : Screen("about", "About")
    object Podcast : Screen("podcast", "Podcast")
    object Audiobook : Screen("audiobook", "Audiobook")
    object SettingsAppTheme : Screen("settings_theme", "Theme")
    object SettingsReading : Screen("settings_reading", "Reading")
    object SettingsPersonalization : Screen("settings_personalization", "Personalization")
    object SettingsNavigation : Screen("settings_navigation", "Navigation")
    object SettingsHomeScreen : Screen("settings_home_screen", "Home Screen")
    object AudioPlayer : Screen("audio_player/{episodeId}", "Audio Player")
    object AudiobookDetail : Screen("audiobook/{audiobookId}", "Audiobook Detail")
    object Community : Screen("community", "Community", icon = Icons.Default.Comment)
}
