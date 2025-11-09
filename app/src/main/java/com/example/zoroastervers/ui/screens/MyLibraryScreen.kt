package com.example.zoroastervers.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.zoroastervers.data.local.LocalBook
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyLibraryScreen(
    onNavigateToReader: (String) -> Unit,
    onNavigateToUserFiles: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyLibraryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val pickFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { fileUri ->
            // For now, use placeholder metadata. Real implementation would parse file.
            val newBook = LocalBook(
                title = "New Local Book",
                author = "Unknown Author",
                filePath = fileUri.toString(),
                isAudiobook = fileUri.toString().contains("audio"), // Simple heuristic
                category = "Uncategorized"
            )
            viewModel.addBook(newBook)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Continue Reading",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.recentlyReadBooks.isEmpty()) {
                Text("No recently read books.")
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(uiState.recentlyReadBooks) { book ->
                        LocalBookCard(book = book, onClick = { onNavigateToReader(book.filePath) })
                    }
                }
            }
        }

        item {
            Text(
                text = "My Books",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.allBooks.isEmpty()) {
                Text("Your library is empty. Add some books!")
            } else {
                // Category filter
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedCategory == "All",
                            onClick = { viewModel.updateSelectedCategory("All") },
                            label = { Text("All") }
                        )
                    }
                    items(uiState.categories) { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category,
                            onClick = { viewModel.updateSelectedCategory(category) },
                            label = { Text(category) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Book list
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.allBooks.filter { 
                        uiState.selectedCategory == "All" || it.category == uiState.selectedCategory
                    }.forEach { book ->
                        LocalBookListItem(book = book, onClick = { onNavigateToReader(book.filePath) })
                    }
                }
            }
        }
    }
}

@Composable
fun LocalBookCard(book: LocalBook, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .height(180.dp)
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() })
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = book.coverImagePath ?: "https://via.placeholder.com/120x180?text=No+Cover",
                contentDescription = "Book Cover",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(book.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text(book.author, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
        }
    }
}

@Composable
fun LocalBookListItem(book: LocalBook, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() })
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = book.coverImagePath ?: "https://via.placeholder.com/60x90?text=No+Cover",
                contentDescription = "Book Cover",
                modifier = Modifier.size(60.dp, 90.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium)
                Text(book.author, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Last read: ${book.lastReadDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // TODO: Add more actions like edit, delete, change category
        }
    }
}