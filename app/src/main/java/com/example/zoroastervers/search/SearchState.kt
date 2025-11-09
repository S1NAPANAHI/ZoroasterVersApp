package com.example.zoroastervers.search

import com.example.zoroastervers.search.SearchResult

data class SearchState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val searchMode: SearchMode = SearchMode.FULL_TEXT,
    val results: List<SearchResult> = emptyList(),
    val resultCount: Int = 0,
    val searchTime: Long = 0L,
    val error: String? = null
)
