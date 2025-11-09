package com.example.zoroastervers.ui.audio

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.model.Audiobook
import com.example.zoroastervers.data.model.AudioEpisode
import com.example.zoroastervers.data.repo.AudioRepository
import com.example.zoroastervers.data.repo.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AudiobookDetailUiState(
    val isLoading: Boolean = false,
    val audiobook: Audiobook? = null,
    val episodes: List<AudioEpisode> = emptyList(),
    val hasStartedListening: Boolean = false, // New field to indicate if any episode has listening progress
    val errorMessage: String? = null
)

@HiltViewModel
class AudiobookDetailViewModel @Inject constructor(
    private val audioRepository: AudioRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(AudiobookDetailUiState())
    val uiState: StateFlow<AudiobookDetailUiState> = _uiState.asStateFlow()

    private val audiobookId: String = savedStateHandle.get<String>("audiobookId")!!

    init {
        loadAudiobookDetails(audiobookId)
    }

    private fun loadAudiobookDetails(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val audiobook = audioRepository.getAudiobookById(id)
                val episodes = if (audiobook != null) {
                    audioRepository.getEpisodesBySeriesId(id)
                } else {
                    emptyList()
                }

                // Check for listening progress
                val currentUserId = authRepository.currentUser.first()?.id ?: "guest_user" // Use actual user ID
                val listeningProgressList = audioRepository.getListeningProgressForUser(currentUserId).first()
                val hasStartedListening = episodes.any { episode ->
                    listeningProgressList.any { progress ->
                        progress.episodeId == episode.id && progress.currentPositionMillis > 0
                    }
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    audiobook = audiobook,
                    episodes = episodes,
                    hasStartedListening = hasStartedListening // Update the new field
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load audiobook details: ${e.message}"
                )
            }
        }
    }
}