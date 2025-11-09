package com.example.zoroastervers

import com.example.zoroastervers.data.model.User

sealed class AuthUiState {
    data class Authenticated(val currentUser: User) : AuthUiState()
    object Unauthenticated : AuthUiState()
    object Loading : AuthUiState()
}