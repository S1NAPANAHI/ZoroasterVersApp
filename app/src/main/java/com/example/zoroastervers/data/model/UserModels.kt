package com.example.zoroastervers.data.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val email: String,
    val username: String? = null,
    val displayName: String? = null,
    val isAuthor: Boolean = false,
    val isPremium: Boolean = false,
    val role: UserRole = UserRole.READER
)

@Serializable
data class UserProfile(
    val id: String,
    val username: String?,
    val displayName: String?,
    val bio: String?,
    val avatarUrl: String?,
    val website: String?,
    val isAuthor: Boolean,
    val followerCount: Int,
    val followingCount: Int,
    val createdAt: String,
    val updatedAt: String
)