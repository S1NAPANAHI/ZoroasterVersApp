package com.example.zoroastervers.ui.model

data class LibraryUiState(
    val books: List<LibraryItem> = emptyList(),
    val characters: List<CharacterDisplayItem> = emptyList(),
    val isLoadingBooks: Boolean = false,
    val isLoadingCharacters: Boolean = false,
    val booksError: String? = null,
    val charactersError: String? = null,
    val searchQuery: String = ""
)
