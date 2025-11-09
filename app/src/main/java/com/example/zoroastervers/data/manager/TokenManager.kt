package com.example.zoroastervers.data.manager

import com.example.zoroastervers.network.model.User

interface TokenManager {
    suspend fun saveTokens(accessToken: String, refreshToken: String, expiresAt: Long)
    suspend fun updateTokens(accessToken: String, refreshToken: String, expiresAt: Long)
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    fun getTokenExpirationTime(): Long
    fun isTokenExpired(): Boolean
    suspend fun saveUserInfo(userId: String, email: String, role: String)
    suspend fun getUserId(): String?
    suspend fun getUserEmail(): String?
    suspend fun getUserRole(): String?
    suspend fun isAuthenticated(): Boolean
    suspend fun clearTokens()
    suspend fun clearTokensOnly()
    suspend fun getAuthorizationHeader(): String?
    fun shouldRefreshToken(): Boolean
}