package com.example.zoroastervers.ui.audiobook

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.zoroastervers.data.model.AudioChapter
import com.example.zoroastervers.ui.navigation.Screen
import com.example.zoroastervers.viewmodel.AudiobookViewModel

enum class AudiobookViewType { List, Card }

@Composable
fun AudiobookScreen(
    navController: NavController,
    viewModel: AudiobookViewModel = viewModel()
) {
    val audiobook = viewModel.audiobook
    var viewType by remember { mutableStateOf(AudiobookViewType.Card) }
    var isExpanded by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    AsyncImage(
                        model = audiobook.coverArtUrl,
                        contentDescription = "Cover art for ${audiobook.title}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = audiobook.title,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "By ${audiobook.author}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Narrated by ${audiobook.narrator}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = audiobook.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { viewType = AudiobookViewType.Card }) {
                    Icon(
                        Icons.Default.GridView,
                        contentDescription = "Card View",
                        tint = if (viewType == AudiobookViewType.Card) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                IconButton(onClick = { viewType = AudiobookViewType.List }) {
                    Icon(
                        Icons.Default.ViewList,
                        contentDescription = "List View",
                        tint = if (viewType == AudiobookViewType.List) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { isExpanded = true }) {
                    Icon(Icons.Default.UnfoldMore, contentDescription = "Expand All")
                }
                IconButton(onClick = { isExpanded = false }) {
                    Icon(Icons.Default.UnfoldLess, contentDescription = "Collapse All")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Chapters",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item {
            AnimatedVisibility(visible = isExpanded) {
                when (viewType) {
                    AudiobookViewType.Card -> ChapterGridView(audiobook.chapters, navController)
                    AudiobookViewType.List -> ChapterListView(audiobook.chapters, navController)
                }
            }
        }
    }
}

@Composable
fun ChapterGridView(chapters: List<AudioChapter>, navController: NavController) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.height(400.dp) // Adjust height as needed
    ) {
        items(chapters) { chapter ->
            ChapterCard(chapter, navController)
        }
    }
}

@Composable
fun ChapterCard(chapter: AudioChapter, navController: NavController) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { navController.navigate(Screen.AudioPlayer.route.replace("{episodeId}", chapter.title)) },
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            AsyncImage(
                model = chapter.coverArtUrl,
                contentDescription = "Cover art for ${chapter.title}",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.6f),
                contentScale = ContentScale.Crop
            )
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = chapter.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { showMenu = !showMenu }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More options")
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(text = { Text(chapter.description) }, onClick = { showMenu = false })
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterListView(chapters: List<AudioChapter>, navController: NavController) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        chapters.forEachIndexed { index, chapter ->
            ChapterListItem(chapter, navController)
            if (index < chapters.lastIndex) {
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}

@Composable
fun ChapterListItem(chapter: AudioChapter, navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate(Screen.AudioPlayer.route.replace("{episodeId}", chapter.title)) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = chapter.coverArtUrl,
            contentDescription = "Cover for ${chapter.title}",
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.padding(horizontal = 16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = chapter.description,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
