package com.example.zoroastervers.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.ContentRepository
import com.example.zoroastervers.data.manager.TokenManager
import com.example.zoroastervers.ui.model.CharacterDisplayItem
import com.example.zoroastervers.ui.model.LibraryItem
import com.example.zoroastervers.ui.model.LibraryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val contentRepository: ContentRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<LibraryUiState> = combine(
        contentRepository.books,
        contentRepository.isLoadingBooks,
        contentRepository.booksError
    ) { books, isLoadingBooks, booksError ->
        object {
            val books = books
            val isLoadingBooks = isLoadingBooks
            val booksError = booksError
        }
    }.combine(searchQuery) { finalIntermediate, query ->
        // Finally, combine with the search query to produce the final state
        val filteredBooks = if (query.isBlank()) {
            finalIntermediate.books
        } else {
            finalIntermediate.books.filter { book ->
                book.title.contains(query, ignoreCase = true) ||
                        book.author.contains(query, ignoreCase = true)
            }
        }

        LibraryUiState(
            books = filteredBooks,
            isLoadingBooks = finalIntermediate.isLoadingBooks,
            booksError = finalIntermediate.booksError,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LibraryUiState()
    )

    init {
        loadLibraryData()
    }

    fun loadLibraryData(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            contentRepository.loadBooks(forceRefresh = forceRefresh)
        }
    }

    fun refresh() {
        loadLibraryData(forceRefresh = true)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addBookToLibrary(book: LibraryItem) {
        contentRepository.addBookToLibrary(book)
    }

    fun getRecentlyReadBooks(): List<LibraryItem> {
        return uiState.value.books
            .filter { it.lastReadAt != null }
            .sortedByDescending { it.lastReadAt }
            .take(5)
    }

    fun getBooksInProgress(): List<LibraryItem> {
        return uiState.value.books
            .filter { it.progress > 0 && it.progress < 100 }
            .sortedByDescending { it.progress }
    }

    fun getCompletedBooks(): List<LibraryItem> {
        return uiState.value.books
            .filter { it.progress == 100 }
            .sortedByDescending { it.lastReadAt }
    }

    fun getFreeBooks(): List<LibraryItem> {
        return uiState.value.books.filter { it.isFree }
    }

    fun getPremiumBooks(): List<LibraryItem> {
        return uiState.value.books.filter { !it.isFree }
    }
}
