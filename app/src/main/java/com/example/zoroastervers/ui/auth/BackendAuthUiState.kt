package com.example.zoroastervers.ui.auth

sealed class BackendAuthUiState {
    object Idle : BackendAuthUiState()
    object Loading : BackendAuthUiState()
    data class Success(val message: String) : BackendAuthUiState()
    data class Error(val message: String) : BackendAuthUiState()
}