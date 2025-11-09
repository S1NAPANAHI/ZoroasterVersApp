package com.example.zoroastervers.search

data class SavedSearch(
    val id: Long = 0L,
    val name: String,
    val query: String,
    val filters: SearchFilters,
    val createdAt: Long
)
