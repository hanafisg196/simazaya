package com.example.antrianshimazaya.data.model

import kotlinx.serialization.Serializable



@Serializable
data class LoginResponse(
    val response: TokenData? = null,
    val metadata: MetaData? = null,
    val message: String? = null
)

@Serializable
data class TokenData(
    val token: String
)
@Serializable
data class MetaData(
    val message: String,
    val code: Int
)