/*
 * Pemrograman Bergerak - Tugas Pertemuan 9
 * Reactive Data Pipeline Challenge (Coroutines, Flow, StateFlow, Repository, Compose)
 *
 * Nama  : Auliya Nissa AP
 * NIM   : 0102524009
 * Tema  : Digit NIM 9 -> Dua resource (combine dua stream untuk summary/detail)
 *
 * Source code tugas ini adalah project Android "BukuKu" (kelanjutan Pertemuan 8)
 * dan berada di folder: pertemuan-09/bukuku/
 *
 * File inti:
 *  - data/repository/BukuRepository.kt      -> kontrak: suspend refresh() + Flow observe*()
 *  - data/repository/BukuRepositoryImpl.kt  -> Retrofit (remote) + Room (cache)
 *  - ui/BukuViewModel.kt                    -> StateFlow, viewModelScope, debounce + combine
 *  - ui/screens/DaftarBukuScreen.kt         -> search reaktif tanpa tombol submit
 *  - MainActivity.kt                        -> collectAsStateWithLifecycle()
 *
 * Penjelasan lengkap: README.md dan laporan/Tugas09_0102524009_AuliyaNissaAP.pdf
 */