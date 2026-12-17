package com.example.bukuku.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO untuk data Penulis / User dari JSONPlaceholder.
 */
data class UserDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("username")
    val username: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("address")
    val address: AddressDto?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("website")
    val website: String?,
    @SerializedName("company")
    val company: CompanyDto?
)

data class AddressDto(
    @SerializedName("street")
    val street: String?,
    @SerializedName("suite")
    val suite: String?,
    @SerializedName("city")
    val city: String?,
    @SerializedName("zipcode")
    val zipcode: String?
) {
    val fullAddress: String
        get() = listOfNotNull(street, suite, city).filter { it.isNotBlank() }.joinToString(", ")
}

data class CompanyDto(
    @SerializedName("name")
    val name: String?,
    @SerializedName("catchPhrase")
    val catchPhrase: String?,
    @SerializedName("bs")
    val bs: String?
)