package com.example.bukuku.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Database Room BukuKu. Versi 2: menambah tabel cache user_cache & post_cache.
 */
@Database(
    entities = [BukuEntity::class, UserEntity::class, PostEntity::class],
    version = 2,
    exportSchema = false
)
abstract class BukuDatabase : RoomDatabase() {

    abstract fun bukuDao(): BukuDao
    abstract fun cacheDao(): CacheDao

    companion object {
        @Volatile
        private var INSTANCE: BukuDatabase? = null

        fun getDatabase(context: Context): BukuDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BukuDatabase::class.java,
                    "buku_database"
                )
                    // Tugas kuliah: skema berubah -> database lama dibuat ulang.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
