package com.example.zoroastervers.search

data class SearchHistoryItem(
    val id: Long = 0L,
    val query: String,
    val searchMode: SearchMode,
    val resultCount: Int,
    val timestamp: Long
)
