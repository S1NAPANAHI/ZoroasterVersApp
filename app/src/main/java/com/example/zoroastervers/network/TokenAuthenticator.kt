package com.example.zoroastervers.network

import com.example.zoroastervers.network.model.RefreshTokenRequest
import com.example.zoroastervers.network.model.RefreshResponse
import com.example.zoroastervers.data.manager.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val authApiService: AuthApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val originalRequest = response.request
        val currentAccessToken = runBlocking { tokenManager.getAccessToken() }

        // If the request already has an Authorization header with the current token,
        // and we're getting a 401, it means the token is expired. We should try to refresh.
        if (currentAccessToken != null && originalRequest.header("Authorization") == "Bearer $currentAccessToken") {
            val refreshToken = runBlocking { tokenManager.getRefreshToken() }

            if (refreshToken != null) {
                // Synchronously refresh the token
                val newAuthTokenResponse = runBlocking {
                    try {
                        authApiService.refreshToken(RefreshTokenRequest(refreshToken))
                    } catch (e: Exception) {
                        tokenManager.clearTokensOnly()
                        null
                    }
                }

                if (newAuthTokenResponse != null && newAuthTokenResponse.isSuccessful && newAuthTokenResponse.body() != null) {
                    val refreshResponse = newAuthTokenResponse.body()!!
                    runBlocking { tokenManager.saveTokens(refreshResponse.accessToken, refreshResponse.refreshToken ?: "", refreshResponse.expiresAt ?: 0) }
                    return originalRequest.newBuilder()
                        .header("Authorization", "Bearer ${refreshResponse.accessToken}")
                        .build()
                } else {
                    runBlocking { tokenManager.clearTokensOnly() }
                    return null
                }
            }
        }
        // If no refresh token, or if it's not an authenticated request, or if refresh failed,
        // let the original request fail.
        return null
    }
}