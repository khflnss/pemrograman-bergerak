package com.example.bukuku.data.repository

import com.example.bukuku.data.local.PostEntity
import com.example.bukuku.data.local.UserEntity
import com.example.bukuku.data.remote.dto.PostDto
import com.example.bukuku.data.remote.dto.UserDto
import com.example.bukuku.domain.model.Author
import com.example.bukuku.domain.model.Post

internal fun UserDto.toEntity() = UserEntity(
    id = id,
    name = name,
    username = username,
    email = email,
    phone = phone.orEmpty(),
    company = company?.name.orEmpty(),
    catchPhrase = company?.catchPhrase.orEmpty(),
    address = address?.fullAddress.orEmpty()
)

internal fun PostDto.toEntity() = PostEntity(
    id = id,
    userId = userId,
    title = title,
    body = body
)

internal fun UserEntity.toDomain() = Author(
    id = id,
    name = name,
    username = username,
    email = email,
    phone = phone,
    company = company,
    catchPhrase = catchPhrase,
    address = address
)

internal fun PostEntity.toDomain() = Post(
    id = id,
    userId = userId,
    title = title,
    body = body
)
