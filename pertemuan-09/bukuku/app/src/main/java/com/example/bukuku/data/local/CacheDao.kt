package com.example.bukuku.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** DAO untuk cache hasil REST API. Abstract class agar bisa memakai @Transaction. */
@Dao
abstract class CacheDao {

    @Query("SELECT * FROM user_cache ORDER BY name ASC")
    abstract fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM post_cache ORDER BY id ASC")
    abstract fun observePosts(): Flow<List<PostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertUsers(users: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertPosts(posts: List<PostEntity>)

    @Query("DELETE FROM user_cache")
    abstract suspend fun clearUsers()

    @Query("DELETE FROM post_cache")
    abstract suspend fun clearPosts()

    /** Atomik: Flow hanya emit sekali setelah semua selesai, tidak ada state setengah-jadi. */
    @Transaction
    open suspend fun replaceAll(users: List<UserEntity>, posts: List<PostEntity>) {
        clearUsers()
        clearPosts()
        insertUsers(users)
        insertPosts(posts)
    }
}
