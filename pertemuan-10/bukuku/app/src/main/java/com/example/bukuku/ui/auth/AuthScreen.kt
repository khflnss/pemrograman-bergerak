package com.example.bukuku.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bukuku.data.auth.AuthState

@Composable
fun AuthScreen(
    authState: AuthState,
    onSignIn: (String) -> Unit,
    onSimulateCancel: () -> Unit,
    onSimulateError: () -> Unit,
    onRecoverSession: () -> Unit,
    onBrowsePublicPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("nissa.putri@bukuku.local") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "BukuKu — Masuk Sesi",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Preview daftar buku tetap terbuka; masuk diperlukan untuk detail & refresh.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Identifier / Email Simulasi") },
            singleLine = true,
            enabled = authState !is AuthState.Loading,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        when (authState) {
            is AuthState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.height(12.dp))
            }
            is AuthState.Error -> {
                Text(
                    text = authState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (authState.isSessionExpired) {
                    Button(
                        onClick = onRecoverSession,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Coba Pulihkan Sesi (1x)")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            else -> Unit
        }

        Button(
            onClick = { onSignIn(email) },
            enabled = authState !is AuthState.Loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Masuk")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onSimulateCancel,
                enabled = authState !is AuthState.Loading,
                modifier = Modifier.weight(1f)
            ) {
                Text("Simulasi Batal")
            }
            OutlinedButton(
                onClick = onSimulateError,
                enabled = authState !is AuthState.Loading,
                modifier = Modifier.weight(1f)
            ) {
                Text("Simulasi Error")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBrowsePublicPreview,
            enabled = authState !is AuthState.Loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lihat Preview Daftar Buku (Publik)")
        }
    }
}
