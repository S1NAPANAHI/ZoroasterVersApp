package com.example.zoroastervers.search

data class SearchFilters(
    val language: String? = null,
    val dateRange: Pair<Long, Long>? = null,
    val themes: List<String> = emptyList(),
    val chapterIds: List<String> = emptyList(),
    val books: List<String> = emptyList(),
    val hasBookmarks: Boolean = false,
    val hasHighlights: Boolean = false,
    val readingLevel: ReadingLevel? = null
)
