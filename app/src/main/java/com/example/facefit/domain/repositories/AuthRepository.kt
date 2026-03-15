package com.example.facefit.domain.repositories

import com.example.facefit.domain.models.AuthState
import com.example.facefit.domain.models.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    val authState: Flow<AuthState>

    suspend fun signIn(email: String, password: String): Result<User>

    suspend fun signUp(email: String, password: String, displayName: String): Result<User>

    fun signOut()

    fun getCurrentUser(): User?

}