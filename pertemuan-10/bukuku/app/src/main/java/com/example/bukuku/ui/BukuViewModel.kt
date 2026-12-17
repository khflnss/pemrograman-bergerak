package com.example.bukuku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bukuku.data.local.BukuEntity
import com.example.bukuku.data.repository.BukuRepository
import com.example.bukuku.data.repository.DataError
import com.example.bukuku.data.repository.RefreshResult
import com.example.bukuku.domain.model.Author
import com.example.bukuku.domain.model.AuthorDetail
import com.example.bukuku.domain.model.AuthorSummary
import com.example.bukuku.domain.model.Post
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel: mengubah stream repository menjadi satu StateFlow read-only untuk UI.
 *
 * Pipeline utama (layar daftar):
 *   query(raw) -> debounce -> map(trim/lowercase) -> distinctUntilChanged
 *   combine(authors, posts, query, sort, refresh) -> flowOn(Default) -> state
 *
 * Pipeline detail:
 *   selectedId -> flatMapLatest { combine(authors, posts) }
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class BukuViewModel(
    private val repository: BukuRepository
) : ViewModel() {

    // ---------- Input reaktif (remote) ----------
    private val _query = MutableStateFlow("")

    /** Teks pencarian mentah. Dipisah dari uiState supaya mengetik tidak tersendat. */
    val searchQuery: StateFlow<String> = _query.asStateFlow()

    private val _sort = MutableStateFlow(AuthorSort.NAME)
    private val _selectedAuthorId = MutableStateFlow<Int?>(null)
    private val _isInvalidEndpointMode = MutableStateFlow(false)
    private val _refresh = MutableStateFlow(RefreshState(isRefreshing = true))
    private var refreshJob: Job? = null

    // ---------- State form lokal ----------
    private val _judulInput = MutableStateFlow("")
    private val _penulisInput = MutableStateFlow("")
    private val _kategoriInput = MutableStateFlow("")
    private val _bukuYangDiedit = MutableStateFlow<BukuEntity?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _isSaveSuccess = MutableStateFlow(false)

    private val _formState = combine(
        combine(_judulInput, _penulisInput, _kategoriInput) { j, p, k -> Triple(j, p, k) },
        combine(_bukuYangDiedit, _errorMessage, _isSaveSuccess) { edit, err, save -> Triple(edit, err, save) }
    ) { (j, p, k), (edit, err, save) ->
        FormFields(j, p, k, edit, err, save)
    }

    // ---------- Pipeline pencarian ----------
    private val debouncedQuery: Flow<String> = _query
        .debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MS } // kosong -> langsung, mengetik -> tunggu
        .map { it.trim().lowercase() }
        .distinctUntilChanged()

    /** combine DUA stream (authors + posts) + query + sort + status refresh. */
    private val authorsState: Flow<RemoteUiState<List<AuthorSummary>>> = combine(
        repository.observeAuthors(),
        repository.observePosts(),
        debouncedQuery,
        _sort,
        _refresh
    ) { authors, posts, query, sort, refresh ->
        buildAuthorsState(authors, posts, query, sort, refresh)
    }.flowOn(Dispatchers.Default)

    /** Detail: gabungan dua stream untuk penulis terpilih; flatMapLatest membatalkan pilihan lama. */
    private val authorDetail: Flow<AuthorDetail?> = _selectedAuthorId.flatMapLatest { id ->
        if (id == null) {
            flowOf<AuthorDetail?>(null)
        } else {
            combine(repository.observeAuthors(), repository.observePosts()) { authors, posts ->
                authors.firstOrNull { it.id == id }?.let { author ->
                    AuthorDetail(author, posts.filter { it.userId == id })
                }
            }
        }
    }

    // ---------- StateFlow tunggal ke UI ----------
    private val remoteSlice = combine(authorsState, authorDetail, _refresh) { authors, detail, refresh ->
        RemoteSlice(authors, detail, refresh)
    }
    private val settingsSlice = combine(_sort, _isInvalidEndpointMode, repository.isCompactView) { sort, invalid, compact ->
        SettingsSlice(sort, invalid, compact)
    }
    private val localSlice = combine(repository.allBuku, _formState) { buku, form ->
        LocalSlice(buku, form)
    }

    val uiState: StateFlow<BukuUiState> = combine(remoteSlice, settingsSlice, localSlice) { remote, settings, local ->
        BukuUiState(
            authorsState = remote.authors,
            isRefreshing = remote.refresh.isRefreshing,
            refreshError = remote.refresh.error,
            sort = settings.sort,
            selectedAuthor = remote.detail,
            isInvalidEndpointMode = settings.invalid,
            daftarBuku = local.buku,
            isCompactView = settings.compact,
            judulInput = local.form.judul,
            penulisInput = local.form.penulis,
            kategoriInput = local.form.kategori,
            bukuYangDiedit = local.form.bukuEdit,
            errorMessage = local.form.error,
            isSaveSuccess = local.form.saveSuccess
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000), // bertahan saat rotasi (< 5 detik)
        initialValue = BukuUiState()
    )

    init {
        refresh() // satu kali saat ViewModel dibuat; rotasi TIDAK membuat ViewModel baru
    }

    fun onEvent(event: BukuUiEvent) {
        when (event) {
            // Remote / reactive
            is BukuUiEvent.OnRefresh -> refresh()
            is BukuUiEvent.OnQueryChanged -> _query.value = event.query
            is BukuUiEvent.OnSortChanged -> _sort.value = event.sort
            is BukuUiEvent.OnSelectAuthor -> _selectedAuthorId.value = event.userId
            is BukuUiEvent.OnToggleInvalidEndpointMode -> {
                _isInvalidEndpointMode.value = event.isInvalid
                refresh()
            }

            // Lokal
            is BukuUiEvent.OnJudulChanged -> {
                _judulInput.value = event.judul
                if (_errorMessage.value != null) _errorMessage.value = null
            }
            is BukuUiEvent.OnPenulisChanged -> _penulisInput.value = event.penulis
            is BukuUiEvent.OnKategoriChanged -> _kategoriInput.value = event.kategori
            is BukuUiEvent.OnToggleCompactView -> setCompactView(event.isCompact)
            is BukuUiEvent.OnSelectBukuForEdit -> prepareEditBuku(event.buku)
            is BukuUiEvent.OnClearError -> _errorMessage.value = null
            is BukuUiEvent.OnResetForm -> resetForm()
            is BukuUiEvent.OnClearSaveSuccess -> _isSaveSuccess.value = false
            is BukuUiEvent.OnSaveBuku -> saveOrUpdateBuku(event.bukuId)
            is BukuUiEvent.OnDeleteBuku -> deleteBuku(event.buku)
            is BukuUiEvent.OnToggleStatusBaca -> toggleStatusBaca(event.buku)
        }
    }

    /**
     * One-shot refresh. Job lama dibatalkan dulu (ViewModel pemilik Job-nya),
     * sehingga respons lama tidak bisa menimpa respons baru.
     */
    private fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _refresh.update { RefreshState(isRefreshing = true, error = null) }
            when (val result = repository.refresh(_isInvalidEndpointMode.value)) {
                is RefreshResult.Success -> _refresh.value = RefreshState(isRefreshing = false)
                is RefreshResult.Failure -> _refresh.value =
                    RefreshState(isRefreshing = false, error = result.error.toMessage())
            }
        }
    }

    /** Fungsi murni (tanpa efek samping): mudah diuji & dijelaskan. */
    private fun buildAuthorsState(
        authors: List<Author>,
        posts: List<Post>,
        query: String,
        sort: AuthorSort,
        refresh: RefreshState
    ): RemoteUiState<List<AuthorSummary>> {
        if (authors.isEmpty()) {
            val error = refresh.error
            return when {
                refresh.isRefreshing -> RemoteUiState.Loading
                error != null -> RemoteUiState.Error(error)
                else -> RemoteUiState.Empty
            }
        }

        val postsByUser = posts.groupBy { it.userId }
        val summaries = authors.mapNotNull { author ->
            val authorPosts = postsByUser[author.id].orEmpty()
            if (query.isEmpty()) {
                AuthorSummary(author, authorPosts.size, authorPosts.size)
            } else {
                val matchedPosts = authorPosts.count { it.title.contains(query, ignoreCase = true) }
                val authorHit = author.name.contains(query, ignoreCase = true) ||
                        author.username.contains(query, ignoreCase = true) ||
                        author.email.contains(query, ignoreCase = true)
                if (authorHit || matchedPosts > 0) {
                    AuthorSummary(author, authorPosts.size, matchedPosts)
                } else null
            }
        }

        val sorted = when (sort) {
            AuthorSort.NAME -> summaries.sortedBy { it.author.name }
            AuthorSort.MATCHES -> summaries.sortedWith(
                compareByDescending<AuthorSummary> { it.matchedPosts }.thenBy { it.author.name }
            )
        }
        return if (sorted.isEmpty()) RemoteUiState.Empty else RemoteUiState.Success(sorted)
    }

    private fun DataError.toMessage(): String = when (this) {
        DataError.Network ->
            "🌐 Koneksi internet terputus (Offline). Periksa koneksi Anda lalu tekan Coba Lagi."
        is DataError.Server ->
            "⚠️ Gagal memuat data dari server (HTTP Error $code)."
        is DataError.Unknown ->
            "❌ Terjadi kesalahan: ${message ?: "Tidak dapat terhubung ke server."}"
    }

    // ---------- Logika lokal (tidak berubah dari P8) ----------
    private fun setCompactView(isCompact: Boolean) {
        viewModelScope.launch { repository.setCompactView(isCompact) }
    }

    private fun prepareEditBuku(buku: BukuEntity?) {
        _bukuYangDiedit.value = buku
        if (buku != null) {
            _judulInput.value = buku.judul
            _penulisInput.value = buku.penulis
            _kategoriInput.value = buku.kategori
        } else {
            resetForm()
        }
    }

    private fun resetForm() {
        _judulInput.value = ""
        _penulisInput.value = ""
        _kategoriInput.value = ""
        _bukuYangDiedit.value = null
        _errorMessage.value = null
        _isSaveSuccess.value = false
    }

    private fun saveOrUpdateBuku(bukuId: Long?) {
        val judul = _judulInput.value.trim()
        val penulis = _penulisInput.value.trim()
        val kategori = _kategoriInput.value.trim()

        if (judul.isBlank()) {
            _errorMessage.value = "⚠️ Judul tidak boleh kosong."
            return
        }

        viewModelScope.launch {
            if (bukuId == null || bukuId == 0L) {
                repository.insertBuku(
                    BukuEntity(
                        judul = judul,
                        penulis = if (penulis.isBlank()) "Tanpa Penulis" else penulis,
                        kategori = if (kategori.isBlank()) "Umum" else kategori,
                        sudahDibaca = false
                    )
                )
            } else {
                repository.updateBuku(
                    BukuEntity(
                        id = bukuId,
                        judul = judul,
                        penulis = if (penulis.isBlank()) "Tanpa Penulis" else penulis,
                        kategori = if (kategori.isBlank()) "Umum" else kategori,
                        sudahDibaca = _bukuYangDiedit.value?.sudahDibaca ?: false
                    )
                )
            }
            _isSaveSuccess.value = true
        }
    }

    private fun deleteBuku(buku: BukuEntity) {
        viewModelScope.launch { repository.deleteBuku(buku) }
    }

    private fun toggleStatusBaca(buku: BukuEntity) {
        viewModelScope.launch { repository.updateStatusBaca(buku.id, !buku.sudahDibaca) }
    }

    // ---------- Tipe pembantu ----------
    private data class RefreshState(val isRefreshing: Boolean = false, val error: String? = null)
    private data class RemoteSlice(
        val authors: RemoteUiState<List<AuthorSummary>>,
        val detail: AuthorDetail?,
        val refresh: RefreshState
    )
    private data class SettingsSlice(val sort: AuthorSort, val invalid: Boolean, val compact: Boolean)
    private data class LocalSlice(val buku: List<BukuEntity>, val form: FormFields)
    private data class FormFields(
        val judul: String,
        val penulis: String,
        val kategori: String,
        val bukuEdit: BukuEntity?,
        val error: String?,
        val saveSuccess: Boolean
    )

    companion object {
        /** Ubah angka ini saat live modification (misal 400 -> 800). */
        private const val SEARCH_DEBOUNCE_MS = 400L

        fun provideFactory(repository: BukuRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(BukuViewModel::class.java)) {
                        return BukuViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}
