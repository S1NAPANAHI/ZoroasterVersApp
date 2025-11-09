package com.example.zoroastervers.search

data class UserSearchProfile(
    val frequentQueries: List<String> = emptyList(),
    val preferredThemes: List<String> = emptyList(),
    val preferredBooks: List<String> = emptyList(),
    val semanticSearchPreference: Float = 0f
)