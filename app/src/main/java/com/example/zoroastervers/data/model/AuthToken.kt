package com.example.zoroastervers.data.model

data class AuthToken(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long
)
