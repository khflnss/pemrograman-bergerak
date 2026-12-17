package com.example.bukuku.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) untuk mendefinisikan operasi database pada tabel buku.
 */
@Dao
interface BukuDao {

    @Query("SELECT * FROM buku_table ORDER BY id DESC")
    fun getAllBuku(): Flow<List<BukuEntity>>

    @Query("SELECT * FROM buku_table WHERE id = :bukuId")
    suspend fun getBukuById(bukuId: Long): BukuEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuku(buku: BukuEntity)

    @Update
    suspend fun updateBuku(buku: BukuEntity)

    @Delete
    suspend fun deleteBuku(buku: BukuEntity)

    @Query("UPDATE buku_table SET sudahDibaca = :sudahDibaca WHERE id = :bukuId")
    suspend fun updateStatusBaca(bukuId: Long, sudahDibaca: Boolean)
}