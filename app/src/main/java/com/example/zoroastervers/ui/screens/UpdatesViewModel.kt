package com.example.zoroastervers.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.model.AppUpdate
import com.example.zoroastervers.data.repository.UpdateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpdatesViewModel @Inject constructor(
    private val updateRepository: UpdateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UpdatesUiState())
    val uiState: StateFlow<UpdatesUiState> = _uiState.asStateFlow()

    init {
        loadUpdates()
    }

    private fun loadUpdates() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            updateRepository.getAppUpdates().collect { updates ->
                _uiState.update { it.copy(updates = updates, isLoading = false) }
            }
        }
    }
}

data class UpdatesUiState(
    val updates: List<AppUpdate> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)