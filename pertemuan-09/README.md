# Tugas Pertemuan 09 — Reactive Data Pipeline Challenge (BukuKu)

## Identitas
* **Nama:** Auliya Nissa Amanda Putri
* **NIM:** 0102524009
* **Mata Kuliah:** Pemrograman Bergerak
* **Tema (Digit Terakhir NIM = 9):** Dua resource (`combine` stream untuk ringkasan/detail penulis & karya)

## Tautan Repository
* **Folder Pertemuan 09:** `https://github.com/khflnss/pemrograman-bergerak/tree/9cdafd218606f89b754b6a7e94224be0063b5715/pertemuan-09`

## Ringkasan Arsitektur & Alur Reaktif
Project ini merupakan kelanjutan dari tugas Pertemuan 8 pada aplikasi **BukuKu** dengan alur berlapis:
`Compose UI → ViewModel → Repository → Remote/Local Data Source`
* **Event naik ke ViewModel, state turun ke UI:** Composable tidak memanggil Retrofit/DAO secara langsung dan mengoleksi state menggunakan `collectAsStateWithLifecycle()`.
* **Suspend & Flow di Repository:** Operasi one-shot (seperti refresh/sinkronisasi data) menggunakan `suspend function`, sedangkan stream data reaktif diekspos menggunakan `Flow` dan operator Flow (termasuk `combine` dan/atau `debounce`).
* **StateFlow & `viewModelScope` di ViewModel:** Mengelola state secara reaktif di dalam `viewModelScope` serta mengekspos `StateFlow` read-only ke UI dengan penanganan error tanpa menelan `CancellationException`.

## Bukti Pengujian (6 Skenario Wajib)
Seluruh screenshot tersimpan di `bukti-uji/`:

| No | Skenario | File Bukti | Hasil Pengujian |
| :--- | :--- | :--- | :--- |
| 1 | Normal | `bukti-uji/01-normal.png` | Aplikasi terbuka normal dan menampilkan daftar penulis |
| 2 | Rapid search | `bukti-uji/02-rapid-search.png` | Input pencarian cepat (`"kur"`) diproses pipeline reaktif dengan keyboard terbuka |
| 3 | Offline | `bukti-uji/03-offline.png` | Saat koneksi terputus (mode pesawat), aplikasi tidak crash, banner offline tampil, dan data tersimpan tetap terlihat |
| 4 | Rotation | `bukti-uji/04-rotasi-portrait.png`<br>`bukti-uji/04-rotasi-landscape.png` | Perpindahan orientasi *portrait* ↔ *landscape* menjaga query `"kur"` dan state tetap konsisten |
| 5 | Empty | `bukti-uji/05-empty.png` | Query `"zzzz"` tanpa hasil menampilkan state kosong beserta tombol **Hapus pencarian** |
| 6 | Retry | `bukti-uji/06-retry.png` | Setelah koneksi pulih dan aksi retry/refresh dijalankan, banner hilang dan daftar hasil tampil kembali |

## Deklarasi Penggunaan AI
* **Status:** Menggunakan AI
* **Tool:** AI generatif (Claude / Gemini)
* **Bagian yang dibantu:** Perapian struktur dokumentasi (`README.md` & kerangka laporan PDF), pengecekan alur pengujian 6 skenario, dan penyelarasan format tugas.
* **Contoh prompt singkat:** *"Buatkan README terbaru untuk Tugas Pertemuan 09 yang disesuaikan dengan panduan penugasan dan bukti uji 6 skenario."*
* **Perubahan yang saya lakukan sendiri:**
  * Menjalankan build dan instalasi project Pertemuan 8 yang dikembangkan ke perangkat Android serta menyelesaikan kendala instalasi/pengujian.
  * Menguji seluruh 6 skenario (`normal`, `rapid search`, `offline`, `rotation`, `empty`, dan `retry`) di perangkat, mengambil screenshot, memindahkannya ke `bukti-uji/`, dan melakukan commit serta push ke repository Git.
  * Memeriksa dan menyesuaikan implementasi kode/penjelasan agar siap dijelaskan dan dimodifikasi saat sesi validasi pemahaman.
```[cite: 1, 2, 3, 4, 5, 6, 7, 9]

Sekarang tinggal **laporan PDF (3–4 halaman)** dan **ZIP source code** untuk dikumpulkan di Moodle[cite: 9]. Kamu mau lanjut susun draf isi laporannya dulu atau ada bagian lain yang mau dikerjakan?
