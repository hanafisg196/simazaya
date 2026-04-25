package com.example.antrianshimazaya.data.network

import com.example.antrianshimazaya.data.model.LoginResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.headers
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod

object ApiService {

    suspend fun HttpClient.login(username: String, password: String): Result<LoginResponse> =
        getResults<LoginResponse> {
            url(HttpRoutes.login())
            method = HttpMethod.Get
            headers {
                append("x-username", username)
                append("x-password", password)
                append(HttpHeaders.Accept, "application/json")
            }
        }

}