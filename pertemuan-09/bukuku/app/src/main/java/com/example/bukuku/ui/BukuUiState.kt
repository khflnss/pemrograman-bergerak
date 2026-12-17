package com.example.bukuku.ui

import com.example.bukuku.data.local.BukuEntity
import com.example.bukuku.domain.model.AuthorDetail
import com.example.bukuku.domain.model.AuthorSummary

/** State umum untuk data remote: Loading, Success, Empty, Error. */
sealed interface RemoteUiState<out T> {
    object Loading : RemoteUiState<Nothing>
    data class Success<T>(val data: T) : RemoteUiState<T>
    object Empty : RemoteUiState<Nothing>
    data class Error(val message: String) : RemoteUiState<Nothing>
}

/** Urutan daftar penulis. */
enum class AuthorSort(val label: String) {
    NAME("Nama A–Z"),
    MATCHES("Karya cocok terbanyak")
}

/**
 * State UI utama. Teks pencarian TIDAK ada di sini (lihat BukuViewModel.searchQuery)
 * agar TextField tidak ikut tertunda oleh pipeline combine.
 */
data class BukuUiState(
    // Remote (dibaca dari cache Room, di-refresh dari API)
    val authorsState: RemoteUiState<List<AuthorSummary>> = RemoteUiState.Loading,
    val isRefreshing: Boolean = false,
    val refreshError: String? = null,
    val sort: AuthorSort = AuthorSort.NAME,
    val selectedAuthor: AuthorDetail? = null,
    val isInvalidEndpointMode: Boolean = false,

    // Lokal (Room buku + DataStore)
    val daftarBuku: List<BukuEntity> = emptyList(),
    val isCompactView: Boolean = false,
    val judulInput: String = "",
    val penulisInput: String = "",
    val kategoriInput: String = "",
    val bukuYangDiedit: BukuEntity? = null,
    val errorMessage: String? = null,
    val isSaveSuccess: Boolean = false
)

/** Event dari UI ke ViewModel (event naik, state turun). */
sealed interface BukuUiEvent {
    // Remote / reactive
    data object OnRefresh : BukuUiEvent
    data class OnQueryChanged(val query: String) : BukuUiEvent
    data class OnSortChanged(val sort: AuthorSort) : BukuUiEvent
    data class OnSelectAuthor(val userId: Int) : BukuUiEvent
    data class OnToggleInvalidEndpointMode(val isInvalid: Boolean) : BukuUiEvent

    // Lokal
    data class OnJudulChanged(val judul: String) : BukuUiEvent
    data class OnPenulisChanged(val penulis: String) : BukuUiEvent
    data class OnKategoriChanged(val kategori: String) : BukuUiEvent
    data class OnSaveBuku(val bukuId: Long?) : BukuUiEvent
    data class OnDeleteBuku(val buku: BukuEntity) : BukuUiEvent
    data class OnToggleStatusBaca(val buku: BukuEntity) : BukuUiEvent
    data class OnToggleCompactView(val isCompact: Boolean) : BukuUiEvent
    data class OnSelectBukuForEdit(val buku: BukuEntity?) : BukuUiEvent
    data object OnClearError : BukuUiEvent
    data object OnResetForm : BukuUiEvent
    data object OnClearSaveSuccess : BukuUiEvent
}
