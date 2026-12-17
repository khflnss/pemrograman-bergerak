# Tugas Pertemuan 10 — Secure Session Challenge (BukuKu)

## Identitas & Tautan Repository
* **Nama:** Auliya Nissa Amanda Putri
* **NIM:** `0102524009` (Digit terakhir: **9**)
* **Mata Kuliah:** Pemrograman Bergerak
* **Project:** BukuKu (kelanjutan dari Pertemuan 9)
* **Tautan Folder Pertemuan 10:** `https://github.com/khflnss/pemrograman-bergerak/tree/53b88e3afda355ad96137cb23564e2decf7e2066/pertemuan-10`

---

## Provider yang Dipilih
* **Opsi A — FakeAuthProvider / Mock Session:** Menggunakan provider simulasi untuk memfokuskan implementasi pada arsitektur `AuthState`, `AuthRepository`, `AuthViewModel`, *navigation guard*, penanganan *expired/401*, dan *logout* (dengan bobot nilai inti yang setara dengan Opsi B).

---

## Arsitektur & Variasi Kasus (Digit Terakhir NIM: 9)
* **Variasi Kasus Digit 9 (*Remote Data Dashboard*):** *Preview* daftar buku tetap dapat diakses saat `SignedOut`, sedangkan aksi **Refresh** dan akses **Detail** dilindungi *auth gate*.
* **State & Session (`data/auth/Session.kt`):** Mendefinisikan `UserSession` (status aktif & waktu *expiry*) serta `AuthState` (`Loading`, `SignedOut`, `SignedIn`, `Error`).
* **Repository Boundary (`data/auth/AuthRepository.kt`, `DefaultAuthRepository.kt`):** Menyediakan `StateFlow<AuthState>` read-only serta menangani *sign-in*, *sign-out*, simulasi *401/expired*, satu kali percobaan *recovery* agar tidak terjadi *loop*, dan pembersihan sesi saat *logout*.
* **ViewModel & UI (`ui/auth/AuthViewModel.kt`, `AuthScreen.kt`):** Mengekspos `StateFlow<AuthState>` read-only ke UI dan menghubungkan interaksi pengguna ke lapisan repository.
* **Navigation & Auth Gate (`navigation/AppRoot.kt`, `AuthGraph.kt`, `MainGraph.kt`, `MainActivity.kt`):** Memisahkan alur `SignedOut` (`AuthGraph` / `AuthScreen`) dan `SignedIn` / *public preview* (`MainGraph`), serta menahan akses langsung ke rute terproteksi saat `SignedOut`.

---

## Cara Menjalankan
1. Buka proyek `pertemuan-10/bukuku` di **Android Studio** (atau gunakan terminal di dalam direktori `pertemuan-10/bukuku`).
2. Tunggu proses *Gradle Sync* selesai.
3. Jalankan aplikasi ke emulator atau perangkat Android melalui tombol **Run (`▶`)** atau perintah:
   ```bash
   ./gradlew assembleDebug
