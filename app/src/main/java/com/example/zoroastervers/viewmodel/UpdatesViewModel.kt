package com.example.zoroastervers.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.ContentRepository
import com.example.zoroastervers.data.model.AppUpdate
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class UpdatesViewModel @Inject constructor(
    private val contentRepository: ContentRepository
) : ViewModel() {

    val updates: StateFlow<List<AppUpdate>> = contentRepository.updates
    val isLoading: StateFlow<Boolean> = contentRepository.isLoadingUpdates
    val error: StateFlow<String?> = contentRepository.updatesError

    init {
        loadUpdates()
    }

    fun loadUpdates(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            contentRepository.loadUpdates(forceRefresh)
        }
    }
}
