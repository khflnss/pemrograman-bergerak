package com.example.bukuku.data.repository

import com.example.bukuku.data.local.BukuDao
import com.example.bukuku.data.local.BukuEntity
import com.example.bukuku.data.local.CacheDao
import com.example.bukuku.data.preferences.PreferencesManager
import com.example.bukuku.data.remote.ApiService
import com.example.bukuku.data.remote.RetrofitInstance
import com.example.bukuku.domain.model.Author
import com.example.bukuku.domain.model.Post
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Single source of truth: UI selalu membaca dari Room (cache), refresh() mengisi Room dari API.
 * Dengan begitu aplikasi tetap menampilkan data lama saat offline.
 */
class BukuRepositoryImpl(
    private val bukuDao: BukuDao,
    private val cacheDao: CacheDao,
    private val preferencesManager: PreferencesManager,
    private val apiService: ApiService = RetrofitInstance.apiService
) : BukuRepository {

    // ---------- Remote + cache ----------

    override fun observeAuthors(): Flow<List<Author>> =
        cacheDao.observeUsers().map { list -> list.map { it.toDomain() } }

    override fun observePosts(): Flow<List<Post>> =
        cacheDao.observePosts().map { list -> list.map { it.toDomain() } }

    override suspend fun refresh(useInvalidEndpoint: Boolean): RefreshResult {
        return try {
            // Dua request paralel; kalau salah satu gagal, yang lain otomatis dibatalkan.
            val (users, posts) = coroutineScope {
                val usersDeferred = async {
                    if (useInvalidEndpoint) apiService.getUsersInvalid() else apiService.getUsers()
                }
                val postsDeferred = async {
                    if (useInvalidEndpoint) apiService.getAllPostsInvalid() else apiService.getAllPosts()
                }
                usersDeferred.await() to postsDeferred.await()
            }
            cacheDao.replaceAll(users.map { it.toEntity() }, posts.map { it.toEntity() })
            RefreshResult.Success
        } catch (e: CancellationException) {
            throw e // JANGAN ditelan: coroutine yang dibatalkan harus benar-benar berhenti
        } catch (e: IOException) {
            RefreshResult.Failure(DataError.Network)
        } catch (e: HttpException) {
            RefreshResult.Failure(DataError.Server(e.code()))
        } catch (e: Exception) {
            RefreshResult.Failure(DataError.Unknown(e.localizedMessage))
        }
    }

    // ---------- Room: buku ----------

    override val allBuku: Flow<List<BukuEntity>> = bukuDao.getAllBuku()
    override suspend fun getBukuById(id: Long): BukuEntity? = bukuDao.getBukuById(id)
    override suspend fun insertBuku(buku: BukuEntity) = bukuDao.insertBuku(buku)
    override suspend fun updateBuku(buku: BukuEntity) = bukuDao.updateBuku(buku)
    override suspend fun deleteBuku(buku: BukuEntity) = bukuDao.deleteBuku(buku)
    override suspend fun updateStatusBaca(id: Long, sudahDibaca: Boolean) =
        bukuDao.updateStatusBaca(id, sudahDibaca)

    // ---------- DataStore ----------

    override val isCompactView: Flow<Boolean> = preferencesManager.isCompactViewFlow
    override suspend fun setCompactView(isCompact: Boolean) = preferencesManager.setCompactView(isCompact)
}
