package com.example.bukuku.data.auth

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val authState: StateFlow<AuthState>

    suspend fun signIn(
        emailInput: String,
        simulateCancel: Boolean = false,
        simulateError: Boolean = false
    ): Result<UserSession>

    suspend fun signOut()

    suspend fun simulateUnauthorized401()

    suspend fun recoverFromExpiredSession(): Boolean
}
