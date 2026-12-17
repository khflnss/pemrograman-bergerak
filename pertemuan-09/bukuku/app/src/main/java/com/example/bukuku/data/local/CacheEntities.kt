package com.example.bukuku.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Cache lokal dari endpoint /users. */
@Entity(tableName = "user_cache")
data class UserEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val company: String,
    val catchPhrase: String,
    val address: String
)

/** Cache lokal dari endpoint /posts. */
@Entity(tableName = "post_cache")
data class PostEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)
