package com.example.zoroastervers.search

data class SearchAnalytics(
    val totalSearches: Int = 0,
    val topQueries: List<Pair<String, Int>> = emptyList(),
    val searchSuccessRate: Float = 0f,
    val averageResultsPerSearch: Float = 0f,
    val semanticSearchUsage: Float = 0f
)