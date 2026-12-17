package com.example.bukuku.data.auth

data class UserSession(
    val userId: String,
    val displayName: String,
    val role: String = "member",
    val expiresAtMillis: Long,
    val sessionActive: Boolean = true
) {
    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return !sessionActive || nowMillis >= expiresAtMillis
    }
}

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val session: UserSession) : AuthState
    data class Error(
        val message: String,
        val isSessionExpired: Boolean = false
    ) : AuthState
}
