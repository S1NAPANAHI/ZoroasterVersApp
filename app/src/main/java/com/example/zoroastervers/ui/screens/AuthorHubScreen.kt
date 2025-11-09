package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AuthorHubScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            FeaturedContentSection()
        }
        item {
            RecentReleasesSection()
        }
        item {
            FromTheAuthorsDeskSection()
        }
        item {
            ExploreLibrarySection()
        }
    }
}

@Composable
private fun FeaturedContentSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Featured Content", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text("The latest release is here!", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun RecentReleasesSection() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Recent Releases", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(5) { 
                Card(modifier = Modifier.size(150.dp, 200.dp)) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Content $it")
                    }
                }
            }
        }
    }
}

@Composable
private fun FromTheAuthorsDeskSection() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("From the Author's Desk", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Here are some updates on the project...", style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ExploreLibrarySection() {
    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Button(onClick = { /* TODO: Navigate to author's library */ }) {
            Text("Explore the Full Library")
        }
    }
}
