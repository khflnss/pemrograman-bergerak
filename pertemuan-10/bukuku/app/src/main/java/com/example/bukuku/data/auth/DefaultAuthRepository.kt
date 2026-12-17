package com.example.bukuku.data.auth

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private class FakeSessionProvider {
    fun createSession(emailInput: String, durationMillis: Long = 15 * 60 * 1000L): UserSession {
        val cleanName = emailInput
            .substringBefore("@")
            .replace(".", " ")
            .replace("_", " ")
            .trim()
            .ifBlank { "Pembaca BukuKu" }
            .split(" ")
            .joinToString(" ") { part ->
                part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }

        return UserSession(
            userId = "usr_${cleanName.hashCode().toUInt().toString(16)}",
            displayName = cleanName,
            role = "member",
            expiresAtMillis = System.currentTimeMillis() + durationMillis,
            sessionActive = true
        )
    }

    fun renewSession(current: UserSession): UserSession? {
        if (current.userId.isBlank()) return null
        return current.copy(
            expiresAtMillis = System.currentTimeMillis() + 15 * 60 * 1000L,
            sessionActive = true
        )
    }
}

class DefaultAuthRepository : AuthRepository {

    private val provider = FakeSessionProvider()
    private val stateMutex = Mutex()
    private var recoveryAttemptedForCurrentExpiry = false
    private var lastKnownSession: UserSession? = null

    private val _authState = MutableStateFlow<AuthState>(AuthState.SignedOut)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    override suspend fun signIn(
        emailInput: String,
        simulateCancel: Boolean,
        simulateError: Boolean
    ): Result<UserSession> {
        return try {
            stateMutex.withLock {
                _authState.value = AuthState.Loading
            }
            delay(350)

            if (simulateCancel) {
                val msg = "Proses masuk dibatalkan."
                stateMutex.withLock {
                    lastKnownSession = null
                    recoveryAttemptedForCurrentExpiry = false
                    _authState.value = AuthState.SignedOut
                }
                return Result.failure(IllegalStateException(msg))
            }

            if (simulateError) {
                val msg = "Gagal masuk. Periksa input lalu coba lagi."
                stateMutex.withLock {
                    lastKnownSession = null
                    recoveryAttemptedForCurrentExpiry = false
                    _authState.value = AuthState.Error(message = msg, isSessionExpired = false)
                }
                return Result.failure(IllegalStateException(msg))
            }

            val session = provider.createSession(emailInput)
            stateMutex.withLock {
                lastKnownSession = session
                recoveryAttemptedForCurrentExpiry = false
                _authState.value = AuthState.SignedIn(session)
            }
            Result.success(session)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            val fallbackMsg = e.message ?: "Terjadi kesalahan saat masuk."
            stateMutex.withLock {
                _authState.value = AuthState.Error(message = fallbackMsg, isSessionExpired = false)
            }
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        stateMutex.withLock {
            lastKnownSession = null
            recoveryAttemptedForCurrentExpiry = false
            _authState.value = AuthState.SignedOut
        }
    }

    override suspend fun simulateUnauthorized401() {
        stateMutex.withLock {
            val expiredSession = lastKnownSession?.copy(
                expiresAtMillis = System.currentTimeMillis() - 1000L,
                sessionActive = false
            )
            lastKnownSession = expiredSession
            _authState.value = AuthState.Error(
                message = "Sesi berakhir (401). Perlu pemulihan sesi atau masuk ulang.",
                isSessionExpired = true
            )
        }
    }

    override suspend fun recoverFromExpiredSession(): Boolean {
        return stateMutex.withLock {
            if (recoveryAttemptedForCurrentExpiry) {
                lastKnownSession = null
                _authState.value = AuthState.SignedOut
                return@withLock false
            }

            recoveryAttemptedForCurrentExpiry = true
            val current = lastKnownSession
            val renewed = if (current != null) provider.renewSession(current) else null

            if (renewed != null && !renewed.isExpired()) {
                lastKnownSession = renewed
                recoveryAttemptedForCurrentExpiry = false
                _authState.value = AuthState.SignedIn(renewed)
                true
            } else {
                lastKnownSession = null
                _authState.value = AuthState.SignedOut
                false
            }
        }
    }
}
