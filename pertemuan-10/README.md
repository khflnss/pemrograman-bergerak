# Pertemuan 9 - Reactive Data Pipeline Challenge

**Mata kuliah:** Pemrograman Bergerak - Universitas Al Azhar Indonesia
**Dosen:** Dody
**Nama:** Auliya Nissa AP
**NIM:** 0102524009
**Tema (digit NIM 9):** Dua resource - *combine dua stream untuk summary/detail*
**Repository:** [URL REPOSITORY GIT - folder `pertemuan-09`]

Tugas ini adalah kelanjutan project **BukuKu** dari Pertemuan 8 (REST API JSONPlaceholder + Room + DataStore),
direfactor menjadi pipeline data asynchronous dan reactive.

## Ringkasan tema

Dua resource JSONPlaceholder dipakai sebagai dua stream data:

- `users`  -> penulis
- `posts`  -> karya milik penulis (`userId`)

Keduanya di-cache ke Room dan diamati sebagai dua `Flow`, lalu digabung dengan `combine`:

- **Summary (layar daftar):** penulis + jumlah karya (dan jumlah karya yang cocok dengan pencarian).
- **Detail (layar detail):** penulis + seluruh karyanya, tanpa request jaringan tambahan.

## Arsitektur

```
Compose UI  --event-->  BukuViewModel  -->  BukuRepository (interface)  -->  Remote: Retrofit (ApiService)
     ^                       |                        |                  -->  Local : Room (cache + buku) & DataStore
     |                       |                        |
     +------ state (StateFlow<BukuUiState>) ----------+
```

| Layer | File | Tanggung jawab |
|---|---|---|
| UI | `ui/screens/*`, `MainActivity.kt` | Menampilkan state, mengirim event. Tidak menyentuh Retrofit/DAO. |
| ViewModel | `ui/BukuViewModel.kt` | `viewModelScope`, pipeline Flow, mengekspos `StateFlow` read-only. |
| Repository | `data/repository/*` | Kontrak `suspend` + `Flow`, memetakan error ke `DataError`. |
| Data source | `data/remote/*`, `data/local/*`, `data/preferences/*` | Retrofit, Room, DataStore. |
| Domain | `domain/model/Models.kt` | `Author`, `Post`, `AuthorSummary`, `AuthorDetail`. |

## Checklist ketentuan wajib

| Ketentuan | Implementasi |
|---|---|
| Suspend function (one-shot) | `BukuRepository.refresh()` |
| Flow (stream) | `observeAuthors()`, `observePosts()` (dari Room) |
| `viewModelScope` | `BukuViewModel.refresh()` dan aksi lokal; tidak ada `GlobalScope` |
| StateFlow read-only | `val uiState: StateFlow<BukuUiState>`, `val searchQuery: StateFlow<String>` |
| >= 3 operator Flow | `debounce`, `map`, `distinctUntilChanged`, `combine`, `flatMapLatest`, `flowOn` |
| Search/filter reaktif tanpa Submit | Kolom pencarian + chip urutan, berubah otomatis |
| `collectAsStateWithLifecycle()` | `MainActivity.kt` |
| Loading / Refreshing / Success / Empty / Error / Retry | `RemoteUiState`, `isRefreshing`, banner error, tombol Coba Lagi |
| Cancellation tidak ditelan | `catch (e: CancellationException) { throw e }` di `BukuRepositoryImpl.refresh()` |
| Tanpa Retrofit/DAO di Composable | UI hanya memakai `BukuUiState` dan `BukuUiEvent` |

## Pipeline reaktif

```
searchQuery (raw) -> debounce(400 ms; kosong = langsung) -> map(trim, lowercase) -> distinctUntilChanged
combine(observeAuthors(), observePosts(), query, sort, refreshState) -> flowOn(Default) -> RemoteUiState
selectedAuthorId -> flatMapLatest { combine(observeAuthors(), observePosts()) } -> AuthorDetail
```

## Cara menjalankan

1. Buka folder `pertemuan-09/bukuku` di Android Studio (bukan root repo).
2. Pastikan dependency `lifecycle-runtime-compose` sudah ada (lihat `bukuku/CATATAN_GRADLE.txt`).
3. Sync Gradle, lalu jalankan di emulator/perangkat (butuh internet untuk refresh pertama).

## Skenario pengujian

| # | Skenario | Cara uji | Hasil yang diharapkan | Bukti |
|---|---|---|---|---|
| 1 | Normal | Buka aplikasi | 10 penulis tampil | `bukti-uji/01-normal.png` |
| 2 | Rapid search | Ketik cepat >= 5 karakter | Hasil berubah sekali setelah berhenti mengetik (debounce) | `bukti-uji/02-rapid-search.png` |
| 3 | Offline | Mode pesawat, tekan refresh | Tidak crash; banner offline; data cache tetap tampil | `bukti-uji/03-offline.png` |
| 4 | Rotasi | Portrait <-> landscape | Query dan hasil tetap | `bukti-uji/04-rotasi-*.png` |
| 5 | Empty | Query tanpa hasil | Pesan "Tidak ada hasil" + tombol hapus pencarian | `bukti-uji/05-empty.png` |
| 6 | Retry | Nyalakan internet, tekan Coba Lagi | Data berhasil dimuat | `bukti-uji/06-retry.png` |

> Status hasil uji: [ISI setelah menguji di emulator/perangkat: lulus / catatan bug]

## Riwayat commit (minimal 6)

1. `P9: refactor repository contract`
2. `P9: add flow data stream`
3. `P9: add viewmodel stateflow`
4. `P9: add reactive search pipeline`
5. `P9: handle refresh and error`
6. `P9: test offline rotation and cleanup`

> Ganti dengan riwayat commit yang sebenarnya dari `git log --oneline -- pertemuan-09`.

## Deklarasi penggunaan AI

**Menggunakan AI.**

- **Tool:** Claude (Anthropic)
- **Bagian yang dibantu:** audit arsitektur project Pertemuan 8 terhadap rubrik, perancangan pipeline Flow,
  penulisan draf kode refactor (repository, ViewModel, layar daftar/detail), serta draf README dan laporan.
- **Contoh prompt singkat:** "isi file pertemuan 8 sudah saya ss, kamu mau liat yang mana aja, agar bisa mengerjakan tugas pertemuan 9"
- **Perubahan yang saya lakukan sendiri:** [ISI JUJUR: apa yang Anda ubah/uji/pahami sendiri, misalnya menjalankan dan
  memperbaiki error build, menguji 6 skenario, mengganti teks penjelasan, mengubah nilai debounce, dsb.]

Saya telah membaca, memahami, dan siap menjelaskan serta memodifikasi seluruh kode yang dikumpulkan.