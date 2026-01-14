package com.example.quotevault.data.repository

import com.example.quotevault.data.remote.SupabaseConfig
import com.example.quotevault.domain.model.User
import com.example.quotevault.domain.repository.AuthRepository
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email

class AuthRepositoryImpl : AuthRepository {
    private val supabase = SupabaseConfig.client
    
    override suspend fun signUp(email: String, password: String, name: String): Result<User> {
        return try {
            supabase.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            val user = getCurrentUser()
            if (user != null) Result.success(user) else Result.failure(Exception("User creation failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val user = getCurrentUser()
            if (user != null) Result.success(user) else Result.failure(Exception("Sign in failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun signOut(): Result<Unit> {
        return try {
            supabase.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            supabase.auth.resetPasswordForEmail(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getCurrentUser(): User? {
        return try {
            val session = supabase.auth.currentSessionOrNull() ?: return null
            val userInfo = session.user ?: return null
            User(
                id = userInfo.id,
                email = userInfo.email ?: "",
                name = userInfo.userMetadata?.get("name") as? String,
                avatarUrl = userInfo.userMetadata?.get("avatar_url") as? String
            )
        } catch (e: Exception) {
            null
        }
    }
    
    override fun isUserLoggedIn(): Boolean {
        return supabase.auth.currentSessionOrNull() != null
    }
}
