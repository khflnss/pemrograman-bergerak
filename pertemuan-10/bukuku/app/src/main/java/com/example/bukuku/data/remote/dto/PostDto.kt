package com.example.bukuku.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO untuk data Karya / Post yang berelasi dengan User.
 */
data class PostDto(
    @SerializedName("userId")
    val userId: Int,
    @SerializedName("id")
    val id: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("body")
    val body: String
)