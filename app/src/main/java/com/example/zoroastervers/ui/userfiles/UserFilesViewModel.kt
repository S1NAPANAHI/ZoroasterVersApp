package com.example.zoroastervers.ui.userfiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.repository.UserFilesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserFilesUiState(
    val folderUris: List<String> = emptyList()
)

@HiltViewModel
class UserFilesViewModel @Inject constructor(
    private val userFilesRepository: UserFilesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserFilesUiState())
    val uiState: StateFlow<UserFilesUiState> = _uiState

    init {
        userFilesRepository.getFolderUris()
            .onEach { uris ->
                _uiState.value = _uiState.value.copy(folderUris = uris.toList())
            }
            .launchIn(viewModelScope)
    }

    fun addFolderUri(uri: String) {
        viewModelScope.launch {
            userFilesRepository.addFolderUri(uri)
        }
    }
}
