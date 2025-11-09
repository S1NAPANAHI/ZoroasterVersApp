package com.example.zoroastervers.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.local.LocalBook
import com.example.zoroastervers.data.repository.LocalBookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyLibraryViewModel @Inject constructor(
    private val localBookRepository: LocalBookRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyLibraryUiState())
    val uiState: StateFlow<MyLibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                localBookRepository.getRecentlyReadLocalBooks(5),
                localBookRepository.getAllLocalBooks(),
                localBookRepository.getAllLocalCategories()
            ) { recentlyRead, allBooks, categories ->
                _uiState.update {
                    it.copy(
                        recentlyReadBooks = recentlyRead,
                        allBooks = allBooks,
                        categories = categories
                    )
                }
            }.collect { }
        }
    }

    fun addBook(book: LocalBook) {
        viewModelScope.launch {
            localBookRepository.addLocalBook(book)
        }
    }

    fun updateBook(book: LocalBook) {
        viewModelScope.launch {
            localBookRepository.updateLocalBook(book)
        }
    }

    fun deleteBook(bookId: Long) {
        viewModelScope.launch {
            localBookRepository.deleteLocalBook(bookId)
        }
    }

    fun updateSelectedCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }
}

data class MyLibraryUiState(
    val recentlyReadBooks: List<LocalBook> = emptyList(),
    val allBooks: List<LocalBook> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String = "All",
    val isLoading: Boolean = false,
    val error: String? = null
)