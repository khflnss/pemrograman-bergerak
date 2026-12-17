package com.example.bukuku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bukuku.data.auth.AuthRepository
import com.example.bukuku.data.auth.AuthState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState

    fun signIn(emailInput: String) {
        viewModelScope.launch {
            authRepository.signIn(emailInput = emailInput.trim())
        }
    }

    fun simulateCancel() {
        viewModelScope.launch {
            authRepository.signIn(emailInput = "", simulateCancel = true)
        }
    }

    fun simulateError() {
        viewModelScope.launch {
            authRepository.signIn(emailInput = "", simulateError = true)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    fun simulateUnauthorized401() {
        viewModelScope.launch {
            authRepository.simulateUnauthorized401()
        }
    }

    fun recoverSession() {
        viewModelScope.launch {
            authRepository.recoverFromExpiredSession()
        }
    }
}
