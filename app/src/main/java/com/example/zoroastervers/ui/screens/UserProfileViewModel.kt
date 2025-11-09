package com.example.zoroastervers.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.model.User
import com.example.zoroastervers.data.repo.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserProfileUiState(
    val currentUser: User? = null,
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val uiState: StateFlow<UserProfileUiState> = authRepository.currentUser
        .map { user ->
            UserProfileUiState(
                currentUser = user,
                isLoggedIn = user != null,
                isLoading = false // Assuming authRepository handles its own loading state
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfileUiState()
        )

    fun logout() {
        viewModelScope.launch {
            authRepository.signOut().collect {
                it.onSuccess { /* Handle success (e.g., navigate to login) */ }
                it.onFailure { error ->
                    // Handle error, maybe update uiState with error message
                }
            }
        }
    }
}
