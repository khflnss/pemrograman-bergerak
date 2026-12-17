package com.example.bukuku.data.repository

/** Error yang dimodelkan oleh repository, supaya ViewModel/UI tidak perlu tahu HttpException/IOException. */
sealed interface DataError {
    data object Network : DataError
    data class Server(val code: Int) : DataError
    data class Unknown(val message: String?) : DataError
}

sealed interface RefreshResult {
    data object Success : RefreshResult
    data class Failure(val error: DataError) : RefreshResult
}
