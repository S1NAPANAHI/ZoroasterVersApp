package com.example.zoroastervers.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.ContentRepository
import com.example.zoroastervers.data.manager.TokenManager
import com.example.zoroastervers.ui.model.CharacterDisplayItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CharactersUiState(
    val characters: List<CharacterDisplayItem> = emptyList(),
    val isLoadingCharacters: Boolean = false,
    val charactersError: String? = null,
    val searchQuery: String = ""
)

@HiltViewModel
class CharactersViewModel @Inject constructor(
    private val contentRepository: ContentRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<CharactersUiState> = combine(
        contentRepository.characters,
        contentRepository.isLoadingCharacters,
        contentRepository.charactersError,
        _searchQuery
    ) { characters, isLoadingCharacters, charactersError, query ->
        val filteredCharacters = if (query.isBlank()) {
            characters
        } else {
            characters.filter { character ->
                character.name.contains(query, ignoreCase = true) ||
                        character.description.contains(query, ignoreCase = true)
            }
        }

        CharactersUiState(
            characters = filteredCharacters,
            isLoadingCharacters = isLoadingCharacters,
            charactersError = charactersError,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CharactersUiState()
    )

    init {
        loadCharacters()
    }

    fun loadCharacters(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            val authToken = tokenManager.getAccessToken()
            contentRepository.loadCharacters(forceRefresh)
        }
    }

    fun refresh() {
        loadCharacters(forceRefresh = true)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
}
