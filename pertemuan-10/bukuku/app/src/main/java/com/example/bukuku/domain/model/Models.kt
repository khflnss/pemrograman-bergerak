package com.example.bukuku.domain.model

/** Model domain: penulis. Dipakai ViewModel & UI, tidak tahu apa-apa soal Retrofit/Room. */
data class Author(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val company: String,
    val catchPhrase: String,
    val address: String
)

/** Model domain: karya / post milik seorang penulis. */
data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)

/** Hasil combine(authors, posts, query): ringkasan per penulis untuk layar daftar. */
data class AuthorSummary(
    val author: Author,
    val totalPosts: Int,
    val matchedPosts: Int
)

/** Hasil combine(authors, posts, selectedId): penulis + seluruh karyanya untuk layar detail. */
data class AuthorDetail(
    val author: Author,
    val posts: List<Post>
)
