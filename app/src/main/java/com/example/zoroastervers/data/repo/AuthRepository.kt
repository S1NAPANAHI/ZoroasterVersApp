package com.example.zoroastervers.data.repo

import com.example.zoroastervers.data.model.User
import com.example.zoroastervers.data.model.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun isAuthenticated(): Boolean
    suspend fun signUp(username: String, email: String, password: String): Flow<Result<Unit>>
    suspend fun signIn(email: String, password: String): Flow<Result<Unit>>
    suspend fun signInWithGoogle(googleIdToken: String): Flow<Result<Unit>>
    suspend fun signOut(): Flow<Result<Unit>>
    suspend fun requestPasswordReset(email: String): Flow<Result<Unit>>
    suspend fun getCurrentUser(): Flow<Result<User?>>
    fun getCurrentUserRole(): UserRole
}
