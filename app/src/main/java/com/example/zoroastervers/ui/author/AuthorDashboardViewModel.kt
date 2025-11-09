package com.example.zoroastervers.ui.author

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.model.UserRole
import com.example.zoroastervers.data.repo.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthorDashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthorDashboardUiState())
    val uiState: StateFlow<AuthorDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser().first().getOrNull()
            val userRole = user?.role ?: UserRole.READER
            val isAuthor = user?.isAuthor ?: false

            _uiState.update { it.copy(hasAuthorAccess = userRole == UserRole.ADMIN || isAuthor) }
            if (userRole == UserRole.ADMIN || isAuthor) {
                loadAuthorContent()
            }
        }
    }

    fun loadAuthorContent() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                // TODO: Load from repository
                // For now, let's use mock data
                val mockContent = listOf(
                    PublishedContent(
                        id = "1",
                        title = "The Sacred Fire Chronicles - Chapter 1",
                        type = ContentType.EBOOK,
                        views = 1250,
                        publishedDate = "Oct 25, 2025",
                        status = ContentStatus.PUBLISHED,
                        description = "The first chapter in the epic saga of the sacred fire.",
                        thumbnailUrl = "https://picsum.photos/seed/zoroaster/200/300",
                        likes = 123,
                        comments = 45
                    ),
                    PublishedContent(
                        id = "2",
                        title = "Ancient Wisdom Podcast - Episode 1",
                        type = ContentType.PODCAST,
                        views = 890,
                        publishedDate = "Oct 20, 2025",
                        status = ContentStatus.PUBLISHED,
                        description = "Exploring the depths of ancient wisdom in our first episode.",
                        thumbnailUrl = "https://picsum.photos/seed/zoroaster2/200/300",
                        likes = 88,
                        comments = 12
                    )
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        publishedContent = mockContent,
                        totalContent = mockContent.size,
                        totalReads = mockContent.sumOf { content -> content.views },
                        totalFollowers = 342 // Mock data
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
}

data class AuthorDashboardUiState(
    val isLoading: Boolean = false,
    val publishedContent: List<PublishedContent> = emptyList(),
    val totalContent: Int = 0,
    val totalReads: Int = 0,
    val totalFollowers: Int = 0,
    val error: String? = null,
    val hasAuthorAccess: Boolean = false
)
