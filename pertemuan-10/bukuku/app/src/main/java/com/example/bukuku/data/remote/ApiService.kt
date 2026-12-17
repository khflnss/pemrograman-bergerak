package com.example.bukuku.data.remote

import com.example.bukuku.data.remote.dto.PostDto
import com.example.bukuku.data.remote.dto.UserDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interface Retrofit untuk komunikasi dengan REST API (JSONPlaceholder).
 */
interface ApiService {

    @GET("users")
    suspend fun getUsers(): List<UserDto>

    /** Endpoint salah untuk pengujian error HTTP 404. */
    @GET("users_invalid_endpoint_testing")
    suspend fun getUsersInvalid(): List<UserDto>

    /** P9: seluruh post sekaligus (100 item), dipakai untuk combine dengan users. */
    @GET("posts")
    suspend fun getAllPosts(): List<PostDto>

    /** Endpoint salah untuk pengujian error HTTP 404. */
    @GET("posts_invalid_endpoint_testing")
    suspend fun getAllPostsInvalid(): List<PostDto>

    // --- Peninggalan P8 (tidak lagi dipakai pipeline P9) ---
    @GET("posts")
    suspend fun getPostsByUserId(@Query("userId") userId: Int): List<PostDto>

    @GET("posts_invalid_endpoint_testing")
    suspend fun getPostsInvalidByUserId(@Query("userId") userId: Int): List<PostDto>
}
