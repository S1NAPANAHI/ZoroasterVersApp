package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Recommend
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.zoroastervers.ui.reader.ReaderSettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenSettingsScreen(
    onNavigateBack: () -> Unit,
    readerSettingsViewModel: ReaderSettingsViewModel = hiltViewModel()
) {
    val readerSettings by readerSettingsViewModel.settings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Home Screen Customization") },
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
                .padding(16.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingSwitchItem(
                        title = "Show Continue Reading",
                        subtitle = "Toggle visibility of the 'Continue Reading' section",
                        icon = Icons.Default.Bookmark,
                        checked = readerSettings.showContinueReading,
                        onCheckedChange = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(showContinueReading = it)) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    SettingSwitchItem(
                        title = "Show Recently Added",
                        subtitle = "Toggle visibility of the 'Recently Added' section",
                        icon = Icons.Default.NewReleases,
                        checked = readerSettings.showRecentlyAdded,
                        onCheckedChange = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(showRecentlyAdded = it)) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    SettingSwitchItem(
                        title = "Show Recommendations",
                        subtitle = "Toggle visibility of the 'Recommendations' section",
                        icon = Icons.Default.Recommend,
                        checked = readerSettings.showRecommendations,
                        onCheckedChange = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(showRecommendations = it)) }
                    )
                }
            }
        }
    }
}
