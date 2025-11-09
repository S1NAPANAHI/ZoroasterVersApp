package com.example.zoroastervers.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.zoroastervers.search.DomainSearchState
import com.example.zoroastervers.search.SearchResult

@Composable
fun QuickActionsRow(
    onShowFilters: () -> Unit,
    onShowHistory: () -> Unit,
    onShowSaved: () -> Unit,
    hasActiveFilters: Boolean,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.SpaceEvenly) {
        IconButton(onClick = onShowFilters) {
            Icon(Icons.Default.FilterList, contentDescription = "Show Filters")
        }
        IconButton(onClick = onShowHistory) {
            Icon(Icons.Default.History, contentDescription = "Show History")
        }
        IconButton(onClick = onShowSaved) {
            Icon(Icons.Default.Save, contentDescription = "Show Saved Searches")
        }
    }
}

@Composable
fun SearchResultsView(
    searchState: DomainSearchState,
    onResultClick: (String) -> Unit,
    onBookmarkResult: (SearchResult) -> Unit,
    onShareResult: (SearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(searchState.results) { result ->
            Column {
                Text(text = result.title)
                Text(text = result.highlightedText)
                Row {
                    IconButton(onClick = { onBookmarkResult(result) }) {
                        Icon(Icons.Default.Bookmark, contentDescription = "Bookmark")
                    }
                    IconButton(onClick = { onShareResult(result) }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                }
            }
        }
    }
}
