package com.example.zoroastervers.ui.author.upload

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.repository.UpdateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PublishUpdateViewModel @Inject constructor(
    private val updateRepository: UpdateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PublishUpdateUiState())
    val uiState: StateFlow<PublishUpdateUiState> = _uiState.asStateFlow()

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun onMessageChange(message: String) {
        _uiState.update { it.copy(message = message) }
    }

    fun publishUpdate(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isPublishing = true, error = null) }
            val success = updateRepository.publishUpdate(uiState.value.title, uiState.value.message)
            if (success) {
                onSuccess()
            } else {
                _uiState.update { it.copy(error = "Failed to publish update") }
            }
            _uiState.update { it.copy(isPublishing = false) }
        }
    }
}

data class PublishUpdateUiState(
    val title: String = "",
    val message: String = "",
    val isPublishing: Boolean = false,
    val error: String? = null
) {
    val canPublish: Boolean
        get() = title.isNotBlank() && message.isNotBlank() && !isPublishing
}