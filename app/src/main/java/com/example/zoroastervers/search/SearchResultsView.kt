package com.example.zoroastervers.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.zoroastervers.search.DomainSearchState
import com.example.zoroastervers.search.SearchResult

@Composable

fun SearchResultsView(
    searchState: DomainSearchState,
    onResultClick: (String) -> Unit,
    onBookmarkResult: (SearchResult) -> Unit,
    onShareResult: (SearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.padding(8.dp)) {
        items(searchState.results) { result ->
            Card(
                onClick = { onResultClick(result.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(result.title, fontWeight = FontWeight.Bold)
                    Text(
                        result.highlightedText.ifBlank { result.content.take(200) },
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = { onBookmarkResult(result) }) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                        }
                        IconButton(onClick = { onShareResult(result) }) {
                            Icon(Icons.Default.Share, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}
