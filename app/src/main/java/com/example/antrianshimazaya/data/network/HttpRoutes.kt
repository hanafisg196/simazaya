package com.example.antrianshimazaya.data.network

object HttpRoutes {
    const val LOGIN    = "/api/auth"
    fun login()    = "${DynamicHttpClient.getBaseUrl()}$LOGIN"
}