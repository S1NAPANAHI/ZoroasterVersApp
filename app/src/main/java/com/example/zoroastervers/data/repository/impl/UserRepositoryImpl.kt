package com.example.zoroastervers.data.repository.impl

import com.example.zoroastervers.data.model.User
import com.example.zoroastervers.data.model.UserProfile
import com.example.zoroastervers.data.model.UserRole
import com.example.zoroastervers.data.repository.UserRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : UserRepository {

    // TODO: This should ideally be fetched from user metadata or a more secure configuration
    private val ADMIN_USER_ID = "3c6b687c-bbfe-4414-a8de-8e49157b4ffa"

    override suspend fun getCurrentUser(): User? {
        return null
    }

    override suspend fun getUserProfile(userId: String): UserProfile? {
        return null
    }

    override suspend fun updateUserProfile(profile: UserProfile): Boolean {
        return false
    }

    override suspend fun followAuthor(authorId: String): Boolean {
        return false
    }

    override suspend fun unfollowAuthor(authorId: String): Boolean {
        return false
    }

    override suspend fun getFollowers(authorId: String): Flow<List<UserProfile>> {
        return flowOf(emptyList())
    }

    override suspend fun getFollowing(userId: String): Flow<List<UserProfile>> {
        return flowOf(emptyList())
    }

    override fun isFollowing(authorId: String): Flow<Boolean> {
        return flowOf(false)
    }

    override suspend fun getCurrentUserRole(): UserRole {
        val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
        return if (currentUserId == ADMIN_USER_ID) {
            UserRole.ADMIN
        } else {
            UserRole.READER
        }
    }
}
