package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.zoroastervers.ui.components.HomeAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToReader: (String) -> Unit,
    onNavigateToUserFiles: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    var tabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("My Library", "Author's Hub")

    Scaffold(
        topBar = {
            HomeAppBar(
                onOpenDrawer = onOpenDrawer,
                tabIndex = tabIndex,
                onTabSelected = { tabIndex = it }
            )
        }
    ) { paddingValues ->
        when (tabIndex) {
            0 -> MyLibraryScreen(onNavigateToReader, onNavigateToUserFiles, onOpenDrawer, modifier = Modifier.padding(paddingValues))
            1 -> AuthorHubScreen(modifier = Modifier.padding(paddingValues))
        }
    }
}