package com.example.bukuku.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bukuku.domain.model.AuthorSummary
import com.example.bukuku.ui.AuthorSort
import com.example.bukuku.ui.BukuUiEvent
import com.example.bukuku.ui.BukuUiState
import com.example.bukuku.ui.RemoteUiState

/**
 * Layar daftar penulis (summary): search reaktif tanpa tombol submit, sort, refresh, dan
 * state Loading / Success / Empty / Error / Retry. UI tidak menyentuh Retrofit/DAO sama sekali.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarBukuScreen(
    uiState: BukuUiState,
    searchQuery: String,
    onEvent: (BukuUiEvent) -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BukuKu - Penulis & Karya") },
                actions = {
                    IconButton(onClick = { onEvent(BukuUiEvent.OnRefresh) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search: berubah setiap ketikan, tanpa tombol Submit (di-debounce di ViewModel)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { onEvent(BukuUiEvent.OnQueryChanged(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                singleLine = true,
                label = { Text("Cari penulis, email, atau judul karya") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onEvent(BukuUiEvent.OnQueryChanged("")) }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                }
            )

            // Filter kedua: urutan hasil (digabung lewat combine di ViewModel)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuthorSort.entries.forEach { sort ->
                    FilterChip(
                        selected = uiState.sort == sort,
                        onClick = { onEvent(BukuUiEvent.OnSortChanged(sort)) },
                        label = { Text(sort.label) }
                    )
                }
            }

            // Pengaturan uji & tampilan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Endpoint salah",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (uiState.isInvalidEndpointMode) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Switch(
                    checked = uiState.isInvalidEndpointMode,
                    onCheckedChange = { onEvent(BukuUiEvent.OnToggleInvalidEndpointMode(it)) }
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "Ringkas", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.width(6.dp))
                Switch(
                    checked = uiState.isCompactView,
                    onCheckedChange = { onEvent(BukuUiEvent.OnToggleCompactView(it)) }
                )
            }

            val state = uiState.authorsState

            // Refreshing: data lama tetap tampil, hanya ada indikator di atas
            if (uiState.isRefreshing && state is RemoteUiState.Success) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Offline/gagal refresh TAPI cache masih ada -> data tetap ditampilkan + banner
            if (uiState.refreshError != null && state is RemoteUiState.Success) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.refreshError,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { onEvent(BukuUiEvent.OnRefresh) }) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (state) {
                    is RemoteUiState.Loading -> CenteredColumn {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Memuat data penulis dan karya...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    is RemoteUiState.Empty -> CenteredColumn {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        if (searchQuery.isNotBlank()) {
                            Text(
                                text = "Tidak ada hasil untuk \"$searchQuery\".",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { onEvent(BukuUiEvent.OnQueryChanged("")) }) {
                                Text("Hapus pencarian")
                            }
                        } else {
                            Text(
                                text = "Belum ada data penulis.",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { onEvent(BukuUiEvent.OnRefresh) }) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Muat Ulang")
                            }
                        }
                    }

                    is RemoteUiState.Error -> CenteredColumn {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Error",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { onEvent(BukuUiEvent.OnRefresh) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Coba Lagi (Retry)")
                        }
                    }

                    is RemoteUiState.Success -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Text(
                                    text = "Penulis (${state.data.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            items(state.data, key = { it.author.id }) { summary ->
                                AuthorItemCard(
                                    summary = summary,
                                    isCompact = uiState.isCompactView,
                                    showMatches = searchQuery.isNotBlank(),
                                    onClick = {
                                        onEvent(BukuUiEvent.OnSelectAuthor(summary.author.id))
                                        onNavigateToDetail(summary.author.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CenteredColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        content()
    }
}

@Composable
fun AuthorItemCard(
    summary: AuthorSummary,
    isCompact: Boolean,
    showMatches: Boolean,
    onClick: () -> Unit
) {
    val author = summary.author
    val countText = if (showMatches) {
        "${summary.matchedPosts} karya cocok dari ${summary.totalPosts}"
    } else {
        "${summary.totalPosts} karya"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCompact) 2.dp else 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        if (isCompact) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = author.name, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "@${author.username} • $countText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = author.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = countText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = "${author.email} (@${author.username})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (author.company.isNotBlank()) {
                    Text(
                        text = author.company,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}
