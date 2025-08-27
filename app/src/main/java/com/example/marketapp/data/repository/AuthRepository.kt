package com.example.marketapp.data.repository

import com.example.marketapp.data.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun register(name: String, email: String, password: String): Result<User>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun logout()
    suspend fun getCurrentUser(): User?
    suspend fun updateUserProfile(user: User): Result<User>
    suspend fun isUserLoggedIn(): Boolean
    suspend fun saveUserSession(user: User)
    suspend fun clearUserSession()
    fun observeAuthState(): Flow<Boolean>
} 