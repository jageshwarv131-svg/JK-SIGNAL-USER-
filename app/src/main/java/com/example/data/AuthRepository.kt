package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class AuthRepository(context: Context) {
    private val prefs = context.getSharedPreferences("jk_signal_auth", Context.MODE_PRIVATE)

    init {
        val savedToken = prefs.getString("auth_token", null)
        if (!savedToken.isNullOrBlank()) {
            SupabaseClient.authToken = savedToken
        }
    }

    suspend fun signIn(email: String, password: String): Result<SupabaseUser> = withContext(Dispatchers.IO) {
        try {
            val response = SupabaseClient.api.signIn(mapOf("email" to email, "password" to password))
            if (response.accessToken != null && response.user != null) {
                SupabaseClient.authToken = response.accessToken
                prefs.edit().putString("auth_token", response.accessToken).apply()
                Result.success(response.user)
            } else {
                Result.failure(Exception("Authentication failed: invalid response"))
            }
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Result.failure(Exception("HTTP ${e.code()}: ${errorBody ?: e.message()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUp(email: String, password: String): Result<SupabaseUser> = withContext(Dispatchers.IO) {
        try {
            val response = SupabaseClient.api.signUp(mapOf("email" to email, "password" to password))
            if (response.accessToken != null && response.user != null) {
                SupabaseClient.authToken = response.accessToken
                prefs.edit().putString("auth_token", response.accessToken).apply()
                Result.success(response.user)
            } else {
                Result.failure(Exception("Registration failed: please check credentials or email confirmation"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserRole(userId: String): String? = withContext(Dispatchers.IO) {
        try {
            val profiles = SupabaseClient.api.getProfile("eq.$userId")
            profiles.firstOrNull()?.role
        } catch (e: Exception) {
            null
        }
    }

    fun signOut() {
        SupabaseClient.authToken = null
        prefs.edit().remove("auth_token").apply()
    }

    fun isLoggedIn(): Boolean {
        return !prefs.getString("auth_token", null).isNullOrBlank()
    }
}
