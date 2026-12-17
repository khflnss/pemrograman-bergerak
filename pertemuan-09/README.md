# Tugas Pertemuan 09 — Reactive Data Pipeline (BukuKu)

## Identitas
* **Nama:** Auliya Nissa Amanda Putri
* **NIM:** 0102524009
* **Program Studi:** Informatika — Fakultas Sains dan Teknologi (FST), Universitas Al Azhar Indonesia
* **Mata Kuliah:** Pemrograman Bergerak

## Tautan Repository
* **Folder Pertemuan 09 (Branch Utama):** `https://github.com/khflnss/pemrograman-bergerak/tree/main/pertemuan-09` *(ganti `main` jika branch utama berbeda)*
* **Riwayat Commit Pertemuan 09:** `https://github.com/khflnss/pemrograman-bergerak/commits/main/pertemuan-09`
* **Snapshot Commit Terakhir yang Dikirim:** `https://github.com/khflnss/pemrograman-bergerak/tree/9cdafd218606f89b754b6a7e94224be0063b5715/pertemuan-09`

## Ringkasan Implementasi
Pada Pertemuan 09, alur data pada aplikasi **BukuKu** diperbarui menjadi *reactive data pipeline* untuk menangani pencarian cepat (`rapid search`), kondisi kosong (`empty state`), status koneksi offline, pemulihan data lewat tombol *retry*, serta perubahan orientasi layar (*portrait* dan *landscape*) tanpa kehilangan state aktif.

## Bukti Pengujian (6 Skenario)
Seluruh screenshot bukti uji disimpan di folder `bukti-uji/`:

| No | Skenario | File Bukti | Hasil / Catatan Pengujian |
| :--- | :--- | :--- | :--- |
| 1 | Normal | `bukti-uji/01-normal.png` | Daftar penulis tampil normal dengan koneksi aktif dan tanpa banner error |
| 2 | Rapid search | `bukti-uji/02-rapid-search.png` | Pencarian `"kur"` dengan keyboard terbuka menyaring hasil secara reaktif ke *Kurtis Weissnat* |
| 3 | Offline | `bukti-uji/03-offline.png` | Saat mode pesawat aktif, banner merah offline muncul dan data cache/lama tetap tampil |
| 4 | Rotasi | `bukti-uji/04-rotasi-portrait.png`<br>`bukti-uji/04-rotasi-landscape.png` | Query pencarian `"kur"` dan state layar tetap terjaga saat orientasi diubah antara *portrait* dan *landscape* |
| 5 | Empty | `bukti-uji/05-empty.png` | Query `"zzzz"` menampilkan pesan *"Tidak ada hasil untuk "zzzz"."* beserta tombol **Hapus pencarian** |
| 6 | Retry | `bukti-uji/06-retry.png` | Setelah koneksi aktif kembali dan **Coba Lagi** ditekan, banner hilang dan daftar hasil tampil normal |

## Perubahan yang Saya Lakukan Sendiri
* Menjalankan build dan instalasi aplikasi ke perangkat Android fisik serta menyelesaikan kendala instalasi/pengujian di perangkat.
* Menguji seluruh 6 skenario utama (`normal`, `rapid search`, `offline`, `rotasi`, `empty`, dan `retry`) secara langsung di HP.
* Mengambil screenshot hasil uji, memindahkannya ke laptop via `adb` / folder lokal, mengonversinya ke format `.png` sesuai penamaan di `bukti-uji/`, lalu melakukan commit dan push ke repository GitHub.
* *(Tambahkan poin lain jika ada penyesuaian kode atau konfigurasi lain yang kamu kerjakan sendiri.)*

## Deklarasi Penggunaan AI
Dalam penyusunan dokumentasi, penyempurnaan struktur laporan, dan pengecekan langkah teknis/pengujian pada tugas ini, digunakan bantuan alat AI generatif sebagai pendamping belajar dan perapian dokumen, sementara pengujian aplikasi, verifikasi tampilan, dan penyesuaian akhir dilakukan sendiri.
