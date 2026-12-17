package com.example.bukuku.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.example.bukuku.data.auth.AuthState

/**
 * Merepresentasikan batas rute utama aplikasi (MainGraph).
 * Sesuai variasi digit NIM 9: preview daftar boleh diakses saat SignedOut,
 * namun aksi Refresh dan Detail dilindungi auth gate.
 */
@Composable
fun MainGraph(
    authState: AuthState,
    pendingAction: PendingProtectedAction?,
    onConsumePendingAction: () -> Unit,
    onRequireAuthForRefresh: () -> Unit,
    onRequireAuthForDetail: (String) -> Unit,
    onSimulate401: () -> Unit,
    onSignOut: () -> Unit,
    content: @Composable (
        authState: AuthState,
        onRequireAuthForRefresh: () -> Unit,
        onRequireAuthForDetail: (String) -> Unit,
        onSimulate401: () -> Unit,
        onSignOut: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(authState, pendingAction) {
        if (authState is AuthState.SignedIn && pendingAction != null) {
            onConsumePendingAction()
        }
    }

    val guardedRefresh: () -> Unit = {
        if (authState is AuthState.SignedIn && !authState.session.isExpired()) {
            // Diizinkan lanjut ke refresh data
        } else {
            onRequireAuthForRefresh()
        }
    }

    val guardedDetail: (String) -> Unit = { itemId ->
        if (authState is AuthState.SignedIn && !authState.session.isExpired()) {
            onRequireAuthForDetail(itemId)
        } else {
            onRequireAuthForDetail(itemId)
        }
    }

    // Jika SignedOut dan ada permintaan aksi terproteksi, alihkan ke auth gate
    if (authState !is AuthState.SignedIn && pendingAction != null) {
        onRequireAuthForRefresh()
        return
    }

    content(
        authState,
        guardedRefresh,
        guardedDetail,
        onSimulate401,
        onSignOut
    )
}
