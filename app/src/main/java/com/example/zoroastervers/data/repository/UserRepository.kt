package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.model.UserRole

import com.example.zoroastervers.data.model.User
import com.example.zoroastervers.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getCurrentUser(): User?
    suspend fun getUserProfile(userId: String): UserProfile?
    suspend fun updateUserProfile(profile: UserProfile): Boolean
    suspend fun followAuthor(authorId: String): Boolean
    suspend fun unfollowAuthor(authorId: String): Boolean
    suspend fun getFollowers(authorId: String): Flow<List<UserProfile>>
    suspend fun getFollowing(userId: String): Flow<List<UserProfile>>
    fun isFollowing(authorId: String): Flow<Boolean>
    suspend fun getCurrentUserRole(): UserRole
}