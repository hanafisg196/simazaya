package com.example.antrianshimazaya.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Puskesmas(
    val id: String,
    val nama: String,
    val kecamatan: String,
    val baseUrl: String
)