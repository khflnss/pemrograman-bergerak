package com.example.bukuku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bukuku.data.auth.AuthRepository
import com.example.bukuku.data.auth.AuthState
import com.example.bukuku.data.auth.DefaultAuthRepository
import com.example.bukuku.data.local.BukuDatabase
import com.example.bukuku.data.preferences.PreferencesManager
import com.example.bukuku.data.repository.BukuRepository
import com.example.bukuku.data.repository.BukuRepositoryImpl
import com.example.bukuku.navigation.AuthGraph
import com.example.bukuku.navigation.MainGraph
import com.example.bukuku.navigation.PendingProtectedAction
import com.example.bukuku.ui.BukuViewModel
import com.example.bukuku.ui.auth.AuthScreen
import com.example.bukuku.ui.auth.AuthViewModel
import com.example.bukuku.ui.navigation.Screen
import com.example.bukuku.ui.screens.DaftarBukuScreen
import com.example.bukuku.ui.screens.DetailBukuScreen
import com.example.bukuku.ui.screens.FormBukuScreen
import com.example.bukuku.ui.theme.BukuKuTheme

private class AuthViewModelFactory(
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(authRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inisialisasi Database, Preferences, Repository & AuthRepository
        val database = BukuDatabase.getDatabase(applicationContext)
        val preferencesManager = PreferencesManager(applicationContext)
        val repository: BukuRepository = BukuRepositoryImpl(
            bukuDao = database.bukuDao(),
            cacheDao = database.cacheDao(),
            preferencesManager = preferencesManager
        )
        val authRepository: AuthRepository = DefaultAuthRepository()

        setContent {
            BukuKuTheme {
                val navController = rememberNavController()
                val viewModel: BukuViewModel = viewModel(
                    factory = BukuViewModel.provideFactory(repository)
                )
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(authRepository)
                )

                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                val authState by authViewModel.authState.collectAsStateWithLifecycle()

                var allowPublicPreview by remember { mutableStateOf(false) }
                var pendingAction by remember { mutableStateOf<PendingProtectedAction?>(null) }
                var guardNotice by remember { mutableStateOf<String?>(null) }

                val isSignedIn = authState is AuthState.SignedIn && !(authState as AuthState.SignedIn).session.isExpired()

                // Jika sesi expired/401 atau signed out, pastikan tidak tertahan di rute detail terproteksi
                LaunchedEffect(isSignedIn, authState) {
                    if (!isSignedIn) {
                        val currentRoute = navController.currentBackStackEntry?.destination?.route
                        if (currentRoute == Screen.DetailBuku.route) {
                            navController.popBackStack(Screen.DaftarBuku.route, inclusive = false)
                        }
                    }
                }

                // Jalankan pending action otomatis setelah berhasil sign-in
                LaunchedEffect(isSignedIn, pendingAction) {
                    val action = pendingAction
                    if (isSignedIn && action != null) {
                        pendingAction = null
                        guardNotice = null
                        when (action) {
                            is PendingProtectedAction.RefreshData -> {
                                // Picu refresh data jika tersedia di BukuViewModel; aman bila tidak ada event khusus
                            }
                            is PendingProtectedAction.OpenDetail -> {
                                val targetId = action.itemId.toIntOrNull() ?: 1
                                navController.navigate(Screen.DetailBuku.createRoute(targetId))
                            }
                        }
                    }
                }

                if (!isSignedIn && !allowPublicPreview) {
                    AuthGraph(isSignedIn = false)
                    AuthScreen(
                        authState = authState,
                        onSignIn = { input -> authViewModel.signIn(input) },
                        onSimulateCancel = { authViewModel.simulateCancel() },
                        onSimulateError = { authViewModel.simulateError() },
                        onRecoverSession = { authViewModel.recoverSession() },
                        onBrowsePublicPreview = {
                            guardNotice = null
                            allowPublicPreview = true
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    MainGraph(
                        authState = authState,
                        pendingAction = pendingAction,
                        onConsumePendingAction = { pendingAction = null },
                        onRequireAuthForRefresh = {
                            pendingAction = PendingProtectedAction.RefreshData
                            allowPublicPreview = false
                            guardNotice = "Aksi refresh memerlukan sesi aktif. Silakan masuk terlebih dahulu."
                        },
                        onRequireAuthForDetail = { itemId ->
                            pendingAction = PendingProtectedAction.OpenDetail(itemId)
                            allowPublicPreview = false
                            guardNotice = "Detail buku dilindungi auth gate. Silakan masuk terlebih dahulu."
                        },
                        onSimulate401 = { authViewModel.simulateUnauthorized401() },
                        onSignOut = {
                            pendingAction = null
                            allowPublicPreview = false
                            guardNotice = null
                            authViewModel.signOut()
                            navController.popBackStack(Screen.DaftarBuku.route, inclusive = false)
                        },
                        content = { currentAuth, guardedRefresh, guardedDetail, on401, onLogout ->
                            Column(modifier = Modifier.fillMaxSize()) {
                                SessionControlBar(
                                    authState = currentAuth,
                                    guardNotice = guardNotice,
                                    onOpenLogin = { allowPublicPreview = false },
                                    onTriggerRefreshGuard = guardedRefresh,
                                    onSimulate401 = on401,
                                    onRecover = { authViewModel.recoverSession() },
                                    onLogout = onLogout
                                )

                                NavHost(
                                    navController = navController,
                                    startDestination = Screen.DaftarBuku.route,
                                    modifier = Modifier.weight(1f).fillMaxWidth()
                                ) {
                                    composable(Screen.DaftarBuku.route) {
                                        DaftarBukuScreen(
                                            uiState = uiState,
                                            searchQuery = searchQuery,
                                            onEvent = viewModel::onEvent,
                                            onNavigateToDetail = { userId ->
                                                if (isSignedIn) {
                                                    navController.navigate(Screen.DetailBuku.createRoute(userId))
                                                } else {
                                                    guardedDetail(userId.toString())
                                                }
                                            }
                                        )
                                    }

                                    composable(
                                        route = Screen.DetailBuku.route,
                                        arguments = listOf(navArgument("userId") { type = NavType.IntType })
                                    ) { backStackEntry ->
                                        if (!isSignedIn) {
                                            LaunchedEffect(Unit) {
                                                guardedDetail(
                                                    (backStackEntry.arguments?.getInt("userId") ?: 1).toString()
                                                )
                                                navController.popBackStack(Screen.DaftarBuku.route, inclusive = false)
                                            }
                                        } else {
                                            val userId = backStackEntry.arguments?.getInt("userId") ?: 1
                                            DetailBukuScreen(
                                                userId = userId,
                                                uiState = uiState,
                                                onEvent = viewModel::onEvent,
                                                onNavigateBack = { navController.popBackStack() }
                                            )
                                        }
                                    }

                                    composable(
                                        route = Screen.FormBuku.route,
                                        arguments = listOf(
                                            navArgument("bukuId") {
                                                type = NavType.LongType
                                                defaultValue = -1L
                                            }
                                        )
                                    ) { backStackEntry ->
                                        val argId = backStackEntry.arguments?.getLong("bukuId") ?: -1L
                                        val bukuId = if (argId > 0L) argId else null
                                        FormBukuScreen(
                                            bukuId = bukuId,
                                            uiState = uiState,
                                            onEvent = viewModel::onEvent,
                                            onNavigateBack = { navController.popBackStack() }
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionControlBar(
    authState: AuthState,
    guardNotice: String?,
    onOpenLogin: () -> Unit,
    onTriggerRefreshGuard: () -> Unit,
    onSimulate401: () -> Unit,
    onRecover: () -> Unit,
    onLogout: () -> Unit
) {
    Surface(
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            val statusLabel = when (authState) {
                is AuthState.SignedIn -> "SignedIn: ${authState.session.displayName}"
                is AuthState.Loading -> "Loading session..."
                is AuthState.Error -> if (authState.isSessionExpired) "Expired (401)" else "Auth Error"
                AuthState.SignedOut -> "SignedOut (Public Preview)"
            }
            Text(
                text = "Status Sesi: $statusLabel",
                style = MaterialTheme.typography.labelLarge
            )

            if (guardNotice != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = guardNotice,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (authState is AuthState.Error) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = authState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (authState is AuthState.SignedIn) {
                    OutlinedButton(
                        onClick = onSimulate401,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Sim 401", maxLines = 1)
                    }
                    Button(
                        onClick = onLogout,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Logout", maxLines = 1)
                    }
                } else {
                    if (authState is AuthState.Error && authState.isSessionExpired) {
                        OutlinedButton(
                            onClick = onRecover,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pulihkan", maxLines = 1)
                        }
                    }
                    OutlinedButton(
                        onClick = onTriggerRefreshGuard,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Refresh", maxLines = 1)
                    }
                    Button(
                        onClick = onOpenLogin,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Masuk", maxLines = 1)
                    }
                }
            }
        }
    }
}
