package com.example.antrianshimazaya.data.repository

import com.example.antrianshimazaya.data.model.LoginResponse
import com.example.antrianshimazaya.data.network.ApiService.login
import io.ktor.client.HttpClient
import com.example.antrianshimazaya.data.network.Result

class NetworkRepository (
    private val httpClient: HttpClient,
){
    suspend fun login(username: String, password: String): Result<LoginResponse> = httpClient.login(username, password);
}