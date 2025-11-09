package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.zoroastervers.ui.navigation.Screen

import androidx.hilt.navigation.compose.hiltViewModel
import com.example.zoroastervers.ui.reader.ReaderSettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    onNavigateBack: () -> Unit,
    readerSettingsViewModel: ReaderSettingsViewModel = hiltViewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SettingsCategoryItem(
                    title = "App Theme",
                    icon = Icons.Default.Palette,
                    onClick = { navController.navigate(Screen.SettingsAppTheme.route) }
                )
            }
            item {
                SettingsCategoryItem(
                    title = "Reading Settings",
                    icon = Icons.Default.Book,
                    onClick = { navController.navigate(Screen.SettingsReading.route) }
                )
            }
            item {
                SettingsCategoryItem(
                    title = "Personalization",
                    icon = Icons.Default.Brush,
                    onClick = { navController.navigate(Screen.SettingsPersonalization.route) }
                )
            }
            item {
                SettingsCategoryItem(
                    title = "Navigation Customization",
                    icon = Icons.Default.Menu,
                    onClick = { navController.navigate(Screen.SettingsNavigation.route) }
                )
            }
            item {
                SettingsCategoryItem(
                    title = "Home Screen Customization",
                    icon = Icons.Default.Home,
                    onClick = { navController.navigate(Screen.SettingsHomeScreen.route) }
                )
            }
            // Add other categories as needed

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Button(
                    onClick = { 
                        readerSettingsViewModel.resetSettings()
                        // Optionally, show a toast or snackbar to confirm reset
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reset All Settings to Defaults")
                }
            }
        }
    }
}

@Composable
fun SettingsCategoryItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null
            )
        }
    }
}
