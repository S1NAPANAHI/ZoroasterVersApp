package com.example.zoroastervers.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.zoroastervers.ui.common.LibraryViewMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryAppBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    libraryViewMode: LibraryViewMode,
    onToggleViewMode: () -> Unit,
    onNavigateToUserFiles: () -> Unit
) {
    var isSearchActive by remember { mutableStateOf(false) }
    val surfaceColor = MaterialTheme.colorScheme.surface

    TopAppBar(
        title = {
            Text(
                "Zoroastervers",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = {
            IconButton(onClick = onOpenDrawer) {
                Icon(
                    Icons.Default.Menu, 
                    contentDescription = "Open Navigation Drawer",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        actions = {
            IconButton(onClick = { isSearchActive = true }) {
                Icon(
                    Icons.Default.Search, 
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onToggleViewMode) {
                Icon(
                    imageVector = if (libraryViewMode == LibraryViewMode.LIST) Icons.Default.GridView else Icons.AutoMirrored.Filled.ViewList,
                    contentDescription = if (libraryViewMode == LibraryViewMode.LIST) "Switch to Grid View" else "Switch to List View",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onNavigateToUserFiles) {
                Icon(
                    Icons.Default.Folder, 
                    contentDescription = "User Files",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = surfaceColor.copy(alpha = 0.9f)
        ),
        modifier = Modifier.drawWithCache {
            onDrawBehind {
                drawRect(
                    Brush.verticalGradient(
                        colors = listOf(
                            surfaceColor,
                            surfaceColor.copy(alpha = 0.8f)
                        )
                    )
                )
            }
        }
    )

    if (isSearchActive) {
        SearchBarDialog(
            searchText = searchQuery,
            onSearchTextChange = onSearchQueryChange,
            onDismiss = {
                isSearchActive = false
                onSearchQueryChange("") // Clear search when dismissed
            }
        )
    }
}

@Composable
fun SearchBarDialog(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        androidx.compose.material3.Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 8.dp
        ) {
            Column {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = onSearchTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    placeholder = { Text("Search books, characters...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        Row {
                            if (searchText.isNotBlank()) {
                                IconButton(onClick = { onSearchTextChange("") }) { // Clear search text
                                    Icon(Icons.Default.Close, contentDescription = "Clear Search")
                                }
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Search")
                            }
                        }
                    },
                    singleLine = true
                )
                // Search results can be implemented here
            }
        }
    }
}