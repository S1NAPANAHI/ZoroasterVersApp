package com.example.zoroastervers.search

sealed class SearchSuggestion {
    data class History(val query: String, val resultCount: Int, val relevance: Float = 1.0f) : SearchSuggestion()
    data class Content(val title: String, val type: String, val relevance: Float = 1.0f) : SearchSuggestion()
    data class Semantic(val concept: String, val confidence: Float, val relevance: Float = 1.0f) : SearchSuggestion()
}