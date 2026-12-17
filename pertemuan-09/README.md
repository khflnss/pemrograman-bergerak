# Tugas Pertemuan 09 — Reactive Data Pipeline Challenge (BukuKu)

## Identitas
* **Nama:** Auliya Nissa Amanda Putri
* **NIM:** 0102524009
* **Program Studi:** Informatika — Fakultas Sains dan Teknologi (FST), Universitas Al Azhar Indonesia
* **Mata Kuliah:** Pemrograman Bergerak
* **Dosen:** Dody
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
![01-normal](bukti-uji/01-normal.png)
*Aplikasi terbuka normal dan menampilkan daftar penulis.*

### 2. Rapid Search
![02-rapid-search](bukti-uji/02-rapid-search.png)
*Pencarian cepat (`"kur"`) diproses pipeline reaktif dengan keyboard terbuka dan menyaring hasil ke Kurtis Weissnat.*

### 3. Offline
![03-offline](bukti-uji/03-offline.png)
*Saat mode pesawat aktif, aplikasi tidak crash, banner merah offline muncul, dan data yang ada tetap tampil.*

### 4. Rotation
**Portrait:**
![04-rotasi-portrait](bukti-uji/04-rotasi-portrait.png)

**Landscape:**
![04-rotasi-landscape](bukti-uji/04-rotasi-landscape.png)

*Perubahan orientasi layar portrait ↔ landscape menjaga query `"kur"` dan state tetap konsisten.*

### 5. Empty
![05-empty](bukti-uji/05-empty.png)
*Query `"zzzz"` tanpa hasil menampilkan pesan kosong beserta tombol **Hapus pencarian**.*

### 6. Retry
![06-retry](bukti-uji/06-retry.png)
*Setelah koneksi aktif kembali dan aksi retry/refresh dijalankan, banner merah hilang dan daftar hasil tampil normal.*

## Deklarasi Penggunaan AI
* **Status:** Menggunakan AI
* **Tool:** AI generatif (Claude / Gemini)
* **Bagian yang dibantu:** Penyusunan dan perapian `README.md`, perancangan alur/pengecekan pengujian 6 skenario, serta penyesuaian struktur laporan sesuai panduan tugas.
* **Contoh prompt singkat:** *"Buatkan isi keseluruhan README terbaru untuk Pertemuan 9 sesuai panduan penugasan dan bukti uji."*
* **Perubahan yang saya lakukan sendiri:**
  * Menjalankan build dan instalasi aplikasi ke perangkat Android fisik serta menyelesaikan kendala instalasi/pengujian.
  * Menguji seluruh 6 skenario (`normal`, `rapid search`, `offline`, `rotation`, `empty`, dan `retry`) secara langsung di HP.
  * Mengambil screenshot hasil uji, memindahkannya ke `pertemuan-09/bukti-uji/`, menyesuaikan penamaan/format `.png`, serta melakukan commit dan push ke repository Git.
  * Memeriksa dan menyiapkan pemahaman terhadap kode agar siap dijelaskan maupun dimodifikasi saat sesi validasi.
```[cite: 1, 2, 3, 4, 5, 6, 7, 9]

Tinggal salin ke `pertemuan-09/README.md`, lalu lanjut ke pembuatan **laporan PDF (3–4 halaman)** dan **ZIP source code** untuk dikumpulkan di Moodle[cite: 9]. Mau sekalian disusun draf teks untuk laporan PDF-nya?
