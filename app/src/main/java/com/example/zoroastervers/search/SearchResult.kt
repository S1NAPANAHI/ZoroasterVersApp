package com.example.zoroastervers.search

data class SearchResult(
    val id: String,
    val title: String,
    val content: String,
    val highlightedText: String,
    val relevanceScore: Float = 0.0f,
    val searchMode: SearchMode? = null,
    val bookId: String? = null,
    val themes: List<String> = emptyList()
)

data class DomainSearchState(
    val results: List<SearchResult>,
    val loading: Boolean = false
)
