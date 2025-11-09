package com.example.zoroastervers.ui.podcast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Button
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
import com.example.zoroastervers.data.podcast.Episode
import com.example.zoroastervers.data.podcast.Season
import com.example.zoroastervers.ui.navigation.Screen
import com.example.zoroastervers.viewmodel.PodcastViewModel

enum class PodcastViewType { List, Card }

@Composable
fun PodcastScreen(
    navController: NavController,
    viewModel: PodcastViewModel = viewModel()
) {
    val podcast = viewModel.podcast
    var viewType by remember { mutableStateOf(PodcastViewType.Card) }
    val expandedState = remember { mutableStateOf(podcast.seasons.map { true }.toMutableList()) }

    fun expandAll() {
        expandedState.value = podcast.seasons.map { true }.toMutableList()
    }

    fun collapseAll() {
        expandedState.value = podcast.seasons.map { false }.toMutableList()
    }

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
                        model = podcast.coverArtUrl,
                        contentDescription = "Cover art for ${podcast.title}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = podcast.title,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = podcast.description,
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
                IconButton(onClick = { viewType = PodcastViewType.Card }) {
                    Icon(
                        Icons.Default.GridView,
                        contentDescription = "Card View",
                        tint = if (viewType == PodcastViewType.Card) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                IconButton(onClick = { viewType = PodcastViewType.List }) {
                    Icon(
                        Icons.Default.ViewList,
                        contentDescription = "List View",
                        tint = if (viewType == PodcastViewType.List) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { expandAll() }) {
                    Icon(Icons.Default.UnfoldMore, contentDescription = "Expand All")
                }
                IconButton(onClick = { collapseAll() }) {
                    Icon(Icons.Default.UnfoldLess, contentDescription = "Collapse All")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Seasons",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        items(podcast.seasons.size) { index ->
            when (viewType) {
                PodcastViewType.Card -> SeasonCard(podcast.seasons[index], navController, expandedState.value[index]) {
                    expandedState.value = expandedState.value.toMutableList().also { it[index] = !it[index] }
                }
                PodcastViewType.List -> SeasonList(podcast.seasons[index], navController, expandedState.value[index]) {
                    expandedState.value = expandedState.value.toMutableList().also { it[index] = !it[index] }
                }
            }
        }
    }
}

@Composable
fun SeasonCard(season: Season, navController: NavController, isExpanded: Boolean, onToggle: () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = season.title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clickable(
                    onClick = onToggle,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                )
        )
        AnimatedVisibility(visible = isExpanded) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.height(400.dp) // Adjust height as needed
            ) {
                items(season.episodes) { episode ->
                    EpisodeCard(episode, navController)
                }
            }
        }
    }
}

@Composable
fun EpisodeCard(episode: Episode, navController: NavController) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(
                onClick = { navController.navigate(Screen.AudioPlayer.route.replace("{episodeId}", episode.id)) },
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            AsyncImage(
                model = "",
                contentDescription = "Cover art for ${episode.title}",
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
                        text = episode.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { showMenu = !showMenu }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More options")
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(text = { Text("") }, onClick = { showMenu = false })
                    }
                }
            }
        }
    }
}

@Composable
fun SeasonList(season: Season, navController: NavController, isExpanded: Boolean, onToggle: () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = season.title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clickable(
                    onClick = onToggle,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                )
        )
        AnimatedVisibility(visible = isExpanded) {
            Column {
                season.episodes.forEachIndexed { index, episode ->
                    EpisodeListItem(episode, navController)
                    if (index < season.episodes.lastIndex) {
                        Divider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun EpisodeListItem(episode: Episode, navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = { navController.navigate(Screen.AudioPlayer.route.replace("{episodeId}", episode.id)) },
                indication = null,
                interactionSource = remember { MutableInteractionSource() })
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = "",
            contentDescription = "Cover for ${episode.title}",
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.padding(horizontal = 16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = episode.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
