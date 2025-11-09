package com.example.zoroastervers.network.model

import com.google.gson.annotations.SerializedName

// ===== AUTH REQUEST/RESPONSE MODELS =====

data class SignUpRequest(
    val email: String,
    val password: String,
    val userData: Map<String, Any>? = null
)

data class SignInRequest(
    val email: String,
    val password: String
)

data class GoogleSignInRequest(
    @SerializedName("id_token")
    val idToken: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class PasswordResetRequest(
    val email: String
)

data class AuthResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String?,
    @SerializedName("expires_at")
    val expiresAt: Long?,
    val user: User
)

data class RefreshResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String?,
    @SerializedName("expires_at")
    val expiresAt: Long?
)

data class UserResponse(
    val user: User
)

data class SignOutResponse(
    val message: String
)

// ===== USER MODEL =====

data class User(
    val id: String,
    val email: String,
    val role: String = "user",
    val name: String? = null,
    val avatar: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)


// ===== SUBSCRIPTION MODELS =====

data class SubscriptionStatus(
    @SerializedName("is_active")
    val isActive: Boolean,
    val plan: String? = null,
    @SerializedName("expires_at")
    val expiresAt: String? = null,
    val features: List<String> = emptyList()
)

data class SubscriptionStatusResponse(
    val subscription: SubscriptionStatus
)

// ===== ERROR MODELS =====

data class ApiError(
    val error: String,
    val message: String,
    val code: Int? = null,
    val details: Map<String, Any>? = null
)