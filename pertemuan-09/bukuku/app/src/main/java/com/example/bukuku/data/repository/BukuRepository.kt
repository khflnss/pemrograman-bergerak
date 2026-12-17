package com.example.bukuku.data.repository

import com.example.bukuku.data.local.BukuEntity
import com.example.bukuku.domain.model.Author
import com.example.bukuku.domain.model.Post
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak repository.
 *
 * - observe*()  -> Flow  : stream data yang terus update (observe).
 * - refresh()   -> suspend: operasi sekali jalan (one-shot) yang selesai lalu return.
 */
interface BukuRepository {

    // --- Remote (di-cache ke Room) ---
    fun observeAuthors(): Flow<List<Author>>
    fun observePosts(): Flow<List<Post>>
    suspend fun refresh(useInvalidEndpoint: Boolean = false): RefreshResult

    // --- Room: buku lokal ---
    val allBuku: Flow<List<BukuEntity>>
    suspend fun getBukuById(id: Long): BukuEntity?
    suspend fun insertBuku(buku: BukuEntity)
    suspend fun updateBuku(buku: BukuEntity)
    suspend fun deleteBuku(buku: BukuEntity)
    suspend fun updateStatusBaca(id: Long, sudahDibaca: Boolean)

    // --- DataStore ---
    val isCompactView: Flow<Boolean>
    suspend fun setCompactView(isCompact: Boolean)
}
