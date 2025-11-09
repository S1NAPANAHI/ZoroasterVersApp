package com.example.zoroastervers.data.repo

import android.util.Log
import com.example.zoroastervers.data.model.User
import com.example.zoroastervers.data.model.UserRole
import io.github.jan_tennert.supabase.SupabaseClient
import io.github.jan_tennert.supabase.gotrue.SessionStatus
import io.github.jan_tennert.supabase.gotrue.auth
import io.github.jan_tennert.supabase.gotrue.providers.Google
import io.github.jan_tennert.supabase.gotrue.providers.builtin.Email
import io.github.jan_tennert.supabase.gotrue.providers.builtin.IDToken
import io.github.jan_tennert.supabase.gotrue.session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : AuthRepository {

    companion object {
        private const val TAG = "AuthRepositoryImpl"
    }

    override val currentUser: Flow<User?> = supabaseClient.auth.sessionStatus.map { status ->
        when (status) {
            is SessionStatus.Authenticated -> {
                val supabaseUser = status.session.user
                val userMetadata = supabaseUser?.userMetadata
                val username = userMetadata?.get("username") as? String
                val isPremium = userMetadata?.get("is_premium") as? Boolean ?: false
                val isAuthor = userMetadata?.get("is_author") as? Boolean ?: false

                val roleString = userMetadata?.get("role") as? String
                val role = when (roleString) {
                    "ADMIN" -> UserRole.ADMIN
                    else -> UserRole.READER // Default to READER if role is not specified or unrecognized
                }

                User(
                    id = supabaseUser?.id ?: "",
                    email = supabaseUser?.email ?: "",
                    username = username,
                    displayName = null,
                    isAuthor = isAuthor,
                    isPremium = isPremium,
                    role = role
                )
            }
            else -> null
        }
    }

    override suspend fun isAuthenticated(): Boolean {
        return supabaseClient.auth.currentUserOrNull() != null
    }

    override suspend fun signUp(username: String, email: String, password: String): Flow<Result<Unit>> = flow {
        try {
            supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
                this.data = buildJsonObject {
                    put("username", username)
                }
            }
            emit(Result.success(Unit))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun signIn(email: String, password: String): Flow<Result<Unit>> = flow {
        Log.d(TAG, "Attempting sign in for: $email with password: $password")
        try {
            val result = supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            Log.d(TAG, "Sign in successful for: $email. Result: $result")
            emit(Result.success(Unit))
        } catch (e: Exception) {
            Log.e(TAG, "Sign in failed with exception: ${e.message}", e)
            emit(Result.failure(e))
        }
    }

    override suspend fun signInWithGoogle(googleIdToken: String): Flow<Result<Unit>> = flow {
        try {
            supabaseClient.auth.signInWith(IDToken) {
                idToken = googleIdToken
                provider = Google
            }
            emit(Result.success(Unit))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun signOut(): Flow<Result<Unit>> = flow {
        try {
            supabaseClient.auth.signOut()
            emit(Result.success(Unit))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun requestPasswordReset(email: String): Flow<Result<Unit>> = flow {
        try {
            supabaseClient.auth.resetPasswordForEmail(email)
            emit(Result.success(Unit))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override suspend fun getCurrentUser(): Flow<Result<User?>> = flow {
        val supabaseUser = supabaseClient.auth.currentUserOrNull()
        val appUser = supabaseUser?.let { user ->
            val userMetadata = user.userMetadata
            val username = userMetadata?.get("username") as? String
            val isPremium = userMetadata?.get("is_premium") as? Boolean ?: false
            val isAuthor = userMetadata?.get("is_author") as? Boolean ?: false

            val roleString = userMetadata?.get("role") as? String
            val role = when (roleString) {
                "ADMIN" -> UserRole.ADMIN
                else -> UserRole.READER // Default to READER if role is not specified or unrecognized
            }

            User(
                id = user.id,
                email = user.email ?: "",
                username = username,
                displayName = null,
                isAuthor = isAuthor,
                isPremium = isPremium,
                role = role
            )
        }
        emit(Result.success(appUser))
    }

    override fun getCurrentUserRole(): UserRole {
        val supabaseUser = supabaseClient.auth.currentUserOrNull()
        val userMetadata = supabaseUser?.userMetadata
        val roleString = userMetadata?.get("role") as? String
        return when (roleString) {
            "ADMIN" -> UserRole.ADMIN
            else -> UserRole.READER // Default to READER if role is not specified or unrecognized
        }
    }
}
