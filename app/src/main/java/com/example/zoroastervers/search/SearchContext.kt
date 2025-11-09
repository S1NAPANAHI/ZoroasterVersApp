package com.example.zoroastervers.search

sealed class SearchContext {
    data class Chapter(val chapterId: String) : SearchContext()
    data class Book(val bookId: String) : SearchContext()
    data class UserContent(val includeBookmarks: Boolean, val includeHighlights: Boolean) : SearchContext()
}