package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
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
fun NavigationSettingsScreen(
    onNavigateBack: () -> Unit,
    readerSettingsViewModel: ReaderSettingsViewModel = hiltViewModel()
) {
    val readerSettings by readerSettingsViewModel.settings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Navigation Customization") },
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
                        title = "Show Home Tab",
                        subtitle = "Toggle visibility of the Home tab",
                        icon = Icons.Default.Home,
                        checked = readerSettings.showHomeNav,
                        onCheckedChange = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(showHomeNav = it)) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    SettingSwitchItem(
                        title = "Show Library Tab",
                        subtitle = "Toggle visibility of the Library tab",
                        icon = Icons.AutoMirrored.Filled.LibraryBooks,
                        checked = readerSettings.showLibraryNav,
                        onCheckedChange = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(showLibraryNav = it)) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    SettingSwitchItem(
                        title = "Show Audio Tab",
                        subtitle = "Toggle visibility of the Audio tab",
                        icon = Icons.Default.Audiotrack,
                        checked = readerSettings.showAudioHomeNav,
                        onCheckedChange = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(showAudioHomeNav = it)) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    SettingSwitchItem(
                        title = "Show Characters Tab",
                        subtitle = "Toggle visibility of the Characters tab",
                        icon = Icons.Default.People,
                        checked = readerSettings.showCharactersNav,
                        onCheckedChange = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(showCharactersNav = it)) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    SettingSwitchItem(
                        title = "Show Timeline Tab",
                        subtitle = "Toggle visibility of the Timeline tab",
                        icon = Icons.Default.Timeline,
                        checked = readerSettings.showTimelineNav,
                        onCheckedChange = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(showTimelineNav = it)) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    SettingSwitchItem(
                        title = "Show Profile Tab",
                        subtitle = "Toggle visibility of the Profile tab",
                        icon = Icons.Default.Person,
                        checked = readerSettings.showProfileNav,
                        onCheckedChange = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(showProfileNav = it)) }
                    )
                }
            }
        }
    }
}
