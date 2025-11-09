package com.example.zoroastervers.ui.audio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.audiobook.AudiobookRepository
import com.example.zoroastervers.data.model.Audiobook
import com.example.zoroastervers.data.model.AudioEpisode
import com.example.zoroastervers.data.model.ListeningProgress
import com.example.zoroastervers.data.podcast.PodcastRepository
import com.example.zoroastervers.data.repo.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.zoroastervers.data.model.AudioType

data class ContinueListeningItem(
    val progress: ListeningProgress,
    val episode: AudioEpisode,
    val audiobook: Audiobook
)

data class AudioHomeUiState(
    val isLoading: Boolean = false,
    val audiobooks: List<Audiobook> = emptyList(),
    val featuredAudiobooks: List<Audiobook> = emptyList(),
    val podcasts: List<com.example.zoroastervers.data.podcast.Podcast> = emptyList(),
    val featuredPodcasts: List<com.example.zoroastervers.data.podcast.Podcast> = emptyList(),
    val categories: List<String> = emptyList(),
    val continueListening: List<ContinueListeningItem> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class AudioHomeViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AudioHomeUiState())
    val uiState: StateFlow<AudioHomeUiState> = _uiState.asStateFlow()

    private val audiobookRepository = AudiobookRepository()
    private val podcastRepository = PodcastRepository()

    init {
        loadLocalAudioContent()
    }

    private fun loadLocalAudioContent() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val audiobook = audiobookRepository.getAudiobook()
                val podcast = podcastRepository.getPodcast()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    audiobooks = listOf(audiobook),
                    podcasts = listOf(podcast)
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load audio content: ${e.message}"
                )
            }
        }
    }
}
