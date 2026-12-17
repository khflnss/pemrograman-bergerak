package com.example.bukuku.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bukuku.data.auth.AuthState
import com.example.bukuku.ui.auth.AuthScreen
import com.example.bukuku.ui.auth.AuthViewModel

sealed interface PendingProtectedAction {
    data object RefreshData : PendingProtectedAction
    data class OpenDetail(val itemId: String) : PendingProtectedAction
}

@Composable
fun AppRoot(
    authViewModel: AuthViewModel,
    mainContent: @Composable (
        authState: AuthState,
        onRequireAuthForRefresh: () -> Unit,
        onRequireAuthForDetail: (String) -> Unit,
        onSimulate401: () -> Unit,
        onSignOut: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()
    var allowPublicPreview by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<PendingProtectedAction?>(null) }

    val isSignedIn = authState is AuthState.SignedIn

    when {
        isSignedIn -> {
            AuthGraph(isSignedIn = true)
            MainGraph(
                authState = authState,
                pendingAction = pendingAction,
                onConsumePendingAction = { pendingAction = null },
                onRequireAuthForRefresh = {
                    pendingAction = PendingProtectedAction.RefreshData
                    allowPublicPreview = false
                },
                onRequireAuthForDetail = { itemId ->
                    pendingAction = PendingProtectedAction.OpenDetail(itemId)
                    allowPublicPreview = false
                },
                onSimulate401 = { authViewModel.simulateUnauthorized401() },
                onSignOut = {
                    pendingAction = null
                    allowPublicPreview = false
                    authViewModel.signOut()
                },
                content = mainContent,
                modifier = modifier
            )
        }

        allowPublicPreview -> {
            MainGraph(
                authState = authState,
                pendingAction = null,
                onConsumePendingAction = {},
                onRequireAuthForRefresh = {
                    pendingAction = PendingProtectedAction.RefreshData
                    allowPublicPreview = false
                },
                onRequireAuthForDetail = { itemId ->
                    pendingAction = PendingProtectedAction.OpenDetail(itemId)
                    allowPublicPreview = false
                },
                onSimulate401 = { authViewModel.simulateUnauthorized401() },
                onSignOut = {
                    pendingAction = null
                    allowPublicPreview = false
                    authViewModel.signOut()
                },
                content = mainContent,
                modifier = modifier
            )
        }

        else -> {
            AuthGraph(isSignedIn = false)
            AuthScreen(
                authState = authState,
                onSignIn = { input -> authViewModel.signIn(input) },
                onSimulateCancel = { authViewModel.simulateCancel() },
                onSimulateError = { authViewModel.simulateError() },
                onRecoverSession = { authViewModel.recoverSession() },
                onBrowsePublicPreview = { allowPublicPreview = true },
                modifier = modifier
            )
        }
    }
}
