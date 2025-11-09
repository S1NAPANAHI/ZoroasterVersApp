package com.example.zoroastervers.data.manager

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.zoroastervers.network.model.User
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class TokenManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) : TokenManager {

    private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
    private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
    private val USER_KEY = stringPreferencesKey("user")
    private val TOKEN_EXPIRES_AT = stringPreferencesKey("token_expires_at")

    override suspend fun getAccessToken(): String? {
        return context.dataStore.data.first()[ACCESS_TOKEN_KEY]
    }

    override suspend fun getRefreshToken(): String? {
        return context.dataStore.data.first()[REFRESH_TOKEN_KEY]
    }

    override suspend fun saveTokens(accessToken: String, refreshToken: String, expiresAt: Long) {
        context.dataStore.edit { settings ->
            settings[ACCESS_TOKEN_KEY] = accessToken
            settings[REFRESH_TOKEN_KEY] = refreshToken
            settings[TOKEN_EXPIRES_AT] = expiresAt.toString()
        }
    }

    override suspend fun clearTokens() {
        context.dataStore.edit { settings ->
            settings.clear()
        }
    }

    override suspend fun clearTokensOnly() {
        context.dataStore.edit { settings ->
            settings.remove(ACCESS_TOKEN_KEY)
            settings.remove(REFRESH_TOKEN_KEY)
            settings.remove(TOKEN_EXPIRES_AT)
        }
    }

    override fun getTokenExpirationTime(): Long {
        return 0L
    }

    override fun isTokenExpired(): Boolean {
        return false
    }

    override suspend fun saveUserInfo(userId: String, email: String, role: String) {
        // Handled by saveTokens
    }

    override suspend fun getUserId(): String? {
        return null
    }

    override suspend fun getUserEmail(): String? {
        return null
    }

    override suspend fun getUserRole(): String? {
        return null
    }

    override suspend fun isAuthenticated(): Boolean {
        return false
    }

    override suspend fun getAuthorizationHeader(): String? {
        return null
    }

    override fun shouldRefreshToken(): Boolean {
        return false
    }

    override suspend fun updateTokens(accessToken: String, refreshToken: String, expiresAt: Long) {
        saveTokens(accessToken, refreshToken, expiresAt)
    }
}