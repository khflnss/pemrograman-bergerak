# Tugas Pertemuan 09 — Reactive Data Pipeline Challenge (BukuKu)

## Identitas
* **Nama:** Auliya Nissa Amanda Putri
* **NIM:** 0102524009
* **Mata Kuliah:** Pemrograman Bergerak IF24H
* **Tema (Digit Terakhir NIM = 9):** Dua resource (`combine` stream untuk ringkasan/detail penulis & karya)

## Tautan Repository
* **Folder Pertemuan 09:** `https://github.com/khflnss/pemrograman-bergerak/tree/9cdafd218606f89b754b6a7e94224be0063b5715/pertemuan-09`

## Ringkasan Arsitektur & Alur Reaktif
Project ini merupakan kelanjutan dari aplikasi **BukuKu** pada Pertemuan 8 yang direfactor menjadi *reactive data pipeline* dengan batas lapisan yang jelas:
`Compose UI → ViewModel → Repository → Remote/Local Data Source`
* **Alur Event & State:** Event pengguna naik dari Composable ke `ViewModel`, sedangkan state turun ke UI. Composable tidak memanggil Retrofit/DAO secara langsung dan mengoleksi state menggunakan `collectAsStateWithLifecycle()`.
* **Repository (`suspend function` & `Flow`):** Menggunakan `suspend function` untuk operasi one-shot (seperti refresh data) dan `Flow` dengan operator reaktif (termasuk `combine` dan/atau `debounce`) untuk menyalurkan stream data.
* **ViewModel (`viewModelScope` & `StateFlow`):** Menjalankan proses asinkron di dalam `viewModelScope` dan mengekspos `StateFlow` read-only ke UI, menangani status `Loading/Refreshing`, `Success`, `Empty`, `Error`, dan `Retry`, serta tidak menelan `CancellationException`.

## Bukti Pengujian (6 Skenario Wajib)

### 1. Normal
<img src="bukti-uji/01-normal.png" alt="01-normal" width="260" />

*Aplikasi terbuka normal dan menampilkan daftar penulis.*

### 2. Rapid Search
<img src="bukti-uji/02-rapid-search.png" alt="02-rapid-search" width="260" />

*Pencarian cepat (`"kur"`) diproses pipeline reaktif dengan keyboard terbuka dan menyaring hasil ke Kurtis Weissnat.*

### 3. Offline
<img src="bukti-uji/03-offline.png" alt="03-offline" width="260" />

*Saat mode pesawat aktif, aplikasi tidak crash, banner merah offline muncul, dan data yang ada tetap tampil.*

### 4. Rotation
<table>
  <tr>
    <td align="center">
      <strong>Portrait</strong><br/>
      <img src="bukti-uji/04-rotasi-portrait.png" alt="04-rotasi-portrait" width="240" />
    </td>
    <td align="center">
      <strong>Landscape</strong><br/>
      <img src="bukti-uji/04-rotasi-landscape.png" alt="04-rotasi-landscape" width="380" />
    </td>
  </tr>
</table>

*Perpindahan orientasi layar portrait ↔ landscape menjaga query `"kur"` dan state tetap konsisten.*

### 5. Empty
<img src="bukti-uji/05-empty.png" alt="05-empty" width="260" />

*Query `"zzzz"` tanpa hasil menampilkan pesan kosong beserta tombol **Hapus pencarian**.*

### 6. Retry
<img src="bukti-uji/06-retry.png" alt="06-retry" width="260" />

*Setelah koneksi aktif kembali dan aksi retry/refresh dijalankan, banner merah hilang dan daftar hasil tampil normal.*
