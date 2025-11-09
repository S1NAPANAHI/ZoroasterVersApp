package com.example.zoroastervers.ui.audio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.zoroastervers.data.model.Audiobook
import com.example.zoroastervers.data.podcast.Podcast
import com.example.zoroastervers.ui.components.AudiobookCardSkeleton
import com.example.zoroastervers.ui.components.AudiobookListItemSkeleton
import com.example.zoroastervers.ui.components.ProminentContinueListeningCardSkeleton
import com.example.zoroastervers.ui.components.ProminentFeaturedAudiobookCardSkeleton
import com.example.zoroastervers.ui.util.customClickable

enum class AudioContentType { Audiobooks, Podcasts }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioHomeScreen(
    onNavigateToAudiobookDetail: (String) -> Unit,
    onNavigateToPodcastDetail: (String) -> Unit,
    onNavigateToPlayer: (String) -> Unit,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    viewModel: AudioHomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedContentType by remember { mutableStateOf(AudioContentType.Audiobooks) }

    Scaffold(
        topBar = {
            Column {
                AudioHomeTopAppBar(
                    onMenuClick = onMenuClick,
                    onSearchClick = onSearchClick
                )
                AudioContentTypeTabs(
                    selectedContentType = selectedContentType,
                    onContentTypeSelected = { selectedContentType = it }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (uiState.isLoading) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    ProminentContinueListeningCardSkeleton()
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(3) { ProminentContinueListeningCardSkeleton(modifier = Modifier.width(250.dp)) }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    ProminentFeaturedAudiobookCardSkeleton()
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(3) { AudiobookCardSkeleton() }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    repeat(5) { AudiobookListItemSkeleton() }
                }
            } else if (uiState.errorMessage != null) {
                Text("Error: ${uiState.errorMessage}", color = MaterialTheme.colorScheme.error)
            } else {
                AnimatedVisibility(
                    visible = selectedContentType == AudioContentType.Audiobooks,
                    enter = slideInHorizontally(initialOffsetX = { it }),
                    exit = slideOutHorizontally(targetOffsetX = { -it })
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        val allAudiobooks = uiState.audiobooks

                        item {
                            Text(
                                text = "All Audiobooks",
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (allAudiobooks.isNotEmpty()) {
                            items(allAudiobooks) { audiobook ->
                                AudiobookListItem(
                                    audiobook = audiobook,
                                    onClick = { onNavigateToAudiobookDetail(audiobook.id) }
                                )
                            }
                        } else {
                            item {
                                Text(
                                    text = "No audiobooks available.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = selectedContentType == AudioContentType.Podcasts,
                    enter = slideInHorizontally(initialOffsetX = { it }),
                    exit = slideOutHorizontally(targetOffsetX = { -it })
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        val allPodcasts = uiState.podcasts

                        item {
                            Text(
                                text = "All Podcasts",
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (allPodcasts.isNotEmpty()) {
                            items(allPodcasts) { podcast ->
                                PodcastListItem(
                                    podcast = podcast,
                                    onClick = { onNavigateToPodcastDetail(podcast.id) }
                                )
                            }
                        } else {
                            item {
                                Text(
                                    text = "No podcasts available.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AudioHomeTopAppBar(onMenuClick: () -> Unit, onSearchClick: () -> Unit) {
    TopAppBar(
        title = { Text("Audio Library") },
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Default.Menu, contentDescription = "Menu")
            }
        },
        actions = {
            IconButton(onClick = onSearchClick) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}

@Composable
private fun AudioContentTypeTabs(selectedContentType: AudioContentType, onContentTypeSelected: (AudioContentType) -> Unit) {
    TabRow(
        selectedTabIndex = selectedContentType.ordinal,
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    ) {
        AudioContentType.values().forEach { contentType ->
            Tab(
                selected = selectedContentType == contentType,
                onClick = { onContentTypeSelected(contentType) },
                text = { Text(contentType.name) }
            )
        }
    }
}

@Composable
fun AudiobookCard(
    audiobook: Audiobook,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(150.dp)
            .customClickable(onClick = onClick)
    ) {
        AsyncImage(
            model = audiobook.coverArtUrl,
            contentDescription = "Cover art for ${audiobook.title}",
            modifier = Modifier
                .size(150.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = audiobook.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = audiobook.author,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AudiobookListItem(
    audiobook: Audiobook,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .customClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = audiobook.coverArtUrl,
            contentDescription = "Cover art for ${audiobook.title}",
            modifier = Modifier
                .size(64.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = audiobook.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = audiobook.author,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = audiobook.category,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (audiobook.isPremium) {
            Icon(
                Icons.Filled.Star,
                contentDescription = "Premium",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
fun PodcastListItem(
    podcast: Podcast,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .customClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = podcast.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
